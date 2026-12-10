import org.gradle.accessors.dm.LibrariesForLibs
import org.gradle.api.Project
import org.gradle.kotlin.dsl.the

/** Le catalogue `libs`, depuis un plugin de convention. */
internal val Project.libs: LibrariesForLibs get() = the<LibrariesForLibs>()

/** Espace de noms dérivé du chemin du module : `:core:data` → `tech.foyang.pisca.core.data`. */
internal val Project.piscaNamespace: String
    get() = "tech.foyang.pisca" + path.replace(':', '.').replace('-', '_')

internal object Android {
    const val COMPILE_SDK = 37

    /** Compose 1.13 exige la plateforme 37.1 (métadonnées AAR) ; avenant à l'ADR-001 §7. */
    const val COMPILE_SDK_MINOR = 1
    const val TARGET_SDK = 37
    const val MIN_SDK = 24
}
