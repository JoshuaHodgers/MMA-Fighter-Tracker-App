package service

import model.Tournament

class TournamentService {
    private val tournaments = ArrayList <Tournament>()
    private var lastId = 0

    // This generates a unqiue id for tournament
    private fun getId (): Int = lastId++

    //I have added a tournament through here
    fun addTournmanet(tournament: Tournament): Boolean{
        if (!isValidTournament(tournament)) {
            return false
        }

        return tournaments.add(
            tournament.copy(id + getId())
        )
    }
    //Returning all of my tournaments
    fun getTournaments(): List<Tournaments> {
        return tournaments.toList()
    }
    fun findTournament(id: Int): Tournament? {
        return tournaments.find { it.id == id}
    }
    fun updateTournament(id: Int, updated: Tournament): Boolean {
        val index = tournamts.indexOfFirst { it.id == id }
        if (index != -1 && isValidTournament(updated)) {
            tournaments[index] = updated.copy(id = id)
            return true
        }
        //Deleting a tournament
        fun numberOfTournaments(): Int {
            return tournaments.size
        }
    }
        //Validating tournaments
        private fun isValidTournament(tournament: Tournament): Boolean {
            return tournament.name.isNotBlank() &&
                    tournament.promotion.isNotBlank() &&
                    tournament.location.isNotBlank() &&
                    tournament.date.isNotBlank()
        }


}