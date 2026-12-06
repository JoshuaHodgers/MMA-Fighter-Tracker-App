import model.Fighter
import service.FighterService
import utils.readNextInt
import utils.readNextLine
import utils.readNextRequiredLine
import utils.readNextPositiveInt
import utils.readNextNonNegativeInt

private val fighterService = FighterService()

fun main() {
    runMenu()
}

// Main application menu
fun mainMenu(): Int {
    print(
        """
        > MMA FIGHTER TRACKER
        >
        > 1) Add a fighter
        > 2) List all fighters
        > 3) Update a fighter
        > 4) Delete a fighter
        >
        > 0) Exit application
        >
        """.trimMargin(">")
    )

    return readNextInt("Enter option: ")
}

// Run the application menu
fun runMenu() {
    var input: Int

    do {
        input = mainMenu()

        when (input) {
            1 -> addFighter()
            2 -> listFighters()
            3 -> updateFighter()
            4 -> deleteFighter()
            0 -> println("Exiting application.")
            else -> println("Invalid option.")
        }

        println()

    } while (input != 0)
}

// Enter fighter information
fun readFighter(id: Int = 0): Fighter {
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

    val wins = readNextNonNegativeInt("Wins: ")
    val losses = readNextNonNegativeInt("Losses: ")
    val draws = readNextNonNegativeInt("Draws: ")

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

// Add a new fighter
fun addFighter() {
    println("\nADD FIGHTER")

    val fighter = readFighter()

    if (fighterService.addFighter(fighter)) {
        println("Fighter successfully added.")
    } else {
        println("Unable to add fighter.")
    }
}

// Display all fighters
fun listFighters() {
    if (fighterService.numberOfFighters() == 0) {
        println("No fighters available.")
    } else {
        println("\nREGISTERED FIGHTERS")

        fighterService.getFighters().forEach {
            println(it)
            println()
        }

        println("Total fighters: ${fighterService.numberOfFighters()}")
    }
}

// Update an existing fighter
fun updateFighter() {
    println("\nUPDATE FIGHTER")

    listFighters()

    if (fighterService.numberOfFighters() == 0) {
        return
    }

    val id = readNextInt("Enter fighter ID: ")

    if (fighterService.findFighter(id) == null) {
        println("Fighter not found.")
        return
    }

    val updated = readFighter(id)

    if (fighterService.updateFighter(id, updated)) {
        println("Fighter successfully updated.")
    } else {
        println("Unable to update fighter.")
    }
}

// Delete an existing fighter
fun deleteFighter() {
    println("\nDELETE FIGHTER")

    listFighters()

    if (fighterService.numberOfFighters() == 0) {
        return
    }

    val id = readNextInt("Enter fighter ID: ")

    if (fighterService.deleteFighter(id)) {
        println("Fighter successfully deleted.")
    } else {
        println("Fighter not found.")
    }
}