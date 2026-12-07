package model

data class Fight(
    var id: Int = 0,
    var fighterId: Int,
    var tournamentId: Int,
    var opponent: String,
    var result: String = "Pending",
    var method: String = ""
){
    override fun toString(): String {
        return """
            Fight ID: $id
            Fighter ID: $fighterId
            Tournament ID: $tournamentId
            Opponent: $opponent
            Result: $result
            Method: $method
        """.trimIndent()
    }
}
