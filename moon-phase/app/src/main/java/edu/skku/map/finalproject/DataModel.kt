package edu.skku.map.finalproject

data class DataModel(
    val id: String,
    val salt: String?,
    val passwordHash: String?,
    val info: UserInfo
)

data class UserInfo(
    val name: String,
    val age: Int? = null,
    val gender: String? = null
)
