package com.tajemniktv.tajos.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals

class LegacyExportCompatibilityTest {
    @Test
    fun legacyJsonRetainsVersionAndCompleteRowsIncludingEmptyExports() {
        val node = NodeEntity(id = 1, type = "note", title = "Export me", content = "Body",
            status = "archived", createdAt = 1, updatedAt = 2)
        for (nodes in listOf(emptyList(), listOf(node))) {
            val export = ExportData(version = LEGACY_EXPORT_VERSION, nodes = nodes)
            val json = Json.encodeToString(export)
            assertEquals("2", Json.parseToJsonElement(json).jsonObject.getValue("version").jsonPrimitive.content)
            assertEquals(export, Json.decodeFromString<ExportData>(json))
        }
    }
}
