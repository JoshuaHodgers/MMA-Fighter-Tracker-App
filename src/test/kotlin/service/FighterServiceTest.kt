package service

import model.Fighter
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class FighterServiceTest {

    private lateinit var fighterService: FighterService
    private lateinit var fighter: Fighter

    // Creates a fresh test data before testing each one
    @BeforeEach
    fun setup() {
        fighterService = FighterService()

        fighter = Fighter(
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
    }

    // Tests adding a fighter
    @Test
    fun addFighterIncreasesNumberOfFighters() {
        assertTrue(fighterService.addFighter(fighter))
        assertEquals(1, fighterService.numberOfFighters())
    }

    // Tests unique fighter IDs
    @Test
    fun addedFightersReceiveUniqueIds() {
        fighterService.addFighter(fighter)
        fighterService.addFighter(
            fighter.copy(name = "John Kelly")
        )

        val fighters = fighterService.getFighters()

        assertNotEquals(fighters[0].id, fighters[1].id)
    }

    // Tests listing all the fighters
    @Test
    fun listFightersReturnsAllFighters() {
        fighterService.addFighter(fighter)
        fighterService.addFighter(
            fighter.copy(name = "John Kelly")
        )

        assertEquals(2, fighterService.getFighters().size)
    }

    // Tests by finding an existing fighter
    @Test
    fun findFighterWithValidIdReturnsFighter() {
        fighterService.addFighter(fighter)

        assertEquals(fighter, fighterService.findFighter(0))
    }

    // Tests by finding a nonexistent fighter
    @Test
    fun findFighterWithInvalidIdReturnsNull() {
        assertNull(fighterService.findFighter(99))
    }

    // Tests by updating a fighter's record
    @Test
    fun updateFighterChangesFightRecord() {
        fighterService.addFighter(fighter)

        val updated = fighter.copy(wins = 5)

        assertTrue(fighterService.updateFighter(0, updated))
        assertEquals(5, fighterService.findFighter(0)?.wins)
    }

    // Tests and updates an invalid fighter
    @Test
    fun updateInvalidFighterReturnsFalse() {
        assertFalse(fighterService.updateFighter(99, fighter))
    }

    // Tests and delets a fighter
    @Test
    fun deleteFighterReducesNumberOfFighters() {
        fighterService.addFighter(fighter)

        assertTrue(fighterService.deleteFighter(0))
        assertEquals(0, fighterService.numberOfFighters())
    }

    // Tests deleting a nonexistent fighters
    @Test
    fun deleteInvalidFighterReturnsFalse() {
        assertFalse(fighterService.deleteFighter(99))
    }

    // Tests the ivalid fight records
    @Test
    fun negativeWinsAreRejected() {
        val invalid = fighter.copy(wins = -1)

        assertFalse(fighterService.addFighter(invalid))
    }

    // Tests any sort of empty fighter name
    @Test
    fun emptyFighterNameIsRejected() {
        val invalid = fighter.copy(name = "")

        assertFalse(fighterService.addFighter(invalid))
    }

    // Tests a invalid fighter ages
    @Test
    fun invalidFighterAgeIsRejected() {
        val invalid = fighter.copy(age = 0)

        assertFalse(fighterService.addFighter(invalid))
    }
}