#!/usr/bin/env bash
# 在模擬器上實測：MP3 → 切到 MP4 → 回桌面（背景播放）→ 重新開啟
set -x
PKG=com.rcj.pocketplayer
OUT=smoke
mkdir -p $OUT
note() { echo "### $*" | tee -a $OUT/steps.txt; }
playing() { echo "播放狀態: $(adb shell dumpsys media_session | grep -A40 'pocketplayer' | grep -m1 -oE 'state=[A-Z_]+\([0-9]+\)')" | tee -a $OUT/steps.txt; }
alive() { echo "pid=$(adb shell pidof $PKG)" | tee -a $OUT/steps.txt; }
shot() { adb exec-out screencap -p > $OUT/$1.png; }


# 依畫面上的文字找到元件並點擊（$2 = first/last 決定多個相同文字時點哪一個）
tap_text() {
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
  adb exec-out cat /sdcard/ui.xml > /tmp/ui.xml
  XY=$(python3 - "$1" "${2:-first}" <<'PY'
import re,sys
t,which=sys.argv[1],sys.argv[2]
xml=open('/tmp/ui.xml',encoding='utf-8',errors='ignore').read()
hits=[]
for m in re.finditer(r'<node [^>]*>',xml):
    n=m.group(0)
    tx=re.search(r' text="([^"]*)"',n); cd=re.search(r' content-desc="([^"]*)"',n)
    if (tx and tx.group(1)==t) or (cd and cd.group(1)==t):
        b=re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',n)
        if b:
            x1,y1,x2,y2=map(int,b.groups()); hits.append(((x1+x2)//2,(y1+y2)//2))
if hits:
    x,y = hits[0] if which=='first' else hits[-1]
    print(x,y)
PY
)
  if [ -n "$XY" ]; then
    if [ "${3:-}" = "long" ]; then note "長按「$1」@ $XY"; adb shell input swipe $XY $XY 900
    else note "點擊「$1」@ $XY"; adb shell input tap $XY; fi
  else note "找不到「$1」"; fi
}

ffmpeg -loglevel error -y -f lavfi -i testsrc=size=1280x720:rate=30 -f lavfi -i sine=frequency=440 -t 40 \
  -c:v libx264 -b:v 6M -pix_fmt yuv420p -c:a aac -shortest /tmp/test.mp4
ffmpeg -loglevel error -y -f lavfi -i sine=frequency=660 -t 15 -c:a libmp3lame /tmp/test.mp3

adb install -r pocket-player.apk
adb shell settings put system font_scale 1.3   # 模擬使用者的大字體
adb shell pm grant $PKG android.permission.POST_NOTIFICATIONS || true
adb shell dumpsys deviceidle whitelist +$PKG || true
adb push /tmp/test.mp4 /sdcard/Movies/test.mp4
adb push /tmp/test.mp3 /sdcard/Music/test.mp3
adb shell content call --method scan_volume --uri content://media --arg external_primary || true
sleep 5
VID=$(adb shell content query --uri content://media/external/video/media --projection _id | grep -oE '_id=[0-9]+' | head -1 | cut -d= -f2)
AID=$(adb shell content query --uri content://media/external/audio/media --projection _id | grep -oE '_id=[0-9]+' | head -1 | cut -d= -f2)
note "video id=$VID audio id=$AID"

adb logcat -c
note "1 啟動"
adb shell am start -W -n $PKG/.MainActivity; sleep 6; shot 1-launch; alive

note "2 用隨身聽開 MP3"
adb shell am start -W -a android.intent.action.VIEW -t audio/mpeg --grant-read-uri-permission \
  -d content://media/external/audio/media/$AID -n $PKG/.MainActivity
sleep 6; shot 2-mp3; playing; alive

note "3 加入 MP4 並切過去"
adb shell am start -W -a android.intent.action.VIEW -t video/mp4 --grant-read-uri-permission \
  -d content://media/external/video/media/$VID -n $PKG/.MainActivity
sleep 3
adb shell input keyevent KEYCODE_MEDIA_NEXT
sleep 15; shot 3-mp4; playing; alive

echo "通知: $(adb shell dumpsys notification --noredact | grep -A4 'pkg=com.rcj.pocketplayer' | grep -m1 -oE 'importance=[0-9]+|channel=[a-z_]+' | tr '\n' ' ')" | tee -a $OUT/steps.txt
adb shell dumpsys notification --noredact | grep -B2 -A12 'pkg=com.rcj.pocketplayer' > $OUT/notification.txt
note "4 回桌面（背景播放）"
adb shell input keyevent KEYCODE_HOME
sleep 10; playing; alive

note "5 重新開啟"
adb shell am start -W -n $PKG/.MainActivity; sleep 6; shot 5-reopen; playing; alive

note "6 強制關閉後重新開啟（還原清單）"
adb shell am force-stop $PKG; sleep 2
adb shell am start -W -n $PKG/.MainActivity; sleep 8; shot 6-restart; alive


note "7 資料夾：切到「清單」分頁"
tap_text "清單" last; sleep 3; shot 7-list
note "8 新增資料夾「跑步」"
tap_text "新資料夾"; sleep 2
tap_text "跑步"; sleep 1
tap_text "建立"; sleep 2; shot 8-folder-created
note "9 把 MP3 加到「跑步」資料夾（目前仍在播放「我的清單」）"
adb shell am start -W -a android.intent.action.VIEW -t audio/mpeg --grant-read-uri-permission \
  -d content://media/external/audio/media/$AID -n $PKG/.MainActivity
sleep 4; tap_text "清單" last; sleep 2; shot 9-added-to-folder
note "10 播放「跑步」資料夾"
tap_text "播放" first; sleep 6; shot 10-play-folder; playing; alive
note "11 強制關閉後重開，資料夾是否保留"
adb shell am force-stop $PKG; sleep 2
adb shell am start -W -n $PKG/.MainActivity; sleep 6
tap_text "清單" last; sleep 3; shot 11-folders-after-restart; alive
note "12 再建兩個資料夾，看會不會擠出畫面"
tap_text "新資料夾"; sleep 2; tap_text "超慢跑"; sleep 1; tap_text "建立"; sleep 2
tap_text "新資料夾"; sleep 2; tap_text "華語"; sleep 1; tap_text "建立"; sleep 2
shot 12-many-folders
note "13 長按多選：在「我的清單」選歌加到「跑步」"
tap_text "我的清單"; sleep 2
adb shell input swipe 160 440 160 120 500; sleep 1
adb shell input swipe 160 440 160 120 500; sleep 2; shot 13a-scrolled
tap_text "test" first long; sleep 2
tap_text "全選"; sleep 1; shot 13b-selected
tap_text "加到…"; sleep 2; shot 13c-picker
tap_text "跑步" last; sleep 2
tap_text "跑步" first; sleep 2; shot 13d-target-folder; alive
note "14 拖曳排序：把第一首往下拖"
adb shell input swipe 160 440 160 120 500; sleep 1
adb shell input swipe 160 440 160 120 500; sleep 1
adb shell input swipe 160 440 160 120 500; sleep 2; shot 14a-before
adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; adb exec-out cat /sdcard/ui.xml > /tmp/ui.xml
XY=$(python3 - <<'PY'
import re
xml=open('/tmp/ui.xml',encoding='utf-8',errors='ignore').read()
hs=[]
for m in re.finditer(r'<node [^>]*>',xml):
    n=m.group(0)
    if 'content-desc="按住拖動排序"' in n:
        b=re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',n); x1,y1,x2,y2=map(int,b.groups())
        hs.append(((x1+x2)//2,(y1+y2)//2))
if len(hs)>=2: print(*hs[-2])
PY
)
note "把手位置 $XY"
if [ -n "$XY" ]; then set -- $XY; adb shell input swipe $1 $2 $1 $(( $2 + 95 )) 1500; fi
sleep 2; shot 14-reordered; alive
adb logcat -d -s PPDrag | head -40 >> $OUT/steps.txt
adb shell run-as $PKG cat files/folders.json > $OUT/folders.json 2>/dev/null || true

adb logcat -d > $OUT/logcat.txt
{ grep -nE "FATAL EXCEPTION|AndroidRuntime|ExoPlayerImplInternal|MediaSessionService|$PKG" $OUT/logcat.txt | grep -vE "^.*D/" | head -300; } > $OUT/important.txt
echo "閃退次數: $(grep -c 'FATAL EXCEPTION' $OUT/logcat.txt)" | tee -a $OUT/steps.txt
echo "播放器操作失敗: $(grep -c 'Session operation failed' $OUT/logcat.txt)" | tee -a $OUT/steps.txt
grep -E "Caused by|pocketplayer\.[A-Za-z]+\.|E ExoPlayer" $OUT/logcat.txt | head -40 > $OUT/causes.txt
exit 0
