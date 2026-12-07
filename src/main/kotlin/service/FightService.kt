package service

import model.Fight
import model.Fighter

class FightService(
    private val fighterService: FighterService,
    private val tournamentService: TournamentService
) {

    private val fights = ArrayList<Fight>()
    private var lastId = 0

    // Generates a unique fight ID
    private fun getId(): Int = lastId++

    // Adds a fight
    fun addFight(fight: Fight): Boolean {
        if (!isValidFight(fight)) {
            return false
        }

        if (!adjustRecords(null, fight)) {
            return false
        }

        return fights.add(fight.copy(id = getId()))
    }

    // Lists all fights
    fun getFights(): List<Fight> {
        return fights.map { it.copy() }
    }

    // Finds a fight by ID
    fun findFight(id: Int): Fight? {
        return fights.find { it.id == id }?.copy()
    }

    // Updates a fight
    fun updateFight(id: Int, updated: Fight): Boolean {
        val index = fights.indexOfFirst { it.id == id }

        if (index == -1 || !isValidFight(updated)) {
            return false
        }

        if (!adjustRecords(fights[index], updated)) {
            return false
        }

        fights[index] = updated.copy(id = id)

        return true
    }

    // Deletes a fight
    fun deleteFight(id: Int): Boolean {
        val fight = findFight(id) ?: return false

        if (!adjustRecords(fight, null)) {
            return false
        }

        return fights.removeIf { it.id == id }
    }

    // Counts registered fights
    fun numberOfFights(): Int {
        return fights.size
    }

    // Finds fights belonging to a fighter
    fun getFightsByFighter(fighterId: Int): List<Fight> {
        return getFights().filter {
            it.fighterId == fighterId
        }
    }

    // Finds fights belonging to a tournament
    fun getFightsByTournament(tournamentId: Int): List<Fight> {
        return getFights().filter {
            it.tournamentId == tournamentId
        }
    }

    // Restores saved fights without changing records
    fun restoreFights(saved: List<Fight>) {

        require(saved.all {
            isValidFight(it) &&
                    it.id in 0 until Int.MAX_VALUE
        })

        require(
            saved.map { it.id }.distinct().size == saved.size
        )

        for (fighter in fighterService.getFighters()) {

            val linked = saved.filter {
                it.fighterId == fighter.id
            }

            require(
                fighter.wins >= linked.count {
                    it.result == "Win"
                }
            )

            require(
                fighter.losses >= linked.count {
                    it.result == "Loss"
                }
            )

            require(
                fighter.draws >= linked.count {
                    it.result == "Draw"
                }
            )
        }

        fights.clear()
        fights.addAll(saved.map { it.copy() })

        lastId = (fights.maxOfOrNull { it.id } ?: -1) + 1
    }

    // Automatically updates fighter records
    private fun adjustRecords(
        previous: Fight?,
        next: Fight?
    ): Boolean {

        val fighterIds = listOfNotNull(
            previous?.fighterId,
            next?.fighterId
        ).distinct()

        val updatedFighters = ArrayList<Fighter>()

        for (id in fighterIds) {

            val fighter = fighterService.findFighter(id)
                ?.copy() ?: return false

            if (previous != null && previous.fighterId == id) {
                applyResult(fighter, previous.result, -1)
            }

            if (next != null && next.fighterId == id) {
                applyResult(fighter, next.result, 1)
            }

            if (fighter.wins < 0 ||
                fighter.losses < 0 ||
                fighter.draws < 0
            ) {
                return false
            }

            updatedFighters.add(fighter)
        }

        updatedFighters.forEach {
            fighterService.updateFighter(it.id, it)
        }

        return true
    }

    // Applies or reverses a fight result
    private fun applyResult(
        fighter: Fighter,
        result: String,
        amount: Int
    ) {
        when (result) {
            "Win" -> fighter.wins += amount
            "Loss" -> fighter.losses += amount
            "Draw" -> fighter.draws += amount
        }
    }

    // Validates fight information
    private fun isValidFight(fight: Fight): Boolean {
        return fighterService.findFighter(fight.fighterId) != null &&
                tournamentService.findTournament(fight.tournamentId) != null &&
                fight.opponent.isNotBlank() &&
                fight.result in listOf(
            "Win", "Loss", "Draw", "Pending"
        ) &&
                (fight.result == "Pending" ||
                        fight.method.isNotBlank())
    }
}