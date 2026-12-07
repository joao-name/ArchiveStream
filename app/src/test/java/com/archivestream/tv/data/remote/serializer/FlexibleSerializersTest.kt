package com.archivestream.tv.data.remote.serializer

import com.archivestream.tv.data.remote.dto.AdvancedSearchResponseDto
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class FlexibleSerializersTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Test
    fun `parses polymorphic string number and array fields from archive org search json`() {
        val rawJson = """
            {
              "response": {
                "numFound": 2,
                "start": 0,
                "docs": [
                  {
                    "identifier": "film_one",
                    "title": "Night of the Living Dead",
                    "year": 1968,
                    "description": ["First paragraph.", "Second paragraph."],
                    "collection": "feature_films"
                  },
                  {
                    "identifier": "film_two",
                    "title": ["His Girl Friday"],
                    "year": "1940",
                    "description": "Fast-talking screwball comedy.",
                    "collection": ["feature_films", "comedy_films"]
                  }
                ]
              }
            }
        """.trimIndent()

        val parsed = json.decodeFromString<AdvancedSearchResponseDto>(rawJson)
        assertEquals(2, parsed.response.docs.size)

        val first = parsed.response.docs[0]
        assertEquals("1968", first.year)
        assertEquals("First paragraph. Second paragraph.", first.description)
        assertEquals(listOf("feature_films"), first.collection)

        val second = parsed.response.docs[1]
        assertEquals("His Girl Friday", second.title)
        assertEquals(listOf("feature_films", "comedy_films"), second.collection)
    }
}
