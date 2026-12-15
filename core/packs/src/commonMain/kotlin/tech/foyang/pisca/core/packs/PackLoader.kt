package tech.foyang.pisca.core.packs

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject

/**
 * Lit un pack au premier accès, le valide, puis le garde en mémoire (ADR-007 §1). [read] rend les
 * octets d'un chemin relatif au dossier des packs, par exemple `species/clarias-gariepinus.json`.
 */
public class PackLoader(
    private val read: suspend (String) -> ByteArray,
) {
    private val mutex = Mutex()
    private val cache = mutableMapOf<String, Pack>()

    /** @throws InvalidPackException si le pack est illisible ou invalide. */
    public suspend fun load(path: String): Pack =
        mutex.withLock {
            cache.getOrPut(path) { parse(path, read(path).decodeToString()) }
        }

    private fun parse(
        path: String,
        text: String,
    ): Pack {
        val json =
            runCatching { Json.parseToJsonElement(text).jsonObject }
                .getOrElse { throw InvalidPackException(path, listOf("JSON illisible : ${it.message}")) }
        val errors = PackValidator.validate(json)
        if (errors.isNotEmpty()) throw InvalidPackException(path, errors)
        return Pack(
            type = checkNotNull(PackType.of(json.string("packType"))) { "packType déjà validé par PackValidator" },
            id = json.string("id"),
            version = json.string("version"),
            schemaVersion = (json.getValue("schemaVersion") as JsonPrimitive).int,
            content = json,
        )
    }

    private fun JsonObject.string(key: String): String = (getValue(key) as JsonPrimitive).content
}
