package model

data class Fighter(
    var id: Int = 0,
    var name: String,
    var nickname: String,
    var age: Int,
    var nationality: String,
    var weightClass: String,
    var specialisms: List<String>,
    var wins: Int = 0,
    var losses: Int = 0,
    var draws: Int = 0
) {
    override fun toString(): String {
        return """
            ID: $id
            Name: $name
            Nickname: $nickname
            Age: $age
            Nationality: $nationality
            Weight Class: $weightClass
            Specialisms: ${specialisms.joinToString(", ")}
            Record: $wins-$losses-$draws
        """.trimIndent()
    }
}