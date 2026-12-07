import model.Fighter
import model.Tournament
import model.Fight

import service.FighterService
import service.TournamentService
import service.FightService

import utils.readNextInt
import utils.readNextLine
import utils.readNextRequiredLine
import utils.readNextPositiveInt
import utils.readNextNonNegativeInt

private val fighterService = FighterService()
private val tournamentService = TournamentService()
private val fightService = FightService(
    fighterService,
    tournamentService
)

fun main() {
    runMenu()
}

// Main application menu
fun mainMenu(): Int {
    print(
        """
        > MMA FIGHTER TRACKER
        >
        > FIGHTER MANAGEMENT
        > 1) Add a fighter
        > 2) List all fighters
        > 3) Update a fighter
        > 4) Delete a fighter
        >
        > TOURNAMENT MANAGEMENT
        > 5) Add a tournament
        > 6) List all tournaments
        > 7) Update a tournament
        > 8) Delete a tournament
        >
        > FIGHT MANAGEMENT
        > 9) Add a fight
        > 10) List all fights
        > 11) Update a fight
        > 12) Delete a fight
        > 13) View fights by fighter
        > 14) View fights by tournament
        >
        > 0) Exit application
        >
        """.trimMargin(">")
    )

    return readNextInt("Enter option: ")
}

// Controls the application menu
fun runMenu() {
    var input: Int

    do {
        input = mainMenu()

        when (input) {
            1 -> addFighter()
            2 -> listFighters()
            3 -> updateFighter()
            4 -> deleteFighter()
            5 -> addTournament()
            6 -> listTournaments()
            7 -> updateTournament()
            8 -> deleteTournament()
            9 -> addFight()
            10 -> listFights()
            11 -> updateFight()
            12 -> deleteFight()
            13 -> viewFightsByFighter()
            14 -> viewFightsByTournament()
            0 -> println("Exiting application.")
            else -> println("Invalid option.")
        }

        println()

    } while (input != 0)
}

// Fighter Management

// Reads fighter information
fun readFighter(
    id: Int = 0,
    existingRecord: Fighter? = null
): Fighter {
    val name = readNextRequiredLine("Fighter name: ")
    val nickname = readNextLine("Nickname: ")
    val age = readNextPositiveInt("Age: ")
    val nationality = readNextRequiredLine("Nationality: ")
    val weightClass = readNextRequiredLine("Weight class: ")

    val specialisms = readNextLine(
        "Specialisms (separate with commas): "
    ).split(",")
        .map { it.trim() }
        .filter { it.isNotBlank() }

    val wins = existingRecord?.wins
        ?: readNextNonNegativeInt("Wins: ")

    val losses = existingRecord?.losses
        ?: readNextNonNegativeInt("Losses: ")

    val draws = existingRecord?.draws
        ?: readNextNonNegativeInt("Draws: ")

    return Fighter(
        id,
        name,
        nickname,
        age,
        nationality,
        weightClass,
        specialisms,
        wins,
        losses,
        draws
    )
}

// Adds a fighter
fun addFighter() {
    println("\nADD FIGHTER")

    val fighter = readFighter()

    if (fighterService.addFighter(fighter)) {
        println("Fighter successfully added.")
    } else {
        println("Unable to add fighter.")
    }
}

// Lists all fighters
fun listFighters() {
    if (fighterService.numberOfFighters() == 0) {
        println("No fighters available.")
    } else {
        println("\nREGISTERED FIGHTERS")

        fighterService.getFighters().forEach {
            println(it)
            println()
        }

        println(
            "Total fighters: ${fighterService.numberOfFighters()}"
        )
    }
}

// Updates an existing fighter
fun updateFighter() {
    println("\nUPDATE FIGHTER")

    listFighters()

    if (fighterService.numberOfFighters() == 0) {
        return
    }

    val id = readNextInt("Enter fighter ID: ")
    val existing = fighterService.findFighter(id)

    if (existing == null) {
        println("Fighter not found.")
        return
    }

    val hasFights = fightService
        .getFightsByFighter(id).isNotEmpty()

    if (hasFights) {
        println("Fight records are managed through fight management.")
    }

    val updated = readFighter(
        id,
        if (hasFights) existing else null
    )

    if (fighterService.updateFighter(id, updated)) {
        println("Fighter successfully updated.")
    } else {
        println("Unable to update fighter.")
    }
}

// Deletes a fighter
fun deleteFighter() {
    println("\nDELETE FIGHTER")

    listFighters()

    if (fighterService.numberOfFighters() == 0) {
        return
    }

    val id = readNextInt("Enter fighter ID: ")

    // Prevents deletion of fighters with associated fights
    if (fightService.getFightsByFighter(id).isNotEmpty()) {
        println("Delete the associated fights first.")
        return
    }

    if (fighterService.deleteFighter(id)) {
        println("Fighter successfully deleted.")
    } else {
        println("Fighter not found.")
    }
}

// Tournament Management

// Reads tournament information
fun readTournament(id: Int = 0): Tournament {
    val name = readNextRequiredLine("Tournament name: ")
    val promotion = readNextRequiredLine("Promotion: ")
    val location = readNextRequiredLine("Location: ")
    val date = readNextRequiredLine("Date (YYYY-MM-DD): ")

    return Tournament(
        id,
        name,
        promotion,
        location,
        date
    )
}

// Adds a tournament
fun addTournament() {
    println("\nADD TOURNAMENT")

    val tournament = readTournament()

    if (tournamentService.addTournament(tournament)) {
        println("Tournament successfully added.")
    } else {
        println("Unable to add tournament.")
    }
}

// Lists all tournaments
fun listTournaments() {
    if (tournamentService.numberOfTournaments() == 0) {
        println("No tournaments available.")
    } else {
        println("\nREGISTERED TOURNAMENTS")

        tournamentService.getTournaments().forEach {
            println(it)
            println()
        }

        println(
            "Total tournaments: ${tournamentService.numberOfTournaments()}"
        )
    }
}

// Updates a tournament
fun updateTournament() {
    println("\nUPDATE TOURNAMENT")

    listTournaments()

    if (tournamentService.numberOfTournaments() == 0) {
        return
    }

    val id = readNextInt("Enter tournament ID: ")

    if (tournamentService.findTournament(id) == null) {
        println("Tournament not found.")
        return
    }

    val updated = readTournament(id)

    if (tournamentService.updateTournament(id, updated)) {
        println("Tournament successfully updated.")
    } else {
        println("Unable to update tournament.")
    }
}

// Deletes a tournament
fun deleteTournament() {
    println("\nDELETE TOURNAMENT")

    listTournaments()

    if (tournamentService.numberOfTournaments() == 0) {
        return
    }

    val id = readNextInt("Enter tournament ID: ")

    // Prevents deletion of tournaments with associated fights
    if (fightService.getFightsByTournament(id).isNotEmpty()) {
        println("Delete the associated fights first.")
        return
    }

    if (tournamentService.deleteTournament(id)) {
        println("Tournament successfully deleted.")
    } else {
        println("Tournament not found.")
    }
}

// Fight Management

// Reads fight information
fun readFight(id: Int = 0): Fight? {

    if (fighterService.numberOfFighters() == 0 ||
        tournamentService.numberOfTournaments() == 0
    ) {
        println("You must register a fighter and tournament first.")
        return null
    }

    listFighters()

    val fighterId = readNextInt("Enter fighter ID: ")

    if (fighterService.findFighter(fighterId) == null) {
        println("Fighter not found.")
        return null
    }

    listTournaments()

    val tournamentId = readNextInt("Enter tournament ID: ")

    if (tournamentService.findTournament(tournamentId) == null) {
        println("Tournament not found.")
        return null
    }

    val opponent = readNextRequiredLine("Opponent name: ")

    println("\nFIGHT RESULT")
    println("1) Win")
    println("2) Loss")
    println("3) Draw")
    println("4) Pending")

    val result = when (readNextInt("Select result: ")) {
        1 -> "Win"
        2 -> "Loss"
        3 -> "Draw"
        4 -> "Pending"
        else -> {
            println("Invalid result.")
            return null
        }
    }

    val method = if (result == "Pending") {
        ""
    } else {
        readNextRequiredLine(
            "Method (KO, Submission, Decision): "
        )
    }

    return Fight(
        id,
        fighterId,
        tournamentId,
        opponent,
        result,
        method
    )
}

// Adds a fight
fun addFight() {
    println("\nADD FIGHT")

    val fight = readFight() ?: return

    if (fightService.addFight(fight)) {
        println("Fight successfully added.")
    } else {
        println("Unable to add fight.")
    }
}

// Displays fight information
fun displayFights(fights: List<Fight>) {

    if (fights.isEmpty()) {
        println("No fights available.")
        return
    }

    fights.forEach { fight ->

        val fighter = fighterService.findFighter(
            fight.fighterId
        )

        val tournament = tournamentService.findTournament(
            fight.tournamentId
        )

        println("Fight ID: ${fight.id}")
        println("Fighter: ${fighter?.name}")
        println("Tournament: ${tournament?.name}")
        println("Opponent: ${fight.opponent}")
        println("Result: ${fight.result}")
        println("Method: ${fight.method.ifBlank { "N/A" }}")
        println()
    }

    println("Total fights: ${fights.size}")
}

// Lists all fights
fun listFights() {
    println("\nREGISTERED FIGHTS")

    displayFights(fightService.getFights())
}

// Updates an existing fight
fun updateFight() {
    println("\nUPDATE FIGHT")

    listFights()

    if (fightService.numberOfFights() == 0) {
        return
    }

    val id = readNextInt("Enter fight ID: ")

    if (fightService.findFight(id) == null) {
        println("Fight not found.")
        return
    }

    val updated = readFight(id) ?: return

    if (fightService.updateFight(id, updated)) {
        println("Fight successfully updated.")
    } else {
        println("Unable to update fight.")
    }
}

// Deletes a fight
fun deleteFight() {
    println("\nDELETE FIGHT")

    listFights()

    if (fightService.numberOfFights() == 0) {
        return
    }

    val id = readNextInt("Enter fight ID: ")

    if (fightService.deleteFight(id)) {
        println("Fight successfully deleted.")
    } else {
        println("Unable to delete fight.")
    }
}

// Displays fights associated with a fighter
fun viewFightsByFighter() {
    println("\nFIGHTS BY FIGHTER")

    if (fighterService.numberOfFighters() == 0) {
        println("No fighters available.")
        return
    }

    listFighters()

    val id = readNextInt("Enter fighter ID: ")

    if (fighterService.findFighter(id) == null) {
        println("Fighter not found.")
        return
    }

    displayFights(
        fightService.getFightsByFighter(id)
    )
}

// Displays fights associated with a tournament
fun viewFightsByTournament() {
    println("\nFIGHTS BY TOURNAMENT")

    if (tournamentService.numberOfTournaments() == 0) {
        println("No tournaments available.")
        return
    }

    listTournaments()

    val id = readNextInt("Enter tournament ID: ")

    if (tournamentService.findTournament(id) == null) {
        println("Tournament not found.")
        return
    }

    displayFights(
        fightService.getFightsByTournament(id)
    )
}