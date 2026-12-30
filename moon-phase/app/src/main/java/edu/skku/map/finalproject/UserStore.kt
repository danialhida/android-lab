package edu.skku.map.finalproject

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Accounts saved in the app's private storage. Passwords are kept only as salted hashes. */
class UserStore(private val file: File) {
    private val users: MutableList<DataModel> =
        if (file.exists()) Gson().fromJson(file.readText(), object : TypeToken<MutableList<DataModel>>() {}.type)
        else mutableListOf()

    fun find(id: String): DataModel? = users.find { it.id == id }

    fun login(id: String, password: String): DataModel? {
        val user = find(id) ?: return null
        // Facebook accounts have no password, so they can only use the Facebook button
        val salt = user.salt ?: return null
        val matches = MessageDigest.isEqual(hash(password, salt).toByteArray(), user.passwordHash?.toByteArray())
        return if (matches) user else null
    }

    /** Returns false when the ID is already taken. */
    fun add(id: String, password: String?, info: UserInfo): Boolean {
        if (find(id) != null) return false
        val salt = password?.let {
            Base64.getEncoder().encodeToString(ByteArray(16).also(SecureRandom()::nextBytes))
        }
        val updated = users + DataModel(id, salt, salt?.let { hash(password, it) }, info)
        val copy = File(file.path + ".tmp")
        copy.writeText(Gson().toJson(updated))
        check(copy.renameTo(file) || (file.delete() && copy.renameTo(file))) { "Could not save the account" }
        users.clear()
        users.addAll(updated)
        return true
    }

    private fun hash(password: String, salt: String): String {
        val key = PBEKeySpec(password.toCharArray(), Base64.getDecoder().decode(salt), 120_000, 256)
        return Base64.getEncoder()
            .encodeToString(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(key).encoded)
    }
}
