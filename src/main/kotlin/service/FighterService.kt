package service

import model.Fighter

class FighterService {

    private val fighters = ArrayList<Fighter>()

    private var lastId = 0

    private fun getId(): Int = lastId++

    // Add a fighter
    fun addFighter(fighter: Fighter): Boolean {
        if (!isValidFighter(fighter)) {
            return false
        }

        return fighters.add(fighter.copy(id = getId()))
    }

    // List all the fighters
    fun getFighters(): List<Fighter> {
        return fighters.toList()
    }

    // Finds a fighter by its ID
    fun findFighter(id: Int): Fighter? {
        return fighters.find { it.id == id }
    }

    // Updates fighter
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

    // Counts the amount of registered fighters
    fun numberOfFighters(): Int {
        return fighters.size
    }

    // Validates the fighter information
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