package edu.skku.map.finalproject

data class DataModel(
    val id: String? = null,
    val passwd: String? = null,
    val info: UserInfo? = null,
)

data class UserInfo(
    val name: String? = null,
    val age: Int? = null,
    val gender: String? = null
)
