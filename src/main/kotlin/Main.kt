import model.Fight
import model.Fighter
import model.Tournament
import model.TrackerData

import persistence.PersistenceService

import service.FightService
import service.FighterService
import service.ReportService
import service.TournamentService

import utils.readNextInt
import utils.readNextLine
import utils.readNextNonNegativeInt
import utils.readNextPositiveInt
import utils.readNextRequiredLine

import java.io.File

private var fighterService = FighterService()
private var tournamentService = TournamentService()

private var fightService = FightService(
    fighterService,
    tournamentService
)

private var reportService = ReportService(
    fighterService,
    tournamentService,
    fightService
)

private val persistenceService = PersistenceService()

fun main() {
    runMenu()
}

// Main application menu
fun mainMenu(): Int {
    println(
        """
        MMA FIGHTER TRACKER

        FIGHTER MANAGEMENT
        1) Add a fighter
        2) List all fighters
        3) Update a fighter
        4) Delete a fighter

        TOURNAMENT MANAGEMENT
        5) Add a tournament
        6) List all tournaments
        7) Update a tournament
        8) Delete a tournament

        FIGHT MANAGEMENT
        9) Add a fight
        10) List all fights
        11) Update a fight
        12) Delete a fight
        13) View fights by fighter
        14) View fights by tournament

        SEARCHING AND REPORTS
        15) Search fighters
        16) Search tournaments
        17) Filter fighters by weight class
        18) View upcoming fights
        19) View completed fights
        20) Fighter statistics
        21) Fighter rankings
        22) Undefeated fighters
        23) Application summary

        DATA STORAGE
        24) Save application data
        25) Load application data

        0) Exit application
        """.trimIndent()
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
            15 -> searchFighters()
            16 -> searchTournaments()
            17 -> filterFighters()
            18 -> viewUpcomingFights()
            19 -> viewCompletedFights()
            20 -> viewFighterStatistics()
            21 -> viewFighterRankings()
            22 -> viewUndefeatedFighters()
            23 -> viewApplicationSummary()
            24 -> saveData()
            25 -> loadData()
            0 -> println("Exiting application.")
            else -> println("Invalid option.")
        }

        println()

    } while (input != 0)
}

// Fighter Management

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

// Displays fighters
fun displayFighters(fighters: List<Fighter>) {

    if (fighters.isEmpty()) {
        println("No fighters available.")
        return
    }

    fighters.forEach {
        println(it)
        println()
    }

    println("Total fighters: ${fighters.size}")
}

// Lists registered fighters
fun listFighters() {
    println("\nREGISTERED FIGHTERS")
    displayFighters(fighterService.getFighters())
}

// Updates a fighter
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

// Displays tournaments
fun displayTournaments(tournaments: List<Tournament>) {

    if (tournaments.isEmpty()) {
        println("No tournaments available.")
        return
    }

    tournaments.forEach {
        println(it)
        println()
    }

    println("Total tournaments: ${tournaments.size}")
}

// Lists tournaments
fun listTournaments() {
    println("\nREGISTERED TOURNAMENTS")
    displayTournaments(tournamentService.getTournaments())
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

fun readFight(id: Int = 0): Fight? {

    if (fighterService.numberOfFighters() == 0 ||
        tournamentService.numberOfTournaments() == 0
    ) {
        println("Register a fighter and tournament first.")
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

// Displays fights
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

// Updates a fight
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

// Displays fights by fighter
fun viewFightsByFighter() {
    println("\nFIGHTS BY FIGHTER")

    listFighters()

    if (fighterService.numberOfFighters() == 0) {
        return
    }

    val id = readNextInt("Enter fighter ID: ")

    if (fighterService.findFighter(id) == null) {
        println("Fighter not found.")
        return
    }

    displayFights(
        fightService.getFightsByFighter(id)
    )
}

// Displays fights by tournament
fun viewFightsByTournament() {
    println("\nFIGHTS BY TOURNAMENT")

    listTournaments()

    if (tournamentService.numberOfTournaments() == 0) {
        return
    }

    val id = readNextInt("Enter tournament ID: ")

    if (tournamentService.findTournament(id) == null) {
        println("Tournament not found.")
        return
    }

    displayFights(
        fightService.getFightsByTournament(id)
    )
}

// Searching and Reports

fun searchFighters() {
    println("\nSEARCH FIGHTERS")

    val query = readNextRequiredLine(
        "Enter fighter name or nickname: "
    )

    displayFighters(
        reportService.searchFighters(query)
    )
}

fun searchTournaments() {
    println("\nSEARCH TOURNAMENTS")

    val query = readNextRequiredLine(
        "Enter tournament, promotion or location: "
    )

    displayTournaments(
        reportService.searchTournaments(query)
    )
}

fun filterFighters() {
    println("\nFILTER BY WEIGHT CLASS")

    val weightClass = readNextRequiredLine(
        "Enter weight class: "
    )

    displayFighters(
        reportService.filterByWeightClass(weightClass)
    )
}

fun viewUpcomingFights() {
    println("\nUPCOMING FIGHTS")

    displayFights(
        reportService.upcomingFights()
    )
}

fun viewCompletedFights() {
    println("\nCOMPLETED FIGHTS")

    displayFights(
        reportService.completedFights()
    )
}

fun viewFighterStatistics() {
    println("\nFIGHTER STATISTICS")

    listFighters()

    if (fighterService.numberOfFighters() == 0) {
        return
    }

    val id = readNextInt("Enter fighter ID: ")
    val fighter = fighterService.findFighter(id)

    if (fighter == null) {
        println("Fighter not found.")
        return
    }

    println("\nFighter: ${fighter.name}")
    println("Nickname: ${fighter.nickname}")
    println("Weight class: ${fighter.weightClass}")
    println("Total career fights: ${reportService.totalFights(fighter)}")
    println("Wins: ${fighter.wins}")
    println("Losses: ${fighter.losses}")
    println("Draws: ${fighter.draws}")

    println(
        "Win percentage: %.2f%%".format(
            reportService.winPercentage(fighter)
        )
    )
}

fun viewFighterRankings() {
    println("\nFIGHTER RANKINGS")

    val fighters = reportService.rankFightersByWins()

    if (fighters.isEmpty()) {
        println("No fighters available.")
        return
    }

    fighters.forEachIndexed { index, fighter ->
        println(
            "${index + 1}. ${fighter.name} | " +
                    "Record: ${fighter.wins}-${fighter.losses}-${fighter.draws}"
        )
    }
}

fun viewUndefeatedFighters() {
    println("\nUNDEFEATED FIGHTERS")

    displayFighters(
        reportService.undefeatedFighters()
    )
}

fun viewApplicationSummary() {
    println("\nAPPLICATION SUMMARY")

    println(
        "Registered fighters: ${fighterService.numberOfFighters()}"
    )

    println(
        "Registered tournaments: ${tournamentService.numberOfTournaments()}"
    )

    println(
        "Registered fights: ${fightService.numberOfFights()}"
    )

    println(
        "Completed fights: ${reportService.numberOfCompletedFights()}"
    )

    println(
        "Upcoming fights: ${reportService.numberOfUpcomingFights()}"
    )

    println(
        "Undefeated fighters: ${reportService.undefeatedFighters().size}"
    )
}

// Data Storage

// Selects the storage format
fun selectStorageFile(): File? {

    println("1) JSON")
    println("2) XML")

    return when (readNextInt("Select format: ")) {
        1 -> File("tracker.json")
        2 -> File("tracker.xml")
        else -> {
            println("Invalid format.")
            null
        }
    }
}

// Saves application data
fun saveData() {
    println("\nSAVE DATA")

    val file = selectStorageFile() ?: return

    val data = TrackerData(
        fighterService.getFighters(),
        tournamentService.getTournaments(),
        fightService.getFights()
    )

    try {
        persistenceService.save(file, data)

        println(
            "Data successfully saved to ${file.name}."
        )

    } catch (e: Exception) {
        println("Unable to save data: ${e.message}")
    }
}

// Loads application data
fun loadData() {
    println("\nLOAD DATA")

    val file = selectStorageFile() ?: return

    try {
        val data = persistenceService.load(file)

        val loadedFighters = FighterService()
        val loadedTournaments = TournamentService()

        loadedFighters.restoreFighters(data.fighters)
        loadedTournaments.restoreTournaments(data.tournaments)

        val loadedFights = FightService(
            loadedFighters,
            loadedTournaments
        )

        loadedFights.restoreFights(data.fights)

        fighterService = loadedFighters
        tournamentService = loadedTournaments
        fightService = loadedFights

        reportService = ReportService(
            fighterService,
            tournamentService,
            fightService
        )

        println(
            "Data successfully loaded from ${file.name}."
        )

    } catch (e: Exception) {
        println("Unable to load data: ${e.message}")
    }
}