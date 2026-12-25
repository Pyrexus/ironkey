package com.ironkey.app.update

/** IronKey tags sort numerically, with alpha, beta and rc builds before the final release. */
internal data class ReleaseVersion private constructor(
    val major: Int,
    val minor: Int,
    val patch: Int,
    val stage: String,
    val revision: Int,
) : Comparable<ReleaseVersion> {
    private val stable: Boolean get() = stage.isEmpty()

    fun canUpgradeTo(candidate: ReleaseVersion, prerelease: Boolean): Boolean =
        candidate > this && (!stable || (candidate.stable && !prerelease))

    override fun compareTo(other: ReleaseVersion): Int = compareValuesBy(
        this,
        other,
        { it.major },
        { it.minor },
        { it.patch },
        { it.stable },
        { it.stage },
        { it.revision },
    )

    companion object {
        private val pattern = Regex(
            """v?([0-9]{1,9})[.]([0-9]{1,9})[.]([0-9]{1,9})(?:-(alpha|beta|rc)[.-]?([0-9]{1,9}))?""",
        )

        fun parse(tag: String): ReleaseVersion? {
            val groups = pattern.matchEntire(tag)?.groupValues ?: return null
            return ReleaseVersion(
                major = groups[1].toInt(),
                minor = groups[2].toInt(),
                patch = groups[3].toInt(),
                stage = groups[4],
                revision = groups[5].toIntOrNull() ?: 0,
            )
        }
    }
}
