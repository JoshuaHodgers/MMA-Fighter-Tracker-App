package persistence

import model.Fight
import model.Fighter
import model.Tournament
import model.TrackerData

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

import service.FightService
import service.FighterService
import service.TournamentService

import java.io.File

class PersistenceServiceTest {

    @TempDir
    lateinit var folder: File

    private val persistence = PersistenceService()

    private val data = TrackerData(

        fighters = listOf(
            Fighter(
                3,
                "Jack Murphy",
                "The Wolf",
                26,
                "Irish",
                "Welterweight",
                listOf("Boxing", "Wrestling"),
                5,
                0,
                0
            )
        ),

        tournaments = listOf(
            Tournament(
                4,
                "Test Event",
                "Test Promotion",
                "Dublin",
                "2027-03-06"
            )
        ),

        fights = listOf(
            Fight(
                8, 3, 4,
                "John Kelly",
                "Win",
                "KO"
            ),
            Fight(
                9, 3, 4,
                "James Smith",
                "Pending",
                ""
            )
        )
    )

    // Tests saving and loading JSON data
    @Test
    fun jsonRoundTripPreservesData() {

        val file = File(folder, "tracker.json")

        persistence.save(file, data)

        assertEquals(
            data,
            persistence.load(file)
        )
    }

    // Tests saving and loading XML data
    @Test
    fun xmlRoundTripPreservesData() {

        val file = File(folder, "tracker.xml")

        persistence.save(file, data)

        assertEquals(
            data,
            persistence.load(file)
        )
    }

    // Tests restoring IDs and fighter records
    @Test
    fun restorePreservesIdsAndDoesNotDoubleCountWins() {

        val fighters = FighterService()
        val tournaments = TournamentService()

        fighters.restoreFighters(data.fighters)
        tournaments.restoreTournaments(data.tournaments)

        val fights = FightService(
            fighters,
            tournaments
        )

        fights.restoreFights(data.fights)

        assertEquals(
            5,
            fighters.findFighter(3)?.wins
        )

        assertEquals(
            2,
            fights.getFightsByTournament(4).size
        )

        assertTrue(fights.deleteFight(8))

        assertEquals(
            4,
            fighters.findFighter(3)?.wins
        )

        assertTrue(
            fighters.addFighter(
                data.fighters.first().copy(
                    name = "New Fighter"
                )
            )
        )

        assertNotNull(fighters.findFighter(4))
    }

    // Tests saving and loading empty collections
    @Test
    fun emptyDataCanBeSavedAndLoaded() {

        for (format in listOf("json", "xml")) {

            val file = File(folder, "empty.$format")
            val empty = TrackerData()

            persistence.save(file, empty)

            assertEquals(
                empty,
                persistence.load(file)
            )
        }
    }
}