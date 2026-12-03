package za.org.aurorah.hub

import org.junit.Assert.*
import org.junit.Test
import za.org.aurorah.hub.data.*

/** Verifies the brief's "at least ten records per table" requirement for the demo data. */
class SeedDataTest {
    @Test fun tenOrMoreRecordsPerCollection() {
        assertTrue(SeedData.users().size >= 10)
        assertTrue(SeedData.volunteers().size >= 10)
        assertTrue(SeedData.needs().size >= 10)
        assertTrue(SeedData.donations().size >= 10)
        assertTrue(SeedData.news().size >= 10)
    }
    @Test fun seededPhonesAreValid() {
        SeedData.volunteers().forEach { assertTrue(it.phone, Validation.isValidPhone(it.phone)) }
        SeedData.needs().forEach { assertTrue(it.phone, Validation.isValidPhone(it.phone)) }
    }
    @Test fun seededNeedsHaveAllowedUrgency() {
        SeedData.needs().forEach { assertTrue(it.urgency in listOf("Low", "Medium", "High")) }
    }
    @Test fun seededDataProducesAtLeastOneMatch() {
        val vols = SeedData.volunteers()
        val anyMatch = SeedData.needs().any { Matching.suggest(it, vols).isNotEmpty() }
        assertTrue(anyMatch)
    }
}
