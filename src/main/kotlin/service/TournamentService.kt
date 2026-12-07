package service

import model.Tournament

class TournamentService {

    private val tournaments = ArrayList<Tournament>()
    private var lastId = 0

    // Generates a unique tournament ID
    private fun getId(): Int = lastId++

    // Adds a tournament
    fun addTournament(tournament: Tournament): Boolean {
        if (!isValidTournament(tournament)) {
            return false
        }

        return tournaments.add(
            tournament.copy(id = getId())
        )
    }

    // Lists all tournaments
    fun getTournaments(): List<Tournament> {
        return tournaments.toList()
    }

    // Finds a tournament by ID
    fun findTournament(id: Int): Tournament? {
        return tournaments.find { it.id == id }
    }

    // Updates a tournament
    fun updateTournament(
        id: Int,
        updated: Tournament
    ): Boolean {

        val index = tournaments.indexOfFirst {
            it.id == id
        }

        if (index != -1 && isValidTournament(updated)) {
            tournaments[index] = updated.copy(id = id)
            return true
        }

        return false
    }

    // Deletes a tournament
    fun deleteTournament(id: Int): Boolean {
        return tournaments.removeIf { it.id == id }
    }

    // Counts registered tournaments
    fun numberOfTournaments(): Int {
        return tournaments.size
    }

    // Restores previously saved tournaments
    fun restoreTournaments(saved: List<Tournament>) {

        require(saved.all {
            isValidTournament(it) &&
                    it.id in 0 until Int.MAX_VALUE
        })

        require(
            saved.map { it.id }.distinct().size == saved.size
        )

        tournaments.clear()
        tournaments.addAll(saved.map { it.copy() })

        lastId = (tournaments.maxOfOrNull { it.id } ?: -1) + 1
    }

    // Validates tournament information
    private fun isValidTournament(
        tournament: Tournament
    ): Boolean {
        return tournament.name.isNotBlank() &&
                tournament.promotion.isNotBlank() &&
                tournament.location.isNotBlank() &&
                tournament.date.isNotBlank()
    }
}