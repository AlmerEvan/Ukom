package com.example.filmversefe

import com.example.filmversefe.data.api.DateSalesItem
import com.example.filmversefe.data.api.FilmSalesItem
import com.example.filmversefe.data.api.SalesReportResponse
import com.example.filmversefe.data.api.SalesSummary
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class SalesReportTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun parseSalesReportResponse_success() {
        val jsonString = """
            {
                "period": {
                    "from": "2026-11-01",
                    "to": "2026-11-30"
                },
                "summary": {
                    "total_bookings": 5,
                    "total_revenue": 500000,
                    "total_tickets": 10
                },
                "by_film": [
                    {
                        "film_id": "film_avatar3",
                        "film_title": "Avatar 3",
                        "film_poster": "https://image.tmdb.org/t/p/w500/poster.jpg",
                        "bookings": 3,
                        "tickets": 6,
                        "revenue": 300000
                    }
                ],
                "by_date": [
                    {
                        "date": "2026-11-15",
                        "bookings": 2,
                        "revenue": 200000
                    }
                ]
            }
        """.trimIndent()

        val response = json.decodeFromString<SalesReportResponse>(jsonString)

        assertNotNull(response.period)
        assertEquals("2026-11-01", response.period?.from)
        assertEquals("2026-11-30", response.period?.to)
        assertEquals(5, response.summary.totalBookings)
        assertEquals(500000L, response.summary.totalRevenue)
        assertEquals(10, response.summary.totalTickets)

        assertEquals(1, response.byFilm.size)
        assertEquals("Avatar 3", response.byFilm.first().filmTitle)
        assertEquals(300000L, response.byFilm.first().revenue)

        assertEquals(1, response.byDate.size)
        assertEquals("2026-11-15", response.byDate.first().date)
    }

    @Test
    fun dateFormatting_isoToShortLabel() {
        val dateString = "2026-11-15"
        val parsed = LocalDate.parse(dateString)
        val formatted = parsed.format(DateTimeFormatter.ofPattern("dd/MM"))
        assertEquals("15/11", formatted)
    }

    @Test
    fun emptyReportDetection() {
        val emptyReport = SalesReportResponse(
            summary = SalesSummary(totalBookings = 0, totalRevenue = 0, totalTickets = 0),
            byFilm = emptyList(),
            byDate = emptyList()
        )
        val isEmpty = emptyReport.summary.totalBookings == 0 &&
                emptyReport.byFilm.isEmpty() &&
                emptyReport.byDate.isEmpty()

        assertTrue(isEmpty)
    }
}
