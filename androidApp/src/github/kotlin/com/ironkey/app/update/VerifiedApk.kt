package com.ironkey.app.update

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import com.ironkey.app.BuildConfig
import java.io.File
import java.security.DigestOutputStream
import java.security.MessageDigest

/** Called on IO. Only a complete, verified APK can be handed to the system installer. */
internal fun verifiedApk(context: Context, release: AppRelease, checkActive: () -> Unit): Uri {
    val directory = File(context.cacheDir, "updates").apply { mkdirs() }
    val apk = File.createTempFile("ironkey-", ".part", directory)
    val verified = File(directory, "${release.sha256}.apk")
    try {
        val digest = MessageDigest.getInstance("SHA-256")
        DigestOutputStream(apk.outputStream().buffered(), digest).use { downloadApk(release, it, checkActive) }
        require(apk.length() == release.size && digest.digest().toHexString() == release.sha256)
        verifyPackage(context, apk, release.tag)
        checkActive()
        check(apk.renameTo(verified))
        directory.listFiles()?.filter { it != verified && it.extension == "apk" }?.forEach { it.delete() }
        return FileProvider.getUriForFile(context, "${context.packageName}.updates", verified)
    } finally {
        apk.delete()
    }
}

@Suppress("DEPRECATION")
private fun verifyPackage(context: Context, apk: File, tag: String) {
    val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        PackageManager.GET_SIGNING_CERTIFICATES
    } else {
        PackageManager.GET_SIGNATURES
    }
    val manager = context.packageManager
    val candidate = requireNotNull(manager.getPackageArchiveInfo(apk.path, flags))
    require(candidate.packageName == context.packageName)
    require(candidate.versionName == tag.removePrefix("v"))
    require(PackageInfoCompat.getLongVersionCode(candidate) > BuildConfig.VERSION_CODE.toLong())
    val installed = manager.getPackageInfo(context.packageName, flags).signers()
    require(installed.isNotEmpty() && candidate.signers() == installed)
}

@Suppress("DEPRECATION")
private fun PackageInfo.signers(): Set<Signature> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
    signingInfo?.apkContentsSigners.orEmpty().toSet()
} else {
    signatures.orEmpty().toSet()
}
