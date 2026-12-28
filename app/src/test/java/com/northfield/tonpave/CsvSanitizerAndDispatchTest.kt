package com.northfield.tonpave

import com.northfield.tonpave.domain.CsvSanitizer
import com.northfield.tonpave.domain.DispatchFormatter
import com.northfield.tonpave.domain.DrivewaySegment
import com.northfield.tonpave.domain.PavingCalculator
import com.northfield.tonpave.domain.PavingQuote
import com.northfield.tonpave.domain.SegmentShape
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CsvSanitizerAndDispatchTest {

    @Test
    fun `csv sanitizer neutralizes formula injection prefixes`() {
        assertEquals("'=CMD()", CsvSanitizer.escapeCell("=CMD()"))
        assertEquals("'+SUM(A1)", CsvSanitizer.escapeCell("+SUM(A1)"))
        assertEquals("'-1+1", CsvSanitizer.escapeCell("-1+1"))
        assertEquals("'@evil", CsvSanitizer.escapeCell("@evil"))
        assertEquals("'\tcell", CsvSanitizer.escapeCell("\tcell"))
        assertEquals("\"'=1,2\"", CsvSanitizer.escapeCell("=1,2"))
    }

    @Test
    fun `csv import payload enforces size limit`() {
        assertTrue(CsvSanitizer.validateImportPayload(ByteArray(1024)))
        assertFalse(CsvSanitizer.validateImportPayload(ByteArray(CsvSanitizer.MAX_IMPORT_BYTES + 1)))
    }

    @Test
    fun `dispatch formatter outputs readable quarry dispatch and safe csv`() {
        val quote = PavingQuote(
            id = "q_disp",
            title = "=MaliciousTitle",
            clientName = "Acme Corp",
            clientAddress = "42 Quarry Rd",
            updatedAtEpochMs = 1L,
            segments = listOf(
                DrivewaySegment("s1", "Main", SegmentShape.RECTANGLE, 40.0, 15.0),
            ),
            warrantyNotes = "12m",
            drainageDisclaimer = "2%",
        )
        val est = PavingCalculator.calculate(quote)
        val txt = DispatchFormatter.buildPlainTextDispatch(quote, est, "Northfield Paving")
        val csv = DispatchFormatter.buildCsvExport(quote, est)

        assertTrue(txt.contains("TONPAVE QUARRY & HAUL DISPATCH"))
        assertTrue(txt.contains("TRUCKING SCHEDULE:"))
        assertTrue(csv.contains("'=MaliciousTitle"))
    }
}
