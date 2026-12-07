package model

data class Tournament(
    var id: Int = 0,
    var name: String,
    var promotion: String,
    var location: String,
    var date: String
){
    override fun toString(): String {
        return """
            ID: $id
            Tournament: $name
            Promotion: $promotion 
            Location: $location 
            Date: $date
        """.trimIndent()
    }
}
