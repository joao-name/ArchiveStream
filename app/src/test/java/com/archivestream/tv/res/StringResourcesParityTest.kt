package com.archivestream.tv.res

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

class StringResourcesParityTest {

    private fun resolveResDir(): File {
        val fromModule = File("src/main/res")
        if (fromModule.isDirectory) return fromModule
        val fromRoot = File("app/src/main/res")
        if (fromRoot.isDirectory) return fromRoot
        error("Could not locate app/src/main/res from working dir: ${File(".").absolutePath}")
    }

    private fun parseStrings(file: File): Map<String, String> {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val nodes = doc.getElementsByTagName("string")
        val result = linkedMapOf<String, String>()
        for (i in 0 until nodes.length) {
            val el = nodes.item(i) as? Element ?: continue
            val name = el.getAttribute("name")
            if (name.isNotBlank()) {
                result[name] = el.textContent.orEmpty()
            }
        }
        return result
    }

    private fun parseStringArrays(file: File): Map<String, List<String>> {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val arrays = doc.getElementsByTagName("string-array")
        val result = linkedMapOf<String, List<String>>()
        for (i in 0 until arrays.length) {
            val arrayEl = arrays.item(i) as? Element ?: continue
            val name = arrayEl.getAttribute("name")
            if (name.isBlank()) continue
            result[name] = readArrayItems(arrayEl)
        }
        return result
    }

    private fun readArrayItems(arrayEl: Element): List<String> {
        val items = arrayEl.getElementsByTagName("item")
        val values = mutableListOf<String>()
        for (j in 0 until items.length) {
            val itemEl = items.item(j) as? Element ?: continue
            values += itemEl.textContent.orEmpty()
        }
        return values
    }

    private fun extractPlaceholders(value: String): List<String> {
        val regex = Regex("%\\d+\\$[0-9]*[sd]")
        return regex.findAll(value).map { it.value }.sorted().toList()
    }

    @Test
    fun `default English and Portuguese string resources have 100 percent key, array, and placeholder parity`() {
        val resDir = resolveResDir()
        val enFile = File(resDir, "values/strings.xml")
        val ptFile = File(resDir, "values-pt/strings.xml")
        val legacyEnFile = File(resDir, "values-en/strings.xml")

        assertTrue("Missing default English strings.xml", enFile.isFile)
        assertTrue("Missing Portuguese values-pt/strings.xml", ptFile.isFile)
        assertFalse("Legacy values-en/strings.xml must be removed", legacyEnFile.exists())

        val enStrings = parseStrings(enFile)
        val ptStrings = parseStrings(ptFile)

        val missingInEn = ptStrings.keys - enStrings.keys
        val extraInEn = enStrings.keys - ptStrings.keys
        assertTrue("Missing keys in values/strings.xml: $missingInEn", missingInEn.isEmpty())
        assertTrue("Missing keys in values-pt/strings.xml: $extraInEn", extraInEn.isEmpty())

        enStrings.forEach { (key, enVal) ->
            val ptVal = ptStrings.getValue(key)
            assertEquals(
                "Format placeholders mismatch for key '$key'",
                extractPlaceholders(ptVal),
                extractPlaceholders(enVal)
            )
        }

        val removedKeys = setOf(
            "settings_subtitle_section",
            "settings_sub_pt",
            "settings_sub_en",
            "settings_sub_off"
        )
        removedKeys.forEach { key ->
            assertFalse("Removed subtitle key '$key' still in EN", key in enStrings)
            assertFalse("Removed subtitle key '$key' still in PT", key in ptStrings)
        }
    }

    @Test
    fun `loading and splash string-arrays have identical keys and item counts in English and Portuguese`() {
        val resDir = resolveResDir()
        val enArrays = parseStringArrays(File(resDir, "values/strings.xml"))
        val ptArrays = parseStringArrays(File(resDir, "values-pt/strings.xml"))

        assertEquals(ptArrays.keys, enArrays.keys)
        enArrays.forEach { (key, enItems) ->
            val ptItems = ptArrays.getValue(key)
            assertEquals("Array size mismatch for '$key'", ptItems.size, enItems.size)
            assertTrue("Array '$key' should not be empty", enItems.isNotEmpty())
        }
    }
}
