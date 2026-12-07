package service

import model.Tournament
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class TournamentServiceTest {

    private lateinit var tournamentService: TournamentService
    private lateinit var tournament: Tournament

    @BeforeEach
    fun setup() {
        tournamentService = TournamentService()

        tournament = Tournament(
            0,
            "Cage Warriors 218",
            "Cage Warriors",
            "Dublin",
            "2027-03-06"
        )
    }

    // Tests adding a tournament
    @Test
    fun addTournamentIncreasesCount() {
        assertTrue(tournamentService.addTournament(tournament))
        assertEquals(1, tournamentService.numberOfTournaments())
    }

    // Tests unique tournament IDs
    @Test
    fun tournamentsReceiveUniqueIds() {
        tournamentService.addTournament(tournament)
        tournamentService.addTournament(
            tournament.copy(name = "Cage Warriors 219")
        )

        val tournaments = tournamentService.getTournaments()

        assertNotEquals(tournaments[0].id, tournaments[1].id)
    }

    // Tests listing tournaments
    @Test
    fun listTournamentsReturnsAllTournaments() {
        tournamentService.addTournament(tournament)
        tournamentService.addTournament(
            tournament.copy(name = "Cage Warriors 219")
        )

        assertEquals(2, tournamentService.getTournaments().size)
    }

    // Tests finding an existing tournament
    @Test
    fun findTournamentWithValidId() {
        tournamentService.addTournament(tournament)

        assertEquals(tournament, tournamentService.findTournament(0))
    }

    // Tests finding an invalid tournament
    @Test
    fun findTournamentWithInvalidId() {
        assertNull(tournamentService.findTournament(99))
    }

    // Tests updating a tournament
    @Test
    fun updateTournamentChangesLocation() {
        tournamentService.addTournament(tournament)

        val updated = tournament.copy(location = "Cork")

        assertTrue(tournamentService.updateTournament(0, updated))
        assertEquals("Cork", tournamentService.findTournament(0)?.location)
    }

    // Tests updating a nonexistent tournament
    @Test
    fun updateInvalidTournamentReturnsFalse() {
        assertFalse(
            tournamentService.updateTournament(99, tournament)
        )
    }

    // Tests deleting a tournament
    @Test
    fun deleteTournamentReducesCount() {
        tournamentService.addTournament(tournament)

        assertTrue(tournamentService.deleteTournament(0))
        assertEquals(0, tournamentService.numberOfTournaments())
    }

    // Tests deleting a nonexistent tournament
    @Test
    fun deleteInvalidTournamentReturnsFalse() {
        assertFalse(tournamentService.deleteTournament(99))
    }

    // Tests an empty tournament name
    @Test
    fun emptyTournamentNameIsRejected() {
        val invalid = tournament.copy(name = "")

        assertFalse(tournamentService.addTournament(invalid))
    }

    // Tests an empty location
    @Test
    fun emptyLocationIsRejected() {
        val invalid = tournament.copy(location = "")

        assertFalse(tournamentService.addTournament(invalid))
    }

    // Tests an empty date
    @Test
    fun emptyDateIsRejected() {
        val invalid = tournament.copy(date = "")

        assertFalse(tournamentService.addTournament(invalid))
    }
}