package com.hub.weblauncher.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

enum class EntryType {
    URL,
    HTML
}

data class HubItem(
    val id: String,
    val name: String,
    val type: EntryType,
    val target: String,
    val iconKey: String
)

class HubStorage(private val context: Context) {

    private val prefs = context.getSharedPreferences("web_hub_prefs", Context.MODE_PRIVATE)
    private val htmlFolder = File(context.filesDir, "saved_html").apply {
        if (!exists()) mkdirs()
    }

    fun loadItems(): List<HubItem> {
        val rawJson = prefs.getString("hub_items", null) ?: return emptyList()
        return try {
            val array = JSONArray(rawJson)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val type = runCatching {
                        EntryType.valueOf(obj.getString("type"))
                    }.getOrDefault(EntryType.URL)

                    add(
                        HubItem(
                            id = obj.getString("id"),
                            name = obj.getString("name"),
                            type = type,
                            target = obj.getString("target"),
                            iconKey = obj.optString("iconKey", "globe")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveItems(items: List<HubItem>) {
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("name", item.name)
                put("type", item.type.name)
                put("target", item.target)
                put("iconKey", item.iconKey)
            }
            array.put(obj)
        }
        prefs.edit().putString("hub_items", array.toString()).apply()
    }

    fun importHtmlFile(uri: Uri): String? {
        return try {
            val fileName = "${UUID.randomUUID()}.html"
            val destination = File(htmlFolder, fileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                destination.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            fileName
        } catch (_: Exception) {
            null
        }
    }

    fun getHtmlFile(fileName: String): File {
        return File(htmlFolder, fileName)
    }

    fun deleteHtmlFileIfExists(fileName: String) {
        val file = File(htmlFolder, fileName)
        if (file.exists()) {
            file.delete()
        }
    }

    fun resolveDisplayName(uri: Uri): String {
        var displayName: String? = null
        if (uri.scheme == "content") {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index >= 0) {
                        displayName = cursor.getString(index)
                    }
                }
            }
        }
        val raw = displayName ?: uri.lastPathSegment ?: "Page"
        return raw.substringBeforeLast(".").ifBlank { raw }
    }
}
