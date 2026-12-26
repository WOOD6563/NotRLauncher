package me.wood.notr.mobileglues

import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import git.artdeell.mojo.Tools
import java.io.File
import java.io.IOException

/** Reads and writes config.json in the folder MgRenderSpec passes as MG_DIR_PATH. */
internal class MGConfigFile {
    private val dir = File(Tools.DIR_DATA, "MobileGlues")
    private val file = File(dir, "config.json")
    val cache = File(dir, "glsl_cache.tmp")
    private var foreignKeys: JsonObject? = null

    fun load(): MGConfig {
        if (!file.exists()) return MGConfig.Default
        val root = JsonParser.parseString(file.readText()).asJsonObject
        foreignKeys = MGConfigCodec.foreignKeysOf(root)
        return MGConfigCodec.decode(root)
    }

    fun save(config: MGConfig) {
        if (!dir.isDirectory && !dir.mkdirs()) throw IOException("Cannot create $dir")
        val json = GsonBuilder().setPrettyPrinting().create()
            .toJson(MGConfigCodec.encode(config, foreignKeys))
        val temp = File(dir, "config.json.new")
        temp.writeText(json)
        if (!temp.renameTo(file)) throw IOException("Cannot save $file")
    }
}
