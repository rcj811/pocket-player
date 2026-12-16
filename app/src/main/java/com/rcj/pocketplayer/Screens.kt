package com.rcj.pocketplayer

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.media3.common.MediaItem
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

private val Pink = Color(0xFFFF7EA6)
private val Violet = Color(0xFF8E73FF)
private val Muted = Color(0xFFB9B3CC)
private val Card = Color(0x1AFFFFFF)

private val colors = darkColorScheme(
    primary = Pink,
    onPrimary = Color(0xFF2A0716),
    secondary = Violet,
    surface = Color(0xFF17142A),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF241F3D),
    onSurfaceVariant = Muted,
    background = Color(0xFF0B0A12),
    secondaryContainer = Color(0x33FF7EA6),
)

@Composable
fun AppRoot(a: MainActivity) {
    MaterialTheme(colorScheme = colors) {
        var tab by remember { mutableIntStateOf(0) }
        LaunchedEffect(tab) { if (tab != 2) a.stopPreview() }
        val snackbar = remember { SnackbarHostState() }
        val msg = a.player.message
        LaunchedEffect(msg) {
            if (msg != null) {
                snackbar.currentSnackbarData?.dismiss()
                snackbar.showSnackbar(msg)
                if (a.player.message == msg) a.player.message = null
            }
        }

        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF2B1A4F), Color(0xFF14102A), Color(0xFF0B0A12))))
        ) {
            val art = a.player.meta.artworkData ?: a.player.meta.artworkUri
            if (art != null) {
                AsyncImage(
                    model = art, contentDescription = null, contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(460.dp).blur(70.dp).alpha(0.35f),
                )
            }
            Scaffold(
                containerColor = Color.Transparent,
                contentColor = Color.White,
                snackbarHost = { SnackbarHost(snackbar) },
                bottomBar = {
                    Column(Modifier.background(Color(0xFF0E0C18))) {
                        if (tab == 0) ControlDock(a)
                        if (tab != 0 && a.player.queue.isNotEmpty()) MiniPlayer(a) { tab = 0 }
                        NavigationBar(containerColor = Color.Transparent) {
                            val itemColors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Pink, selectedTextColor = Pink,
                                indicatorColor = Color(0x33FF7EA6),
                                unselectedIconColor = Muted, unselectedTextColor = Muted,
                            )
                            NavigationBarItem(
                                selected = tab == 0, onClick = { tab = 0 }, colors = itemColors,
                                icon = { Icon(painterResource(R.drawable.ic_music), null) }, label = { Text("播放") },
                            )
                            NavigationBarItem(
                                selected = tab == 1, onClick = { tab = 1 }, colors = itemColors,
                                icon = { Icon(painterResource(R.drawable.ic_queue), null) }, label = { Text("清單") },
                            )
                            NavigationBarItem(
                                selected = tab == 2, onClick = { tab = 2 }, colors = itemColors,
                                icon = { Icon(Icons.Default.Search, null) }, label = { Text("搜尋") },
                            )
                        }
                    }
                },
            ) { pad ->
                when (tab) {
                    0 -> PlayerScreen(a, pad)
                    1 -> QueueScreen(a, pad)
                    else -> SearchScreen(a, pad)
                }
            }
            Dialogs(a)
        }
    }
}

// ============================ 對話框 ============================

@Composable
private fun Dialogs(a: MainActivity) {
    a.pickTarget?.let { move ->
        var newName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { a.pickTarget = null },
            icon = { Icon(painterResource(R.drawable.ic_folder), null, tint = Pink) },
            title = { Text("${if (move) "移動" else "加入"} ${a.selection.size} 首到…") },
            text = {
                Column(Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState())) {
                    a.folders.filter { it.id != a.openFolderId }.forEach { f ->
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                .clickable { a.sendSelectedTo(f.id, move) }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(painterResource(R.drawable.ic_folder), null, tint = Pink, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(f.name, fontSize = 16.sp, modifier = Modifier.weight(1f))
                            Text("${a.folderItems(f.id).size} 首", color = Muted, fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("或建立新資料夾", color = Muted, fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newName, onValueChange = { newName = it.take(20) }, singleLine = true,
                            placeholder = { Text("新資料夾名稱") }, modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Pink),
                        )
                        TextButton(enabled = newName.isNotBlank(), onClick = { a.createFolderAndSend(newName, move) }) {
                            Text("建立", color = Pink, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { a.pickTarget = null }) { Text("取消", color = Muted) } },
        )
        return
    }
    a.folderDialog?.let { d ->
        when (d) {
            MainActivity.FolderDialog.New, is MainActivity.FolderDialog.Rename -> {
                val initial = (d as? MainActivity.FolderDialog.Rename)?.folder?.name ?: ""
                var name by remember(d) { mutableStateOf(initial) }
                AlertDialog(
                    onDismissRequest = { a.folderDialog = null },
                    icon = { Icon(painterResource(R.drawable.ic_folder), null, tint = Pink) },
                    title = { Text(if (d is MainActivity.FolderDialog.Rename) "重新命名資料夾" else "新增資料夾") },
                    text = {
                        Column {
                            if (d !is MainActivity.FolderDialog.Rename) {
                                Text("例如：跑步、熱身、華語、睡前", color = Muted, fontSize = 13.sp)
                                Spacer(Modifier.height(8.dp))
                            }
                            OutlinedTextField(
                                value = name, onValueChange = { name = it.take(20) }, singleLine = true,
                                placeholder = { Text("資料夾名稱") },
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Pink),
                            )
                            if (d !is MainActivity.FolderDialog.Rename) {
                                Spacer(Modifier.height(4.dp))
                                ChipRowSimple(listOf("跑步", "熱身", "超慢跑", "華語", "放鬆")) { name = it }
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (d is MainActivity.FolderDialog.Rename) a.renameFolder(d.folder.id, name) else a.createFolder(name)
                                a.folderDialog = null
                            },
                            enabled = name.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = Pink),
                        ) { Text(if (d is MainActivity.FolderDialog.Rename) "儲存" else "建立", fontWeight = FontWeight.Bold) }
                    },
                    dismissButton = { TextButton(onClick = { a.folderDialog = null }) { Text("取消", color = Muted) } },
                )
            }
            is MainActivity.FolderDialog.Delete -> AlertDialog(
                onDismissRequest = { a.folderDialog = null },
                title = { Text("刪除「${d.folder.name}」？") },
                text = { Text("資料夾和裡面 ${a.folderItems(d.folder.id).size} 首的清單會刪除（手機裡的音樂檔不會被刪）。") },
                confirmButton = {
                    Button(
                        onClick = { a.deleteFolder(d.folder.id); a.folderDialog = null },
                        colors = ButtonDefaults.buttonColors(containerColor = Pink),
                    ) { Text("刪除", fontWeight = FontWeight.Bold) }
                },
                dismissButton = { TextButton(onClick = { a.folderDialog = null }) { Text("取消", color = Muted) } },
            )
        }
        return
    }
    if (a.confirmClear) {
        AlertDialog(
            onDismissRequest = { a.confirmClear = false },
            title = { Text("清除「${a.openFolder.name}」的歌曲？") },
            text = { Text("將移除這個資料夾全部 ${a.folderItems(a.openFolderId).size} 首。資料夾本身會保留，離線下載的快取也會保留。") },
            confirmButton = {
                Button(
                    onClick = { a.confirmClear = false; a.clearOpenFolder() },
                    colors = ButtonDefaults.buttonColors(containerColor = Pink),
                ) { Text("全部清除", fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { a.confirmClear = false }) { Text("取消", color = Muted) } },
        )
        return
    }
    a.crashLog?.let { log ->
        val clipboard = LocalClipboardManager.current
        AlertDialog(
            onDismissRequest = a::dismissCrash,
            title = { Text("上次發生錯誤而關閉") },
            text = {
                Column {
                    Text("已自動清空播放清單，確保 App 能正常開啟。可以按「複製錯誤」貼給開發者。", fontSize = 13.sp, color = Muted)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        log, fontSize = 10.sp, lineHeight = 13.sp,
                        modifier = Modifier.height(220.dp).verticalScroll(rememberScrollState()),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { clipboard.setText(AnnotatedString(log)); a.dismissCrash() },
                    colors = ButtonDefaults.buttonColors(containerColor = Pink),
                ) { Text("複製錯誤") }
            },
            dismissButton = { TextButton(onClick = a::dismissCrash) { Text("關閉", color = Muted) } },
        )
        return
    }
    a.folderOffer?.let { offer ->
        AlertDialog(
            onDismissRequest = { a.folderOffer = null },
            icon = { Icon(painterResource(R.drawable.ic_folder), null, tint = Pink) },
            title = { Text("「${offer.folderName}」共 ${offer.files.size} 首") },
            text = {
                Column {
                    Text("音樂 ${offer.audioCount} 首・影片 ${offer.videoCount} 部", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    offer.files.take(6).forEach {
                        Text("・${it.name}", fontSize = 13.sp, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (offer.files.size > 6) Text("…還有 ${offer.files.size - 6} 首", fontSize = 13.sp, color = Muted)
                    Spacer(Modifier.height(8.dp))
                    Text("要加入播放清單嗎？（不會打斷正在播放的歌）", fontSize = 13.sp)
                }
            },
            confirmButton = {
                Button(onClick = { a.acceptFolder(onlyAudio = false) }, colors = ButtonDefaults.buttonColors(containerColor = Pink)) {
                    Text("全部加入", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                Row {
                    if (offer.videoCount > 0 && offer.audioCount > 0) {
                        TextButton(onClick = { a.acceptFolder(onlyAudio = true) }) { Text("只加音樂") }
                    }
                    TextButton(onClick = { a.folderOffer = null }) { Text("取消", color = Muted) }
                }
            },
        )
        return
    }
    if (a.showWelcome) {
        AlertDialog(
            onDismissRequest = {},
            icon = { Icon(painterResource(R.drawable.ic_run), null, tint = Pink) },
            title = { Text("歡迎使用隨身聽") },
            text = {
                Text("跑步時關螢幕、切到別的 App，音樂都要繼續播。\n\n請按「一鍵開啟」，接著在跳出的畫面按「允許」即可。")
            },
            confirmButton = {
                Button(onClick = a::grantAll, colors = ButtonDefaults.buttonColors(containerColor = Pink)) {
                    Text("一鍵開啟", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { a.showWelcome = false }) { Text("稍後", color = Muted) } },
        )
        return
    }
    val u = a.update ?: return
    AlertDialog(
        onDismissRequest = { a.update = null },
        icon = { Icon(painterResource(R.drawable.ic_download), null, tint = Pink) },
        title = { Text("有新版本 ${u.version}") },
        text = {
            Column {
                Text("目前版本 ${a.versionText}", color = Muted, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    u.notes.ifBlank { "包含最新的 YouTube 解析引擎與修正。" }, fontSize = 14.sp,
                    modifier = Modifier.heightIn(max = 280.dp).verticalScroll(rememberScrollState()),
                )
            }
        },
        confirmButton = {
            Button(onClick = a::startUpdate, colors = ButtonDefaults.buttonColors(containerColor = Pink)) {
                Text("立即更新", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = { a.update = null }) { Text("下次再說", color = Muted) } },
    )
}

// ============================ 播放頁 ============================

@Composable
fun PlayerScreen(a: MainActivity, pad: PaddingValues) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = pad.calculateTopPadding() + 8.dp, bottom = pad.calculateBottomPadding() + 16.dp),
    ) {
        Header(a)
        Spacer(Modifier.height(20.dp))
        NowPlaying(a)
    }
}

// ============================ 清單頁（YouTube 網址＋播放清單） ============================

@Composable
fun QueueScreen(a: MainActivity, pad: PaddingValues) {
    val s = a.player
    val selecting = a.selection.isNotEmpty()
    BackHandler(enabled = selecting) { a.clearSelection() }
    Column(Modifier.fillMaxSize().padding(top = pad.calculateTopPadding() + 8.dp)) {
    // ---- 固定在上方：標題＋資料夾列（＋多選工具列） ----
    Column(Modifier.padding(horizontal = 20.dp)) {
        Text("清單", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(bottom = 8.dp))
        FolderChips(a)
        if (selecting) SelectionBar(a)
    }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val drag = remember { DragState() }
    LaunchedEffect(a.openFolderId) { drag.reset() }
    LazyColumn(
        Modifier.weight(1f).imePadding(),
        state = listState,
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = pad.calculateBottomPadding() + 24.dp),
    ) {
        if (!selecting) item { FolderCard(a) }
        if (!a.notifOff && a.showStatusTip && s.queue.isNotEmpty()) item {
            Surface(color = Card, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(painterResource(R.drawable.ic_music), null, tint = Pink)
                        Spacer(Modifier.width(10.dp))
                        Text("播放時，狀態列左上角沒有音符？", fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "手機可能設成不顯示通知圖示。點「前往設定」→「通知圖示」→ 選「顯示圖示」。",
                        color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp),
                    )
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = a::dismissStatusTip) { Text("已看到了", color = Muted) }
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = a::openStatusBarSettings, colors = ButtonDefaults.buttonColors(containerColor = Pink)) {
                            Text("前往設定", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        if (a.notifOff) item {
            Surface(
                color = Color(0x33FF7EA6), shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).clickable { a.openNotificationSettings() },
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.ic_music), null, tint = Pink)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("播放通知被關閉了", fontWeight = FontWeight.Bold)
                        Text("所以狀態列看不到播放圖示。點這裡開啟「播放中」通知", color = Muted, fontSize = 12.sp)
                    }
                }
            }
        }
        if (!selecting) item { AddBar(a) }
        if (!selecting && a.folderItems(a.openFolderId).size > 1) item {
            Text("提示：長按歌曲可以多選，一次加入或移動到其他資料夾", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 14.dp))
        }
        val fid = a.openFolderId
        val isPlayingFolder = fid == a.playingFolderId
        val items = a.folderItems(fid)
        if (items.isEmpty()) {
            item {
                Text(
                    "「${a.openFolder.name}」還沒有歌曲\n貼上 YouTube 網址、到「搜尋」按 ＋，或選手機裡的音樂資料夾",
                    color = Muted, textAlign = TextAlign.Center, fontSize = 14.sp,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
                )
            }
        } else item { Spacer(Modifier.height(16.dp)) }
        // 拖曳排序中顯示暫時的順序，放開才真正存檔
        val rows: List<Pair<Int, MediaItem>> = drag.rows ?: items.mapIndexed { i, m -> i to m }
        itemsIndexed(rows, key = { _, r -> "row-$fid-${r.first}" }) { i, r ->
            val m = r.second
            val dragging = drag.draggingId == r.first
            val offline = remember(m.mediaId, s.cacheTick) { a.isOffline(m) }
            val checked = i in a.selection
            Box(
                Modifier
                    .zIndex(if (dragging) 1f else 0f)
                    .graphicsLayer {
                        if (dragging) {
                            translationY = drag.offset
                            scaleX = 1.03f; scaleY = 1.03f
                            shadowElevation = 16f
                        }
                    }
                    .background(if (dragging) Color(0xFF2A2245) else Color.Transparent, RoundedCornerShape(16.dp)),
            ) {
            TrackRow(
                title = m.mediaMetadata.title?.toString() ?: "未命名",
                subtitle = m.mediaMetadata.artist?.toString() ?: "",
                thumb = m.mediaMetadata.artworkUri,
                current = dragging || checked || (drag.rows == null && !selecting && isPlayingFolder && i == s.index),
                playing = drag.rows == null && !selecting && isPlayingFolder && i == s.index && s.isPlaying,
                offline = offline,
                onClick = {
                    when {
                        selecting -> a.toggleSelect(i)
                        isPlayingFolder -> a.playAt(i)
                        else -> a.playFolder(fid, i)
                    }
                },
                onLongClick = { a.toggleSelect(i) },
                trailing = {
                    if (selecting) {
                        Checkbox(
                            checked = checked, onCheckedChange = { a.toggleSelect(i) },
                            colors = CheckboxDefaults.colors(checkedColor = Pink, uncheckedColor = Muted, checkmarkColor = Color(0xFF2A0716)),
                        )
                    } else {
                        IconButton(onClick = { a.removeFromOpenFolder(i) }) {
                            Icon(Icons.Default.Close, "移除", tint = Muted, modifier = Modifier.size(18.dp))
                        }
                        // 拖曳把手：按住上下拖動排序
                        Box(
                            Modifier
                                .size(44.dp)
                                .pointerInput(fid, r.first) {
                                    detectDragGestures(
                                        onDragStart = { android.util.Log.d("PPDrag", "start ${r.first}"); drag.start(items, r.first) },
                                        onDragEnd = {
                                            drag.finish()?.let { (from, to) -> a.moveInOpenFolder(from, to) }
                                        },
                                        onDragCancel = { drag.finish()?.let { (from, to) -> a.moveInOpenFolder(from, to) } },
                                        onDrag = { change, amount ->
                                            change.consume()
                                            drag.onDrag(amount.y, listState, "row-$fid-")
                                            // 拖到邊緣自動捲動
                                            val info = listState.layoutInfo
                                            val me = info.visibleItemsInfo.firstOrNull { it.key == "row-$fid-${r.first}" }
                                            if (me != null) {
                                                val top = me.offset + drag.offset
                                                val bottom = top + me.size
                                                val viewport = (info.viewportEndOffset - info.viewportStartOffset).toFloat()
                                                val edge = minOf(40.dp.toPx(), viewport / 8f)
                                                val delta = when {
                                                    top < info.viewportStartOffset + edge -> -24f
                                                    bottom > info.viewportEndOffset - edge -> 24f
                                                    else -> 0f
                                                }
                                                if (delta != 0f) scope.launch {
                                                    val used = listState.scrollBy(delta)
                                                    drag.offset += used
                                                }
                                            }
                                        },
                                    )
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(painterResource(R.drawable.ic_drag), "按住拖動排序", tint = if (dragging) Pink else Muted)
                        }
                    }
                },
            )
            }
        }
    }
    }
}

/** 清單拖曳排序的狀態（自己實作，不用額外套件）。 */
private class DragState {
    var rows by mutableStateOf<List<Pair<Int, MediaItem>>?>(null)
    var draggingId by mutableStateOf<Int?>(null)
    var offset by mutableFloatStateOf(0f)

    fun start(items: List<MediaItem>, id: Int) {
        rows = items.mapIndexed { i, m -> i to m }
        draggingId = id
        offset = 0f
    }

    fun reset() {
        rows = null; draggingId = null; offset = 0f
    }

    /** 手指移動：越過相鄰歌曲的中線就交換位置。 */
    fun onDrag(dy: Float, listState: LazyListState, keyPrefix: String) {
        val list = rows ?: return
        val id = draggingId ?: return
        offset += dy
        val visible = listState.layoutInfo.visibleItemsInfo
        val me = visible.firstOrNull { it.key == "$keyPrefix$id" }
        android.util.Log.d("PPDrag", "drag id=$id dy=$dy offset=$offset me=${me?.offset}/${me?.size} keys=${visible.map { it.key }}")
        if (me == null) return
        val center = me.offset + offset + me.size / 2f
        val target = visible.firstOrNull { info ->
            val k = info.key as? String ?: return@firstOrNull false
            k.startsWith(keyPrefix) && k != "$keyPrefix$id" && center > info.offset && center < info.offset + info.size
        } ?: return
        val targetId = (target.key as String).removePrefix(keyPrefix).toIntOrNull() ?: return
        val from = list.indexOfFirst { it.first == id }
        val to = list.indexOfFirst { it.first == targetId }
        if (from < 0 || to < 0) return
        val newList = list.toMutableList()
        newList.add(to, newList.removeAt(from))
        rows = newList
        // 位置交換後，補償偏移讓歌曲維持在手指下
        offset -= if (to > from) target.size.toFloat() else -target.size.toFloat()
    }

    /** 放開：回傳 (原位置, 新位置)；沒動則回傳 null。 */
    fun finish(): Pair<Int, Int>? {
        val list = rows
        val id = draggingId
        android.util.Log.d("PPDrag", "finish id=$id order=${list?.map { it.first }}")
        reset()
        if (list == null || id == null) return null
        val to = list.indexOfFirst { it.first == id }
        return if (to < 0 || to == id) null else id to to
    }
}

/** 多選工具列：全選、加到資料夾、移到資料夾、移除、取消。 */
@Composable
private fun SelectionBar(a: MainActivity) {
    val total = a.folderItems(a.openFolderId).size
    Surface(color = Color(0x33FF7EA6), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = a::clearSelection) { Icon(Icons.Default.Close, "取消多選") }
                Text("已選 ${a.selection.size} 首", fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                TextButton(onClick = a::selectAll) {
                    Text(if (a.selection.size == total) "全不選" else "全選", color = Pink, fontWeight = FontWeight.Bold)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FolderAction("加到…", R.drawable.ic_playlist_add, primary = true, modifier = Modifier.weight(1f)) { a.pickTarget = false }
                FolderAction("移到…", R.drawable.ic_folder, modifier = Modifier.weight(1f)) { a.pickTarget = true }
                FolderAction("移除", R.drawable.ic_delete, modifier = Modifier.weight(1f)) { a.deleteSelected() }
            }
        }
    }
}

/** 資料夾切換列：點一下切換，最後一顆新增資料夾。放不下時自動換行，全部都看得到。 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FolderChips(a: MainActivity) {
    FlowRow(
        Modifier.fillMaxWidth().padding(bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        a.folders.forEach { f ->
            val playing = f.id == a.playingFolderId
            FilterChip(
                selected = f.id == a.openFolderId,
                onClick = { a.openFolder(f.id) },
                label = { Text(f.name, maxLines = 1) },
                leadingIcon = {
                    if (playing) Icon(painterResource(R.drawable.ic_equalizer), "播放中", modifier = Modifier.size(16.dp))
                },
                shape = RoundedCornerShape(50),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Card, labelColor = Color.White,
                    selectedContainerColor = Pink, selectedLabelColor = Color(0xFF2A0716),
                    selectedLeadingIconColor = Color(0xFF2A0716),
                ),
                border = null,
            )
        }
        FilterChip(
            selected = false,
            onClick = { a.folderDialog = MainActivity.FolderDialog.New },
            label = { Text("新資料夾") },
            leadingIcon = { Icon(Icons.Default.Add, null, tint = Pink, modifier = Modifier.size(16.dp)) },
            shape = RoundedCornerShape(50),
            colors = FilterChipDefaults.filterChipColors(containerColor = Color.Transparent, labelColor = Pink),
            border = FilterChipDefaults.filterChipBorder(enabled = true, selected = false, borderColor = Pink),
        )
    }
}

/** 資料夾按鈕：圖示在上、文字在下，字再大也不會被擠成直排。 */
@Composable
private fun FolderAction(
    label: String, icon: Int, primary: Boolean = false, enabled: Boolean = true,
    modifier: Modifier = Modifier, onClick: () -> Unit,
) {
    val bg = when {
        !enabled -> Color(0x14FFFFFF)
        primary -> Pink
        else -> Color(0x1FFFFFFF)
    }
    val fg = when {
        !enabled -> Color(0x66FFFFFF)
        primary -> Color(0xFF2A0716)
        else -> Color.White
    }
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(painterResource(icon), null, tint = fg, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, color = fg, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
    }
}

/** 目前資料夾的資訊與動作：播放、隨機、離線下載、改名、清除、刪除。 */
@Composable
private fun FolderCard(a: MainActivity) {
    val f = a.openFolder
    val items = a.folderItems(f.id)
    val offline = remember(f.id, items.size, a.player.cacheTick) { a.offlineCount(f.id) }
    var menu by remember { mutableStateOf(false) }
    Surface(color = Card, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.ic_folder), null, tint = Pink, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    f.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1,
                    overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
                )
                Box {
                    IconButton(onClick = { menu = true }) { Icon(Icons.Default.MoreVert, "資料夾選單") }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        DropdownMenuItem(
                            text = { Text("重新命名") },
                            leadingIcon = { Icon(Icons.Default.Edit, null) },
                            onClick = { menu = false; a.folderDialog = MainActivity.FolderDialog.Rename(f) },
                        )
                        DropdownMenuItem(
                            text = { Text("一鍵清除歌曲") },
                            leadingIcon = { Icon(Icons.Default.Close, null) },
                            enabled = items.isNotEmpty(),
                            onClick = { menu = false; a.confirmClear = true },
                        )
                        DropdownMenuItem(
                            text = { Text("刪除這個資料夾") },
                            leadingIcon = { Icon(Icons.Default.Delete, null) },
                            onClick = { menu = false; a.folderDialog = MainActivity.FolderDialog.Delete(f) },
                        )
                    }
                }
            }
            Text(
                buildString {
                    append("${items.size} 首")
                    if (items.isNotEmpty()) append("・已可離線 $offline 首")
                    if (f.id == a.playingFolderId) append("・播放中")
                },
                color = Muted, fontSize = 12.sp, modifier = Modifier.padding(start = 30.dp),
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FolderAction("播放", R.drawable.ic_play, primary = true, enabled = items.isNotEmpty(), modifier = Modifier.weight(1f)) {
                    a.playFolder(f.id, 0, shuffle = false)
                }
                FolderAction("隨機", R.drawable.ic_shuffle, enabled = items.isNotEmpty(), modifier = Modifier.weight(1f)) {
                    a.playFolder(f.id, (items.indices).randomOrNull() ?: 0, shuffle = true)
                }
                FolderAction("離線", R.drawable.ic_download, enabled = items.isNotEmpty(), modifier = Modifier.weight(1f)) {
                    a.downloadFolder(f.id)
                }
            }
        }
    }
}

/** 固定在底部的進度條＋播放鍵：跑步時不用捲動就按得到。 */
@Composable
private fun ControlDock(a: MainActivity) {
    Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 2.dp)) {
        Progress(a)
        Controls(a)
    }
}

@Composable
private fun Header(a: MainActivity) {
    var menu by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().padding(bottom = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text("隨身聽", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.width(8.dp))
                Text(a.versionText, color = Muted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 5.dp))
            }
            Text("YouTube・MP3・MP4", color = Muted, fontSize = 12.sp, maxLines = 1)
        }
        Box {
            IconButton(onClick = { menu = true }) { Icon(Icons.Default.MoreVert, "選單") }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(
                    text = { Text("加入單一檔案（MP3 / MP4）") },
                    leadingIcon = { Icon(painterResource(R.drawable.ic_music), null) },
                    onClick = { menu = false; a.pickFiles.launch(arrayOf("audio/*", "video/*")) },
                )
                DropdownMenuItem(
                    text = { Text("離線下載整個清單") },
                    leadingIcon = { Icon(painterResource(R.drawable.ic_download), null) },
                    onClick = { menu = false; a.downloadAll() },
                )
                DropdownMenuItem(
                    text = { Text("允許背景播放（關閉省電限制）") },
                    leadingIcon = { Icon(painterResource(R.drawable.ic_run), null) },
                    onClick = { menu = false; a.openBatterySettings() },
                )
                DropdownMenuItem(
                    text = { Text("檢查更新（目前 ${a.versionText}）") },
                    leadingIcon = { Icon(Icons.Default.Refresh, null) },
                    onClick = { menu = false; a.checkForUpdate(manual = true) },
                )
                DropdownMenuItem(
                    text = { Text("清空播放清單") },
                    leadingIcon = { Icon(Icons.Default.Close, null) },
                    onClick = { menu = false; a.confirmClear = true },
                )
                DropdownMenuItem(
                    text = { Text("狀態列顯示音符圖示（系統設定）") },
                    leadingIcon = { Icon(painterResource(R.drawable.ic_music), null) },
                    onClick = { menu = false; a.openStatusBarSettings() },
                )
                DropdownMenuItem(
                    text = { Text("隨身聽的播放通知設定") },
                    leadingIcon = { Icon(painterResource(R.drawable.ic_music), null) },
                    onClick = { menu = false; a.openNotificationSettings() },
                )
            }
        }
    }
}

@Composable
private fun NowPlaying(a: MainActivity) {
    val s = a.player
    val scale by animateFloatAsState(if (s.isPlaying || s.buffering) 1f else 0.9f, label = "art")
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (s.hasVideo) {
            val c = s.controller
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = false
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                        player = c
                    }
                },
                update = { it.player = c },
                onRelease = { it.player = null },
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black),
            )
        } else {
            Box(
                Modifier
                    .fillMaxWidth(0.66f)
                    .aspectRatio(1f)
                    .scale(scale)
                    .shadow(24.dp, RoundedCornerShape(28.dp))
                    .clip(RoundedCornerShape(28.dp))
                    .background(Brush.linearGradient(listOf(Pink, Violet))),
                contentAlignment = Alignment.Center,
            ) {
                val art = s.meta.artworkData ?: s.meta.artworkUri
                if (art != null) {
                    AsyncImage(art, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Icon(painterResource(R.drawable.ic_music), null, tint = Color.White, modifier = Modifier.size(96.dp))
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(
            s.meta.title?.toString() ?: if (s.queue.isEmpty()) "準備好開跑了嗎？" else "—",
            fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
            maxLines = 2, overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            s.meta.artist?.toString() ?: "加入歌曲開始播放",
            color = Muted, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Progress(a: MainActivity) {
    val s = a.player
    var pos by remember { mutableLongStateOf(0L) }
    var dragging by remember { mutableStateOf(false) }
    var dragValue by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(s.controller) {
        while (true) {
            val c = s.controller
            if (c != null && !dragging) pos = c.currentPosition
            delay(500)
        }
    }
    val dur = s.durationMs
    val fraction = if (dur > 0) (pos.toFloat() / dur).coerceIn(0f, 1f) else 0f
    Column {
        Slider(
            value = if (dragging) dragValue else fraction,
            onValueChange = { dragging = true; dragValue = it },
            onValueChangeFinished = {
                if (dur > 0) {
                    pos = (dragValue * dur).toLong()
                    a.seekTo(pos)
                }
                dragging = false
            },
            enabled = dur > 0,
            colors = SliderDefaults.colors(
                thumbColor = Color.White, activeTrackColor = Pink, inactiveTrackColor = Color(0x33FFFFFF),
            ),
        )
        Row(Modifier.fillMaxWidth()) {
            val shown = if (dragging) (dragValue * dur).toLong() else pos
            Text(Links.formatDuration(shown), color = Muted, fontSize = 12.sp)
            Spacer(Modifier.weight(1f))
            Text(Links.formatDuration(dur), color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun Controls(a: MainActivity) {
    val s = a.player
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = a::toggleShuffle) {
            Icon(painterResource(R.drawable.ic_shuffle), "隨機", tint = if (s.shuffle) Pink else Muted)
        }
        IconButton(onClick = a::prev, modifier = Modifier.size(56.dp)) {
            Icon(painterResource(R.drawable.ic_prev), "上一首", modifier = Modifier.size(36.dp))
        }
        Box(
            Modifier
                .size(68.dp)
                .shadow(12.dp, CircleShape)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Pink, Violet)))
                .clickable { a.togglePlay() },
            contentAlignment = Alignment.Center,
        ) {
            if (s.buffering) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 3.dp, modifier = Modifier.size(34.dp))
            } else {
                Icon(
                    painterResource(if (s.isPlaying) R.drawable.ic_pause else R.drawable.ic_play),
                    if (s.isPlaying) "暫停" else "播放", tint = Color.White, modifier = Modifier.size(42.dp),
                )
            }
        }
        IconButton(onClick = a::next, modifier = Modifier.size(56.dp)) {
            Icon(painterResource(R.drawable.ic_next), "下一首", modifier = Modifier.size(36.dp))
        }
        IconButton(onClick = a::cycleRepeat) {
            Icon(
                painterResource(if (s.repeat == Player.REPEAT_MODE_ONE) R.drawable.ic_repeat_one else R.drawable.ic_repeat),
                "重複", tint = if (s.repeat == Player.REPEAT_MODE_OFF) Muted else Pink,
            )
        }
    }
}

@Composable
private fun AddBar(a: MainActivity) {
    var text by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current
    val focus = LocalFocusManager.current
    Surface(color = Card, shape = RoundedCornerShape(22.dp), modifier = Modifier.padding(top = 24.dp)) {
        Column(Modifier.padding(14.dp)) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                placeholder = { Text("貼上 YouTube 網址（影片或播放清單）", fontSize = 14.sp) },
                trailingIcon = {
                    if (text.isEmpty()) {
                        IconButton(onClick = { text = clipboard.getText()?.text ?: "" }) {
                            Icon(painterResource(R.drawable.ic_paste), "貼上")
                        }
                    } else {
                        IconButton(onClick = { text = "" }) { Icon(Icons.Default.Close, "清除") }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    if (text.isNotBlank()) { a.addFromText(text); text = ""; focus.clearFocus() }
                }),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Pink, unfocusedBorderColor = Color(0x33FFFFFF),
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.horizontalGradient(listOf(Pink, Violet)))
                        .clickable(enabled = !a.player.busy) {
                            val t = text.ifBlank { clipboard.getText()?.text ?: "" }
                            if (t.isNotBlank()) { a.addFromText(t); text = ""; focus.clearFocus() }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    if (a.player.busy) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Add, null, tint = Color.White)
                            Spacer(Modifier.width(4.dp))
                            Text("加入網址", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                OutlinedButton(
                    onClick = { a.pickFolder.launch(null) },
                    enabled = !a.scanning,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(46.dp),
                ) {
                    if (a.scanning) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    } else {
                        Icon(painterResource(R.drawable.ic_folder), null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text("本機資料夾")
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TrackRow(
    title: String,
    subtitle: String,
    thumb: Any?,
    current: Boolean,
    playing: Boolean,
    offline: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (current) Color(0x26FF7EA6) else Color.Transparent)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)).background(Color(0x22FFFFFF)),
            contentAlignment = Alignment.Center,
        ) {
            if (thumb != null) {
                AsyncImage(thumb, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Icon(painterResource(R.drawable.ic_music), null, tint = Muted)
            }
            if (playing) {
                Box(Modifier.fillMaxSize().background(Color(0x88000000)), contentAlignment = Alignment.Center) {
                    Icon(painterResource(R.drawable.ic_equalizer), null, tint = Pink, modifier = Modifier.size(24.dp))
                }
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title, maxLines = 1, overflow = TextOverflow.Ellipsis,
                fontWeight = if (current) FontWeight.Bold else FontWeight.Normal,
                color = if (current) Pink else Color.White, fontSize = 15.sp,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (offline) {
                    Icon(painterResource(R.drawable.ic_download), "可離線", tint = Color(0xFF7CE0A3), modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(3.dp))
                }
                Text(subtitle, maxLines = 1, overflow = TextOverflow.Ellipsis, color = Muted, fontSize = 12.sp)
            }
        }
        trailing()
    }
}

@Composable
private fun MiniPlayer(a: MainActivity, onOpen: () -> Unit) {
    val s = a.player
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onOpen).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(42.dp).clip(RoundedCornerShape(10.dp)).background(Color(0x22FFFFFF))) {
            val art = s.meta.artworkData ?: s.meta.artworkUri
            if (art != null) AsyncImage(art, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(s.meta.title?.toString() ?: "—", maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(s.meta.artist?.toString() ?: "", maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 12.sp, color = Muted)
        }
        IconButton(onClick = a::togglePlay) {
            Icon(painterResource(if (s.isPlaying) R.drawable.ic_pause else R.drawable.ic_play), null, tint = Pink)
        }
        IconButton(onClick = a::next) { Icon(painterResource(R.drawable.ic_next), null) }
    }
}

// ============================ 搜尋頁 ============================

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun SearchScreen(a: MainActivity, pad: PaddingValues) {
    val st = a.search
    if (st.openList != null) {
        ListDetail(a, pad)
        return
    }
    val focus = LocalFocusManager.current
    val listState: LazyListState = rememberLazyListState()
    val results = st.visible()

    val nearEnd by remember {
        derivedStateOf {
            val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            last >= listState.layoutInfo.totalItemsCount - 4
        }
    }
    LaunchedEffect(nearEnd, st.results.size) {
        if (nearEnd && st.searched && st.results.isNotEmpty()) a.searchMore()
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().imePadding(),
        contentPadding = PaddingValues(
            start = 16.dp, end = 16.dp,
            top = pad.calculateTopPadding() + 8.dp, bottom = pad.calculateBottomPadding() + 16.dp,
        ),
    ) {
        item { Column {
            Text("搜尋 YouTube", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(bottom = 12.dp))
            OutlinedTextField(
                value = st.query,
                onValueChange = { st.query = it },
                singleLine = true,
                placeholder = { Text("歌名、歌手、BPM…") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = {
                    if (st.query.isNotEmpty()) IconButton(onClick = { st.query = "" }) { Icon(Icons.Default.Close, "清除") }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focus.clearFocus(); a.runSearch() }),
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Pink, unfocusedBorderColor = Color(0x33FFFFFF),
                    focusedContainerColor = Card, unfocusedContainerColor = Card,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            TargetFolderRow(a)
        } }
        item { Column {
            ChipRow("類型") {
                YouTube.Kind.entries.forEach { k ->
                    Chip(k.label, st.kind == k) {
                        st.kind = k
                        if (st.query.isNotBlank()) a.runSearch()
                    }
                }
            }
            ChipRow("長度") {
                DurationFilter.entries.forEach { d -> Chip(d.label, st.duration == d) { st.duration = d } }
            }
            ChipRow("運動快選") {
                runningPresets.forEach { p -> Chip(p.label, false) { focus.clearFocus(); a.applyPreset(p) } }
            }
        } }

        when {
            st.loading -> item {
                Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Pink)
                }
            }
            st.error != null -> item {
                Text(st.error ?: "", color = Pink, modifier = Modifier.padding(vertical = 24.dp))
            }
            st.searched && results.isEmpty() -> item {
                Text("沒有符合條件的結果，試試放寬長度篩選", color = Muted, modifier = Modifier.padding(vertical = 24.dp))
            }
            !st.searched -> item {
                Text(
                    "提示：點「運動快選」一鍵找跑步音樂。\n點歌曲＝試聽（亮起的那首），按 ＋ 才加入清單；點專輯 / 歌單可展開曲目。",
                    color = Muted, fontSize = 13.sp, modifier = Modifier.padding(vertical = 20.dp),
                )
            }
        }

        if (!st.loading) {
            itemsIndexed(results, key = { i, r -> "${r.id}-$i" }) { _, r ->
                val listLabel = if (st.kind == YouTube.Kind.ALBUMS) "專輯" else "歌單"
                ResultRow(a, r, if (r.isPlaylist) listLabel else null)
            }
            if (st.loadingMore) item {
                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Pink, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                }
            }
        }
    }
}

/** 搜尋結果一列：歌曲點一下試聽（光棒），＋ 加入；專輯 / 歌單點一下展開。 */
@Composable
private fun ResultRow(a: MainActivity, r: YouTube.Result, listLabel: String?) {
    val st = a.search
    val previewing = !r.isPlaylist && st.previewId == r.id
    val sub = buildString {
        if (listLabel != null) {
            append(listLabel)
            if (r.subtitle.isNotBlank()) append(" · ").append(r.subtitle)
        } else {
            if (previewing) append(if (st.previewLoading) "載入試聽中… · " else "試聽中 · ")
            append(r.subtitle)
            if (r.durationSec > 0) append(" · ").append(Links.formatDuration(r.durationSec * 1000))
        }
    }
    TrackRow(
        title = r.title, subtitle = sub, thumb = r.thumb,
        current = previewing, playing = previewing && !st.previewLoading, offline = false,
        onClick = { if (r.isPlaylist) a.openList(r) else a.togglePreview(r) },
        trailing = {
            IconButton(onClick = { a.addResult(r) }) {
                Icon(Icons.Default.Add, "加入清單", tint = Pink)
            }
        },
    )
}

/** 專輯 / 歌單展開頁 */
@Composable
private fun ListDetail(a: MainActivity, pad: PaddingValues) {
    val st = a.search
    val list = st.openList ?: return
    BackHandler { a.stopPreview(); a.closeList() }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp, end = 16.dp,
            top = pad.calculateTopPadding() + 8.dp, bottom = pad.calculateBottomPadding() + 16.dp,
        ),
    ) {
        item {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { a.stopPreview(); a.closeList() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回")
                    }
                    Text("返回搜尋結果", color = Muted, fontSize = 14.sp)
                }
                Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(96.dp).clip(RoundedCornerShape(16.dp)).background(Card)) {
                        if (list.thumb != null) {
                            AsyncImage(list.thumb, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(list.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(list.subtitle, color = Muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = a::addAllTracks,
                            enabled = st.tracks.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(containerColor = Pink),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("全部加入（${st.tracks.size} 首）")
                        }
                    }
                }
                Text("點歌曲試聽，按 ＋ 單首加入", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 4.dp))
            }
        }
        if (st.tracksLoading) item {
            Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Pink)
            }
        }
        itemsIndexed(st.tracks, key = { i, r -> "${r.id}-$i" }) { _, r -> ResultRow(a, r, null) }
    }
}

@Composable
private fun ChipRowSimple(options: List<String>, onPick: (String) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEach { o ->
            FilterChip(selected = false, onClick = { onPick(o) }, label = { Text(o, fontSize = 12.sp) }, shape = RoundedCornerShape(50))
        }
    }
}

/** 搜尋頁：選擇按 ＋ 時要加到哪個資料夾。 */
@Composable
private fun TargetFolderRow(a: MainActivity) {
    var open by remember { mutableStateOf(false) }
    Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("按 ＋ 加入到", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.width(6.dp))
        Box {
            Surface(color = Card, shape = RoundedCornerShape(50), modifier = Modifier.clickable { open = true }) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.ic_folder), null, tint = Pink, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(a.openFolder.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("  ▾", color = Muted, fontSize = 12.sp)
                }
            }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                a.folders.forEach { f ->
                    DropdownMenuItem(text = { Text(f.name) }, onClick = { open = false; a.openFolder(f.id) })
                }
                DropdownMenuItem(
                    text = { Text("＋ 新資料夾", color = Pink) },
                    onClick = { open = false; a.folderDialog = MainActivity.FolderDialog.New },
                )
            }
        }
    }
}

@Composable
private fun ChipRow(label: String, content: @Composable () -> Unit) {
    Column(Modifier.padding(top = 12.dp)) {
        Text(label, color = Muted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 4.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) { content() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Chip(text: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text) },
        shape = RoundedCornerShape(50),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Card,
            labelColor = Color.White,
            selectedContainerColor = Pink,
            selectedLabelColor = Color(0xFF2A0716),
        ),
        border = null,
    )
}
