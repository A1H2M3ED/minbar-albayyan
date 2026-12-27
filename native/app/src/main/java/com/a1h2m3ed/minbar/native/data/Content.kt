package com.a1h2m3ed.minbar.native.data

import android.content.Context
import org.json.JSONObject

data class Ayah(val text: String, val ref: String)
data class Section(val title: String, val body: String)
data class Sheikh(
    val name: String,
    val years: String,
    val short: String,
    val img: String,
    val sections: List<Section>
)
data class Sermon(val id: String, val title: String, val minutes: Int, val size: String)

object Content {
    var ayat: List<Ayah> = emptyList(); private set
    var sheikhs: List<Sheikh> = emptyList(); private set
    var sermons: Map<String, List<Sermon>> = emptyMap(); private set

    private val sectionTitles = mapOf(
        "born" to "المولد والنشأة",
        "edu" to "التعليم والعمل",
        "died" to "الوفاة",
        "works" to "الأعمال",
        "letter" to "كلمة"
    )

    fun load(ctx: Context) {
        if (sheikhs.isNotEmpty()) return
        val raw = ctx.assets.open("content.json").bufferedReader().use { it.readText() }
        val root = JSONObject(raw)

        val a = root.optJSONArray("ayat") ?: return
        ayat = (0 until a.length()).map { i ->
            val o = a.getJSONObject(i)
            Ayah(o.optString("text"), o.optString("ref"))
        }

        val s = root.optJSONArray("sheikhs") ?: return
        sheikhs = (0 until s.length()).map { i ->
            val o = s.getJSONObject(i)
            val secs = sectionTitles.mapNotNull { (k, title) ->
                val body = o.optString(k, "")
                if (body.isBlank() || k == "letter") null else Section(title, body)
            }
            Sheikh(
                name = o.optString("n"),
                years = o.optString("y"),
                short = o.optString("short"),
                img = o.optString("img"),
                sections = secs
            )
        }

        val sr = root.optJSONObject("sermons")
        if (sr != null) {
            sermons = sr.keys().asSequence().associateWith { key ->
                val arr = sr.optJSONArray(key) ?: return@associateWith emptyList<Sermon>()
                (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    Sermon(o.optString("id"), o.optString("t"), o.optInt("d"), o.optString("size"))
                }
            }
        }
    }
}
