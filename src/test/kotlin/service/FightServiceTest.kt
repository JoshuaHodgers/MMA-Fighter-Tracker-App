package service

import model.Fight
import model.Fighter
import model.Tournament
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class FightServiceTest {

    private lateinit var fighterService: FighterService
    private lateinit var tournamentService: TournamentService
    private lateinit var fightService: FightService
    private lateinit var fight: Fight

    // Creates test data before each test
    @BeforeEach
    fun setup() {
        fighterService = FighterService()
        tournamentService = TournamentService()

        fightService = FightService(
            fighterService,
            tournamentService
        )

        fighterService.addFighter(
            Fighter(
                0,
                "Jack Murphy",
                "The Wolf",
                26,
                "Irish",
                "Welterweight",
                listOf("Boxing", "Wrestling"),
                4,
                0,
                0
            )
        )

        tournamentService.addTournament(
            Tournament(
                0,
                "Cage Warriors 218",
                "Cage Warriors",
                "Dublin",
                "2027-03-06"
            )
        )

        fight = Fight(
            0,
            0,
            0,
            "John Kelly",
            "Win",
            "KO"
        )
    }

    // Tests by adding a fight
    @Test
    fun addFightIncreasesCount() {
        assertTrue(fightService.addFight(fight))
        assertEquals(1, fightService.numberOfFights())
    }

    // Tests for finding a fight
    @Test
    fun findFightById() {
        fightService.addFight(fight)

        assertEquals(fight, fightService.findFight(0))
    }

    // Tests for invalid fighter IDs
    @Test
    fun invalidFighterIsRejected() {
        val invalid = fight.copy(fighterId = 99)

        assertFalse(fightService.addFight(invalid))
    }

    // This will test any invalid tournament IDs
    @Test
    fun invalidTournamentIsRejected() {
        val invalid = fight.copy(tournamentId = 99)

        assertFalse(fightService.addFight(invalid))
    }

    // This will test any automatic win updates
    @Test
    fun winAutomaticallyUpdatesRecord() {
        fightService.addFight(fight)

        assertEquals(5, fighterService.findFighter(0)?.wins)
    }

    // Tests automatic loss updates
    @Test
    fun lossAutomaticallyUpdatesRecord() {
        fightService.addFight(
            fight.copy(result = "Loss")
        )

        assertEquals(1, fighterService.findFighter(0)?.losses)
    }

    // Tests any automatic draw updates
    @Test
    fun drawAutomaticallyUpdatesRecord() {
        fightService.addFight(
            fight.copy(result = "Draw", method = "Decision")
        )

        assertEquals(1, fighterService.findFighter(0)?.draws)
    }

    // Tests the upcoming fights
    @Test
    fun pendingFightDoesNotChangeRecord() {
        fightService.addFight(
            fight.copy(result = "Pending", method = "")
        )

        assertEquals(4, fighterService.findFighter(0)?.wins)
        assertEquals(0, fighterService.findFighter(0)?.losses)
        assertEquals(0, fighterService.findFighter(0)?.draws)
    }

    // Tests by updating a fight result
    @Test
    fun updatingFightReversesPreviousResult() {
        fightService.addFight(fight)

        assertTrue(
            fightService.updateFight(
                0,
                fight.copy(result = "Loss")
            )
        )

        assertEquals(4, fighterService.findFighter(0)?.wins)
        assertEquals(1, fighterService.findFighter(0)?.losses)
    }

    // Tests it by deleting a fight
    @Test
    fun deletingFightReversesRecord() {
        fightService.addFight(fight)

        assertTrue(fightService.deleteFight(0))
        assertEquals(0, fightService.numberOfFights())
        assertEquals(4, fighterService.findFighter(0)?.wins)
    }

    // Tests a fighter entering multiple tournaments
    @Test
    fun fighterCanEnterMultipleTournaments() {
        tournamentService.addTournament(
            Tournament(
                0,
                "Cage Warriors 219",
                "Cage Warriors",
                "Cork",
                "2027-04-10"
            )
        )

        assertTrue(fightService.addFight(fight))

        assertTrue(
            fightService.addFight(
                fight.copy(tournamentId = 1)
            )
        )

        assertEquals(
            2,
            fightService.getFightsByFighter(0).size
        )
    }

    // Tests multiple fighters by entering one tournament
    @Test
    fun tournamentCanContainMultipleFighters() {
        fighterService.addFighter(
            Fighter(
                0,
                "James Kelly",
                "The Hammer",
                25,
                "Irish",
                "Lightweight",
                listOf("Kickboxing"),
                3,
                1,
                0
            )
        )

        assertTrue(fightService.addFight(fight))

        assertTrue(
            fightService.addFight(
                fight.copy(fighterId = 1)
            )
        )

        assertEquals(
            2,
            fightService.getFightsByTournament(0).size
        )
    }

    // Tests for invalid fight results
    @Test
    fun invalidResultIsRejected() {
        assertFalse(
            fightService.addFight(
                fight.copy(result = "Invalid")
            )
        )
    }

    // This test can test empty opponent names
    @Test
    fun emptyOpponentIsRejected() {
        assertFalse(
            fightService.addFight(
                fight.copy(opponent = "")
            )
        )
    }

    // This test deletes any nonexistent fight
    @Test
    fun deleteInvalidFightReturnsFalse() {
        assertFalse(fightService.deleteFight(99))
    }
}