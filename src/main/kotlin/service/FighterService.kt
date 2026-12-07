package service

import model.Fighter

class FighterService {

    private val fighters = ArrayList<Fighter>()
    private var lastId = 0

    // Generates a unique fighter ID
    private fun getId(): Int = lastId++

    // Adds a fighter
    fun addFighter(fighter: Fighter): Boolean {
        if (!isValidFighter(fighter)) {
            return false
        }

        return fighters.add(fighter.copy(id = getId()))
    }

    // Lists all fighters
    fun getFighters(): List<Fighter> {
        return fighters.toList()
    }

    // Finds a fighter by ID
    fun findFighter(id: Int): Fighter? {
        return fighters.find { it.id == id }
    }

    // Updates a fighter
    fun updateFighter(id: Int, updated: Fighter): Boolean {
        val index = fighters.indexOfFirst { it.id == id }

        if (index != -1 && isValidFighter(updated)) {
            fighters[index] = updated.copy(id = id)
            return true
        }

        return false
    }

    // Deletes a fighter
    fun deleteFighter(id: Int): Boolean {
        return fighters.removeIf { it.id == id }
    }

    // Counts registered fighters
    fun numberOfFighters(): Int {
        return fighters.size
    }

    // Restores previously saved fighters
    fun restoreFighters(saved: List<Fighter>) {

        require(saved.all {
            isValidFighter(it) &&
                    it.id in 0 until Int.MAX_VALUE
        })

        require(
            saved.map { it.id }.distinct().size == saved.size
        )

        fighters.clear()
        fighters.addAll(saved.map { it.copy() })

        lastId = (fighters.maxOfOrNull { it.id } ?: -1) + 1
    }

    // Validates fighter information
    private fun isValidFighter(fighter: Fighter): Boolean {
        return fighter.name.isNotBlank() &&
                fighter.nationality.isNotBlank() &&
                fighter.weightClass.isNotBlank() &&
                fighter.age > 0 &&
                fighter.wins >= 0 &&
                fighter.losses >= 0 &&
                fighter.draws >= 0
    }
}