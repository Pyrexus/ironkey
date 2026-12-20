package com.ironkey.core.migration

import com.ironkey.core.model.OtpAccount
import com.ironkey.core.model.OtpAlgorithm
import com.ironkey.core.model.OtpType
import com.ironkey.core.uri.OtpAuthUriParser
import com.ironkey.core.encoding.Base32
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

object AuthenticatorImportParser {
    fun parse(contents: String): List<OtpAccount> {
        val trimmed = contents.trim()
        require(trimmed.isNotEmpty()) { "Import file is empty" }

        val uriLines = trimmed.lineSequence()
            .map(String::trim)
            .filter {
                it.startsWith("otpauth://", ignoreCase = true) ||
                    it.startsWith("otpauth-migration://", ignoreCase = true)
            }
            .toList()
        if (uriLines.isNotEmpty()) {
            return uriLines.flatMap { uri ->
                if (uri.startsWith("otpauth-migration://", ignoreCase = true)) {
                    GoogleAuthMigrationParser.parse(uri)
                } else {
                    listOf(OtpAuthUriParser.parse(uri))
                }
            }
        }

        val root = runCatching { Json.parseToJsonElement(trimmed) }
            .getOrElse { throw IllegalArgumentException("Unsupported or invalid authenticator export") }
        val accounts = mutableListOf<OtpAccount>()
        collectAccounts(root, emptyMap(), accounts)
        require(accounts.isNotEmpty()) { "No supported accounts were found in this export" }
        return accounts.distinctBy { it.identityKey() }
    }

    private fun collectAccounts(
        element: JsonElement,
        inherited: Map<String, String>,
        output: MutableList<OtpAccount>,
    ) {
        when (element) {
            is JsonObject -> {
                val fields = element.entries.mapNotNull { (key, value) ->
                    val primitive = value as? JsonPrimitive ?: return@mapNotNull null
                    primitive.contentOrNull?.let { key.lowercase() to it }
                }.toMap()
                val merged = inherited + fields
                val directSecret = element.entries.any { (key, value) ->
                    key.equals("secret", ignoreCase = true) &&
                        value is JsonPrimitive &&
                        value.contentOrNull?.isNotBlank() == true
                }
                if (directSecret) output += accountFrom(merged)
                element.values.forEach { child -> collectAccounts(child, merged, output) }
            }
            is JsonArray -> element.forEach { child -> collectAccounts(child, inherited, output) }
            else -> Unit
        }
    }

    private fun accountFrom(fields: Map<String, String>): OtpAccount {
        fun value(vararg keys: String): String = keys.firstNotNullOfOrNull { fields[it.lowercase()] }.orEmpty()

        val secret = Base32.normalize(value("secret"))
        require(Base32.decode(secret).isNotEmpty()) { "Export contains an invalid Base32 secret" }
        val rawName = value("label", "account", "accountname", "name", "service")
        val explicitIssuer = value("issuer", "serviceissuer")
        val labelParts = rawName.split(':', limit = 2)
        val issuer = explicitIssuer.ifBlank { if (labelParts.size == 2) labelParts[0].trim() else "" }
        val label = if (labelParts.size == 2 && issuer == labelParts[0].trim()) {
            labelParts[1].trim()
        } else {
            rawName.trim()
        }
        val rawType = value("type", "tokentype", "otp_type").uppercase()
        val type = if (rawType.contains("HOTP") || rawType == "1") OtpType.HOTP else OtpType.TOTP
        val algorithm = when (value("algorithm", "algo").replace("-", "").uppercase()) {
            "SHA256" -> OtpAlgorithm.SHA256
            "SHA512" -> OtpAlgorithm.SHA512
            else -> OtpAlgorithm.SHA1
        }
        val digits = value("digits").toIntOrNull() ?: 6
        val period = value("period", "periodseconds").toIntOrNull() ?: 30
        val counter = value("counter").toLongOrNull() ?: 0L
        require(digits in 6..8) { "Export has unsupported digit count: $digits" }
        require(period > 0) { "Export has invalid period: $period" }

        return OtpAccount(
            issuer = issuer,
            label = label.ifBlank { issuer.ifBlank { "Account" } },
            secretBase32 = secret,
            type = type,
            algorithm = algorithm,
            digits = digits,
            periodSeconds = period,
            counter = counter,
            group = value("group", "groupname"),
        )
    }

    private fun OtpAccount.identityKey(): String =
        issuer.lowercase() + "|" + label.lowercase() + "|" + secretBase32.uppercase()
}
