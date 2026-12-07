package persistence

import model.TrackerData
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.dataformat.xml.XmlMapper
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import java.io.File

class PersistenceService {

    private val jsonMapper = ObjectMapper().registerKotlinModule()
    private val xmlMapper = XmlMapper().registerKotlinModule()

    // Selects the storage format
    private fun getMapper(file: File): ObjectMapper {
        return when (file.extension.lowercase()) {
            "json" -> jsonMapper
            "xml" -> xmlMapper
            else -> throw IllegalArgumentException("Invalid file format.")
        }
    }

    // Saves application data
    fun save(file: File, data: TrackerData) {
        getMapper(file)
            .writerWithDefaultPrettyPrinter()
            .writeValue(file, data)
    }

    // Loads application data
    fun load(file: File): TrackerData {
        return getMapper(file)
            .readValue(file, TrackerData::class.java)
    }
}