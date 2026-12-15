package com.rcj.pocketplayer

import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

/** 一個播放資料夾（例如「跑步」「慢跑熱身」「華語」），各自保存歌曲。 */
data class Folder(val id: String, val name: String, val items: List<MediaItem>)

/** 資料夾存在 App 私有空間的 folders.json。 */
object FolderStore {
    private const val FILE = "folders.json"
    const val DEFAULT_ID = "default"

    private fun file(ctx: Context) = File(ctx.filesDir, FILE)

    fun load(ctx: Context): List<Folder> {
        val list = try {
            val arr = JSONArray(file(ctx).readText())
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                val items = o.getJSONArray("items")
                Folder(
                    o.getString("id"),
                    o.getString("name"),
                    List(items.length()) { j -> fromJson(items.getJSONObject(j)) },
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
        return list.ifEmpty { listOf(Folder(DEFAULT_ID, "我的清單", emptyList())) }
    }

    fun save(ctx: Context, folders: List<Folder>) {
        val arr = JSONArray()
        folders.forEach { f ->
            val items = JSONArray()
            f.items.forEach { m -> toJson(m)?.let(items::put) }
            arr.put(JSONObject().put("id", f.id).put("name", f.name).put("items", items))
        }
        // 先寫暫存檔再改名，避免寫到一半當機把資料弄壞
        val tmp = File(ctx.filesDir, "$FILE.tmp")
        tmp.writeText(arr.toString())
        tmp.renameTo(file(ctx))
    }

    fun newId() = UUID.randomUUID().toString().take(8)

    private fun toJson(m: MediaItem): JSONObject? {
        val uri = m.localConfiguration?.uri ?: m.requestMetadata.mediaUri ?: return null
        return JSONObject()
            .put("id", m.mediaId)
            .put("uri", uri.toString())
            .put("t", m.mediaMetadata.title?.toString() ?: "")
            .put("a", m.mediaMetadata.artist?.toString() ?: "")
            .put("art", m.mediaMetadata.artworkUri?.toString() ?: "")
    }

    private fun fromJson(o: JSONObject): MediaItem {
        val id = o.getString("id")
        val art = o.optString("art").takeIf { it.isNotEmpty() }?.let(Uri::parse)
        return Media.item(
            id, Uri.parse(o.getString("uri")), o.optString("t"), o.optString("a"), art,
            cacheKey = if (id.startsWith(Media.YT_PREFIX)) id else null,
        )
    }
}
