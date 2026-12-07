package service

import model.Fighter
import model.Tournament
import model.Fight

class ReportService(
    private val fighterService: FighterService,
    private val tournamentService: TournamentService,
    private val fightService: FightService
) {

    // Searches fighters by name or nickname
    fun searchFighters(query: String): List<Fighter> {
        return fighterService.getFighters().filter {
            it.name.contains(query, ignoreCase = true) ||
                    it.nickname.contains(query, ignoreCase = true)
        }
    }

    // Searches tournaments by name, promotion or location
    fun searchTournaments(query: String): List<Tournament> {
        return tournamentService.getTournaments().filter {
            it.name.contains(query, ignoreCase = true) ||
                    it.promotion.contains(query, ignoreCase = true) ||
                    it.location.contains(query, ignoreCase = true)
        }
    }

    // Filters fighters by weight class
    fun filterByWeightClass(weightClass: String): List<Fighter> {
        return fighterService.getFighters().filter {
            it.weightClass.equals(weightClass, ignoreCase = true)
        }
    }

    // Returns upcoming fights
    fun upcomingFights(): List<Fight> {
        return fightService.getFights().filter {
            it.result == "Pending"
        }
    }

    // Returns completed fights
    fun completedFights(): List<Fight> {
        return fightService.getFights().filter {
            it.result != "Pending"
        }
    }

    // Calculates total career fights
    fun totalFights(fighter: Fighter): Long {
        return fighter.wins.toLong() +
                fighter.losses +
                fighter.draws
    }

    // Calculates a fighter's win percentage
    fun winPercentage(fighter: Fighter): Double {
        val total = totalFights(fighter)

        if (total == 0L) {
            return 0.0
        }

        return fighter.wins.toDouble() / total * 100
    }

    // Ranks fighters by their number of wins
    fun rankFightersByWins(): List<Fighter> {
        return fighterService.getFighters().sortedByDescending {
            it.wins
        }
    }

    // Returns undefeated fighters
    fun undefeatedFighters(): List<Fighter> {
        return fighterService.getFighters().filter {
            it.losses == 0 && it.wins > 0
        }
    }

    // Counts completed fights
    fun numberOfCompletedFights(): Int {
        return completedFights().size
    }

    // Counts upcoming fights
    fun numberOfUpcomingFights(): Int {
        return upcomingFights().size
    }
}