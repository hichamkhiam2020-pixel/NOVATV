package com.example.data.network

import android.util.JsonReader
import android.util.JsonToken
import com.example.data.local.ChannelEntity
import com.example.data.model.HiTvCategory
import com.example.data.model.StreamStatus
import com.example.data.model.StreamType
import java.io.InputStream
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets
import java.text.Normalizer

object TextNormalizer {
    private val diacriticsRegex = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val arabicTashkeelRegex = Regex("[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06ED]")

    fun normalize(input: String): String {
        if (input.isEmpty()) return ""
        val decomposed = Normalizer.normalize(input, Normalizer.Form.NFD)
        return decomposed
            .replace(diacriticsRegex, "")
            .replace(arabicTashkeelRegex, "")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ٱ', 'ا')
            .replace('ة', 'ه')
            .replace('ى', 'ي')
            .replace('ؤ', 'و')
            .replace('ئ', 'ي')
            .lowercase()
            .trim()
    }
}

object ChannelJsonParser {

    fun parse(inputStream: InputStream): List<ChannelEntity> {
        val result = ArrayList<ChannelEntity>(256)
        JsonReader(InputStreamReader(inputStream, StandardCharsets.UTF_8)).use { reader ->
            reader.isLenient = true
            when (reader.peek()) {
                JsonToken.BEGIN_ARRAY -> readChannelArray(reader, result)
                JsonToken.BEGIN_OBJECT -> {
                    reader.beginObject()
                    while (reader.hasNext()) {
                        val key = reader.nextName()
                        if (key.equals("channels", ignoreCase = true) && reader.peek() == JsonToken.BEGIN_ARRAY) {
                            readChannelArray(reader, result)
                        } else {
                            reader.skipValue()
                        }
                    }
                    reader.endObject()
                }
                else -> reader.skipValue()
            }
        }
        return result
    }

    private fun readChannelArray(reader: JsonReader, out: MutableList<ChannelEntity>) {
        val seenIds = HashSet<String>(256)
        var order = 0
        reader.beginArray()
        while (reader.hasNext()) {
            if (reader.peek() != JsonToken.BEGIN_OBJECT) {
                reader.skipValue()
                continue
            }
            val entity = readChannelObject(reader, order)
            if (entity != null && seenIds.add(entity.id)) {
                out.add(entity)
                order++
            }
        }
        reader.endArray()
    }

    private fun readChannelObject(reader: JsonReader, sortOrder: Int): ChannelEntity? {
        var id = ""
        var name = ""
        var logo = ""
        var country = "International"
        var category = HiTvCategory.GENERAL.key
        var streamType = StreamType.HLS.wireValue
        var url = ""
        var enabled = true
        var broadcasterGroup = "GENERAL"
        var isPopular = false
        var isPaidAuthRequired = false

        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = reader.nextStringOrEmpty()
                "name" -> name = reader.nextStringOrEmpty()
                "logo" -> logo = reader.nextStringOrEmpty()
                "country" -> country = reader.nextStringOrEmpty().ifBlank { "International" }
                "category" -> category = HiTvCategory.normalize(reader.nextStringOrEmpty())
                "streamType", "stream_type", "type" -> streamType = StreamType.fromWire(reader.nextStringOrEmpty()).wireValue
                "url" -> url = reader.nextStringOrEmpty()
                "enabled" -> enabled = reader.nextBooleanOrDefault(true)
                "broadcasterGroup", "group" -> broadcasterGroup = reader.nextStringOrEmpty().ifBlank { "GENERAL" }.uppercase()
                "popular", "isPopular" -> isPopular = reader.nextBooleanOrDefault(false)
                "paidAuthRequired", "isPaidAuthRequired" -> isPaidAuthRequired = reader.nextBooleanOrDefault(false)
                else -> reader.skipValue()
            }
        }
        reader.endObject()

        if (name.isBlank()) return null
        val finalId = id.ifBlank { "ch_${sortOrder}_${name.hashCode()}" }.trim()
        val cleanName = name.trim()
        val cleanCountry = country.trim()
        val cleanUrl = url.trim()
        val cleanLogo = logo.trim()
        val initialStatus = when {
            isPaidAuthRequired -> StreamStatus.AUTH_REQUIRED.wireValue
            cleanUrl.isBlank() && broadcasterGroup == "SNRT" -> StreamStatus.AUTH_REQUIRED.wireValue
            cleanUrl.isBlank() -> StreamStatus.NOT_CONFIGURED.wireValue
            else -> StreamStatus.NOT_CONFIGURED.wireValue
        }
        val searchKey = TextNormalizer.normalize("$cleanName $cleanCountry $category $broadcasterGroup")

        return ChannelEntity(
            id = finalId,
            name = cleanName,
            logo = cleanLogo,
            country = cleanCountry,
            category = category,
            streamType = streamType,
            url = cleanUrl,
            enabled = enabled,
            broadcasterGroup = broadcasterGroup,
            isPopular = isPopular,
            isPaidAuthRequired = isPaidAuthRequired,
            streamStatus = initialStatus,
            searchKey = searchKey,
            sortOrder = sortOrder,
        )
    }

    private fun JsonReader.nextStringOrEmpty(): String = when (peek()) {
        JsonToken.STRING, JsonToken.NUMBER -> nextString()
        JsonToken.BOOLEAN -> nextBoolean().toString()
        JsonToken.NULL -> {
            nextNull()
            ""
        }
        else -> {
            skipValue()
            ""
        }
    }

    private fun JsonReader.nextBooleanOrDefault(defaultValue: Boolean): Boolean = when (peek()) {
        JsonToken.BOOLEAN -> nextBoolean()
        JsonToken.NUMBER -> nextInt() != 0
        JsonToken.STRING -> nextString().trim().let {
            it.equals("true", ignoreCase = true) || it == "1"
        }
        JsonToken.NULL -> {
            nextNull()
            defaultValue
        }
        else -> {
            skipValue()
            defaultValue
        }
    }
}
