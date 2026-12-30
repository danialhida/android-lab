package edu.skku.map.pa2

data class DataModel(
    val id: String? = null,
    val passwd: String? = null,
    val info: UserInfo? = null,
    val reserveinfo : ReserveInfo? = null
) {
    data class UserInfo(
        val name: String? = null,
        val age: Int? = null,
        val gender: String? = null
    )


    data class ReserveInfo(
        val reservation_id: Int? = null,
        val restaurant_id: Int? = null,
        val number_of_people: Int? = null,
        val date: String? = null,
        val time: String? = null
    )
}
