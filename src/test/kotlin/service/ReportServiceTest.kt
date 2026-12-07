package service

import model.Fighter
import model.Tournament
import model.Fight
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class ReportServiceTest {

    private lateinit var fighterService: FighterService
    private lateinit var tournamentService: TournamentService
    private lateinit var fightService: FightService
    private lateinit var reportService: ReportService

    // Creates test data before each test
    @BeforeEach
    fun setup() {
        fighterService = FighterService()
        tournamentService = TournamentService()

        fightService = FightService(
            fighterService,
            tournamentService
        )

        reportService = ReportService(
            fighterService,
            tournamentService,
            fightService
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
                8,
                2,
                0
            )
        )

        fighterService.addFighter(
            Fighter(
                0,
                "John Kelly",
                "The Hammer",
                25,
                "Irish",
                "Lightweight",
                listOf("Kickboxing"),
                5,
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
    }

    // Tests searching by fighter name
    @Test
    fun searchFighterByName() {
        val results = reportService.searchFighters("Murphy")

        assertEquals(1, results.size)
        assertEquals("Jack Murphy", results[0].name)
    }

    // Tests searching by nickname
    @Test
    fun searchFighterByNickname() {
        val results = reportService.searchFighters("Wolf")

        assertEquals(1, results.size)
    }

    // Tests case-insensitive searching
    @Test
    fun searchIgnoresCapitalisation() {
        assertEquals(
            1,
            reportService.searchFighters("murphy").size
        )
    }

    // Tests searches without matching results
    @Test
    fun unknownFighterReturnsEmptyList() {
        assertTrue(
            reportService.searchFighters("Unknown").isEmpty()
        )
    }

    // Tests searching tournaments
    @Test
    fun searchTournamentByPromotion() {
        assertEquals(
            1,
            reportService.searchTournaments("Cage Warriors").size
        )
    }

    // Tests searching tournaments by location
    @Test
    fun searchTournamentByLocation() {
        assertEquals(
            1,
            reportService.searchTournaments("Dublin").size
        )
    }

    // Tests filtering by weight class
    @Test
    fun filterFightersByWeightClass() {
        val results = reportService.filterByWeightClass(
            "Welterweight"
        )

        assertEquals(1, results.size)
        assertEquals("Jack Murphy", results[0].name)
    }

    // Tests career fight totals
    @Test
    fun totalFightsAreCalculatedCorrectly() {
        val fighter = fighterService.findFighter(0)!!

        assertEquals(10L, reportService.totalFights(fighter))
    }

    // Tests win percentages
    @Test
    fun winPercentageIsCalculatedCorrectly() {
        val fighter = fighterService.findFighter(0)!!

        assertEquals(
            80.0,
            reportService.winPercentage(fighter),
            0.01
        )
    }

    // Tests fighters without previous fights
    @Test
    fun zeroFightsReturnsZeroPercentage() {
        val fighter = fighterService.findFighter(0)!!.copy(
            wins = 0,
            losses = 0,
            draws = 0
        )

        assertEquals(
            0.0,
            reportService.winPercentage(fighter),
            0.01
        )
    }

    // Tests fighter rankings
    @Test
    fun fightersAreRankedByWins() {
        val rankings = reportService.rankFightersByWins()

        assertEquals("Jack Murphy", rankings[0].name)
        assertEquals("John Kelly", rankings[1].name)
    }

    // Tests undefeated fighters
    @Test
    fun undefeatedFightersAreReturned() {
        val results = reportService.undefeatedFighters()

        assertEquals(1, results.size)
        assertEquals("John Kelly", results[0].name)
    }

    // Tests upcoming fights
    @Test
    fun upcomingFightsAreReturned() {
        assertTrue(
            fightService.addFight(
                Fight(
                    0, 0, 0,
                    "James Smith",
                    "Pending",
                    ""
                )
            )
        )

        assertEquals(1, reportService.upcomingFights().size)
        assertEquals(1, reportService.numberOfUpcomingFights())
    }

    // Tests completed fights
    // @Test
    fun completedFightsAreReturned() {
        assertTrue(
            fightService.addFight(
                Fight(
                    0, 0, 0,
                    "James Smith",
                    "Win",
                    "KO"
                )
            )
        )

        assertEquals(1, reportService.completedFights().size)
        assertEquals(1, reportService.numberOfCompletedFights())
    }
}