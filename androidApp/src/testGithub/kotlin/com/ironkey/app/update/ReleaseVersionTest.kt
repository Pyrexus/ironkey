package com.ironkey.app.update

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReleaseVersionTest {
    private fun version(tag: String) = requireNotNull(ReleaseVersion.parse(tag))

    @Test
    fun alphaBuildsFollowNewerPrereleasesAndStableReleases() {
        val installed = version("0.2.0-alpha09")
        assertTrue(installed.canUpgradeTo(version("v0.2.0-alpha10"), prerelease = true))
        assertTrue(installed.canUpgradeTo(version("0.2.0-beta01"), prerelease = true))
        assertTrue(installed.canUpgradeTo(version("0.2.0"), prerelease = false))
        assertFalse(installed.canUpgradeTo(version("v0.2.0-alpha9"), prerelease = true))
        assertFalse(installed.canUpgradeTo(version("v0.1.99"), prerelease = false))
    }

    @Test
    fun stableBuildsOnlyAcceptNewerStableReleases() {
        val installed = version("1.9.0")
        assertTrue(installed.canUpgradeTo(version("v1.10.0"), prerelease = false))
        assertFalse(installed.canUpgradeTo(version("v1.10.0-rc.1"), prerelease = false))
        assertFalse(installed.canUpgradeTo(version("v2.0.0"), prerelease = true))
    }

    @Test
    fun unknownOrMalformedTagsAreIgnored() {
        assertNull(ReleaseVersion.parse("nightly"))
        assertNull(ReleaseVersion.parse("v1.0.0/unexpected"))
        assertNull(ReleaseVersion.parse("v10000000000.0.0"))
    }
}
