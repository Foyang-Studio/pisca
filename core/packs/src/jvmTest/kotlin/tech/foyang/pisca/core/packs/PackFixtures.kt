package tech.foyang.pisca.core.packs

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import java.io.File

/** Les packs réels, lus dans les ressources du module, pour en dériver des copies abîmées. */
object PackFixtures {
    fun file(path: String): ByteArray =
        File("src/commonMain/composeResources/files/packs/$path").takeIf { it.exists() }?.readBytes()
            ?: File("core/packs/src/commonMain/composeResources/files/packs/$path").readBytes()

    fun json(path: String): JsonObject = Json.parseToJsonElement(file(path).decodeToString()).jsonObject

    /** Remplace la valeur au chemin pointé (`a.b.c`) dans une copie du pack. */
    fun JsonObject.with(
        dotted: String,
        value: JsonElement?,
    ): JsonObject {
        val key = dotted.substringBefore('.')
        if ('.' !in dotted) return JsonObject(if (value == null) this - key else this + (key to value))
        return JsonObject(this + (key to getValue(key).jsonObject.with(dotted.substringAfter('.'), value)))
    }
}
