package com.salim.asanaksms.data.local

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.salim.asanaksms.data.model.P2pSmsItem
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.util.zip.ZipInputStream

data class P2pImportResult(
    val items: List<P2pSmsItem>,
    val fileName: String,
    val skippedRows: Int
)

/**
 * Zero-dependency parser for Excel (.xlsx) and delimited text (.csv / .tsv / .txt)
 * using Android's built-in ZipInputStream + XmlPullParser (keeps APK small & R8 clean).
 */
object ExcelCsvParser {

    fun parseUri(context: Context, uri: Uri, defaultSource: String): Result<P2pImportResult> {
        return try {
            val fileName = resolveFileName(context, uri)
            val lower = fileName.lowercase()
            val rawRows = context.contentResolver.openInputStream(uri)?.use { stream ->
                when {
                    lower.endsWith(".xlsx") -> parseXlsx(stream)
                    lower.endsWith(".xls") -> {
                        return Result.failure(
                            IllegalArgumentException("فرمت قدیمی .xls پشتیبانی نمی‌شود؛ لطفاً فایل را با فرمت .xlsx یا .csv ذخیره کنید.")
                        )
                    }
                    else -> parseCsv(stream)
                }
            } ?: return Result.failure(IllegalArgumentException("امکان خواندن فایل انتخاب‌شده وجود ندارد."))

            val result = mapRowsToP2pItems(rawRows, defaultSource, fileName)
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun resolveFileName(context: Context, uri: Uri): String {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) return cursor.getString(idx) ?: "file"
                }
            }
        return uri.lastPathSegment ?: "file"
    }

    private fun parseCsv(input: InputStream): List<List<String>> {
        val reader = BufferedReader(InputStreamReader(input, Charsets.UTF_8))
        val text = reader.readText().removePrefix("\uFEFF")
        val lines = text.split(Regex("""\r\n|\n|\r""")).filter { it.isNotBlank() }
        if (lines.isEmpty()) return emptyList()

        val firstLine = lines.first()
        val delimiter = when {
            firstLine.count { it == ';' } > firstLine.count { it == ',' } &&
                firstLine.count { it == ';' } >= firstLine.count { it == '\t' } -> ';'
            firstLine.count { it == '\t' } > firstLine.count { it == ',' } -> '\t'
            else -> ','
        }

        return lines.map { splitCsvLine(it, delimiter) }
    }

    private fun splitCsvLine(line: String, delimiter: Char): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        current.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                ch == delimiter && !inQuotes -> {
                    result.add(current.toString().trim())
                    current.clear()
                }
                else -> current.append(ch)
            }
            i++
        }
        result.add(current.toString().trim())
        return result
    }

    private fun parseXlsx(input: InputStream): List<List<String>> {
        val sharedStrings = mutableListOf<String>()
        var sheetXmlBytes: ByteArray? = null
        var firstSheetFallback: ByteArray? = null

        ZipInputStream(input).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                val name = entry.name
                when {
                    name == "xl/sharedStrings.xml" -> {
                        sharedStrings.addAll(parseSharedStrings(zip.readBytes()))
                    }
                    name == "xl/worksheets/sheet1.xml" -> {
                        sheetXmlBytes = zip.readBytes()
                    }
                    firstSheetFallback == null && name.startsWith("xl/worksheets/sheet") && name.endsWith(".xml") -> {
                        firstSheetFallback = zip.readBytes()
                    }
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }

        val xml = sheetXmlBytes ?: firstSheetFallback
            ?: throw IllegalArgumentException("هیچ برگه‌ای (worksheet) درون فایل اکسل پیدا نشد.")
        return parseSheetXml(xml, sharedStrings)
    }

    private fun parseSharedStrings(bytes: ByteArray): List<String> {
        val strings = mutableListOf<String>()
        val factory = XmlPullParserFactory.newInstance()
        val parser = factory.newPullParser()
        parser.setInput(bytes.inputStream(), "UTF-8")

        var inSi = false
        var inText = false
        val buffer = StringBuilder()

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> when (parser.name) {
                    "si" -> {
                        inSi = true
                        buffer.clear()
                    }
                    "t" -> if (inSi) inText = true
                }
                XmlPullParser.TEXT -> if (inSi && inText) buffer.append(parser.text ?: "")
                XmlPullParser.END_TAG -> when (parser.name) {
                    "t" -> inText = false
                    "si" -> {
                        strings.add(buffer.toString())
                        inSi = false
                    }
                }
            }
            event = parser.next()
        }
        return strings
    }

    private fun parseSheetXml(bytes: ByteArray, sharedStrings: List<String>): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val factory = XmlPullParserFactory.newInstance()
        val parser = factory.newPullParser()
        parser.setInput(bytes.inputStream(), "UTF-8")

        var currentRow = mutableMapOf<Int, String>()
        var currentColIndex = -1
        var currentCellType = ""
        var inValue = false
        var inInlineText = false
        val valueBuffer = StringBuilder()

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> when (parser.name) {
                    "row" -> currentRow = mutableMapOf()
                    "c" -> {
                        val ref = parser.getAttributeValue(null, "r") ?: ""
                        currentColIndex = columnIndexFromRef(ref)
                        currentCellType = parser.getAttributeValue(null, "t") ?: ""
                        valueBuffer.clear()
                    }
                    "v" -> inValue = true
                    "t" -> if (currentCellType == "inlineStr") inInlineText = true
                }
                XmlPullParser.TEXT -> {
                    if (inValue || inInlineText) valueBuffer.append(parser.text ?: "")
                }
                XmlPullParser.END_TAG -> when (parser.name) {
                    "v" -> inValue = false
                    "t" -> inInlineText = false
                    "c" -> {
                        val raw = valueBuffer.toString().trim()
                        val resolved = when (currentCellType) {
                            "s" -> raw.toIntOrNull()?.let { sharedStrings.getOrNull(it) } ?: ""
                            else -> raw
                        }
                        if (currentColIndex >= 0) {
                            currentRow[currentColIndex] = resolved.trim()
                        }
                    }
                    "row" -> {
                        if (currentRow.isNotEmpty()) {
                            val maxCol = currentRow.keys.maxOrNull() ?: 0
                            val rowList = (0..maxCol).map { currentRow[it] ?: "" }
                            if (rowList.any { it.isNotBlank() }) rows.add(rowList)
                        }
                    }
                }
            }
            event = parser.next()
        }
        return rows
    }

    private fun columnIndexFromRef(cellRef: String): Int {
        var col = 0
        for (ch in cellRef) {
            if (ch in 'A'..'Z') {
                col = col * 26 + (ch - 'A' + 1)
            } else if (ch in 'a'..'z') {
                col = col * 26 + (ch - 'a' + 1)
            } else {
                break
            }
        }
        return (col - 1).coerceAtLeast(0)
    }

    private fun mapRowsToP2pItems(
        rawRows: List<List<String>>,
        defaultSource: String,
        fileName: String
    ): P2pImportResult {
        if (rawRows.isEmpty()) {
            return P2pImportResult(emptyList(), fileName, 0)
        }

        val header = rawRows.first().map { it.lowercase().trim() }
        val sourceIdx = header.indexOfFirst {
            it in setOf("source", "from", "sender", "line", "خط", "فرستنده", "شماره خط")
        }
        val destIdx = header.indexOfFirst {
            it in setOf("destination", "dest", "to", "mobile", "phone", "number", "گیرنده", "موبایل", "شماره", "شماره گیرنده")
        }
        val msgIdx = header.indexOfFirst {
            it in setOf("message", "msg", "text", "body", "متن", "پیام", "پیامک", "متن پیامک")
        }
        val blIdx = header.indexOfFirst {
            it in setOf("send_to_blacklist", "blacklist", "لیست سیاه")
        }

        val hasHeader = destIdx >= 0 && msgIdx >= 0
        val dataRows = if (hasHeader) rawRows.drop(1) else rawRows

        val resolvedSourceIdx = if (hasHeader) sourceIdx else if ((rawRows.firstOrNull()?.size ?: 0) >= 3) 0 else -1
        val resolvedDestIdx = if (hasHeader) destIdx else if ((rawRows.firstOrNull()?.size ?: 0) >= 3) 1 else 0
        val resolvedMsgIdx = if (hasHeader) msgIdx else if ((rawRows.firstOrNull()?.size ?: 0) >= 3) 2 else 1
        val resolvedBlIdx = if (hasHeader) blIdx else if ((rawRows.firstOrNull()?.size ?: 0) >= 4) 3 else -1

        val items = mutableListOf<P2pSmsItem>()
        var skipped = 0

        for (row in dataRows) {
            val source = if (resolvedSourceIdx >= 0) row.getOrNull(resolvedSourceIdx)?.trim().orEmpty() else ""
            val dest = row.getOrNull(resolvedDestIdx)?.trim().orEmpty()
            val message = row.getOrNull(resolvedMsgIdx)?.trim().orEmpty()
            val rawBl = if (resolvedBlIdx >= 0) row.getOrNull(resolvedBlIdx)?.trim()?.lowercase().orEmpty() else ""
            val sendToBlacklist = if (rawBl in setOf("1", "true", "yes", "بله")) 1 else 0

            val finalSource = source.ifBlank { defaultSource.trim() }
            if (dest.isNotBlank() && message.isNotBlank()) {
                items.add(
                    P2pSmsItem(
                        source = finalSource,
                        destination = dest,
                        message = message,
                        sendToBlacklist = sendToBlacklist
                    )
                )
            } else {
                skipped++
            }
        }

        return P2pImportResult(items, fileName, skipped)
    }
}
