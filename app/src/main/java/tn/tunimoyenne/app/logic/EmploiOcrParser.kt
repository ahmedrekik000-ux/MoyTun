package tn.tunimoyenne.app.logic

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.media.ExifInterface
import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.googlecode.tesseract.android.TessBaseAPI
import tn.tunimoyenne.app.model.DayOfWeekTn
import tn.tunimoyenne.app.model.TimetableSlot
import java.io.File
import java.util.Locale
import java.util.UUID
import java.util.concurrent.Executors
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object EmploiOcrParser {

    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler by lazy { Handler(Looper.getMainLooper()) }

    // Ordered from most specific (multi-word / Tunisian Ministry abbreviations) to general
    private val subjectKeywords: List<Pair<List<String>, String>> = listOf(
        listOf("التا و الجغ", "تا و جغ", "تاريخ وجغ", "تاريخ و جغ", "تاريخ وجغرافيا", "التاريخ والجغرافيا", "hist geo", "histoire geo") to "Histoire - Géographie",
        listOf("خوارزميات وبرم", "خوارزميات", "خوارزمي", "برمجه", "برمجة", "algorithmique", "algo") to "Algorithmique & Prog.",
        listOf("الانظمه والشبكات", "الأنظمة والشبكات", "انظمه وشبكات", "أنظمة وشبكات", "الشبكات", "الانظمه", "الأنظمة", "sti", "tic") to "STI",
        listOf("ع فيزيائيه", "ع فيزيائية", "علوم فيزيائيه", "علوم فيزيائية", "فيزيائيه", "فيزيائية", "فيزياء", "علوم فيزياء", "sciences physiques", "physique", "chimie", "phys") to "Sciences Physiques",
        listOf("ع الحياه", "ع الحياة", "علوم الحياه", "علوم الحياة", "علوم طبيعيه", "علوم طبيعية", "علوم بيولوجيه", "بيولوجيا", "sciences naturelles", "sciences biologiques", "biologie", "svt", "bio") to "SVT",
        listOf("ت بدنيه", "ت بدنية", "تربيه بدنيه", "تربية بدنية", "بدنيه", "بدنية", "رياضه", "رياضة", "education physique", "éducation physique", "sport", "eps") to "Éducation Physique (Sport)",
        listOf("ت تشكيليه", "ت تشكيلية", "تربيه تشكيليه", "تربية تشكيلية", "تشكيليه", "تشكيلية", "arts plastiques", "education artistique") to "Éducation Artistique",
        listOf("ت اسلاميه", "ت إسلامية", "تفكير اسلامي", "تفكير إسلامي", "تربيه اسلاميه", "تربية إسلامية", "اسلاميه", "إسلامية", "pensee islamique", "pensée islamique", "islamique") to "Pensée Islamique",
        listOf("ت مدنيه", "ت مدنية", "تربيه مدنيه", "تربية مدنية", "مدنيه", "مدنية", "education civique", "éducation civique", "civique") to "Éducation Civique",
        listOf("رياضيات", "رياضات", "mathématiques", "mathematiques", "maths", "math") to "Mathématiques",
        listOf("اللغه العربيه", "اللغة العربية", "عربيه", "عربية", "عربي", "arabe", "arab") to "Arabe",
        listOf("اللغه الفرنسيه", "اللغة الفرنسية", "فرنسيه", "فرنسية", "فرنسي", "français", "francais", "fran") to "Français",
        listOf("اللغه الانقليزيه", "اللغة الانقليزية", "انقليزيه", "انقليزية", "إنقليزية", "انجليزيه", "انجليزية", "إنجليزية", "anglais", "english", "angl") to "Anglais",
        listOf("المانيه", "ألمانية", "المانية", "الألمانية", "allemand", "german") to "Allemand",
        listOf("اسبانيه", "إسبانية", "اسبانية", "الإسبانية", "espagnol", "spanish") to "Espagnol",
        listOf("ايطاليه", "إيطالية", "ايطالية", "الإيطالية", "italien", "italian") to "Italien",
        listOf("الفلسفه", "الفلسفة", "فلسفه", "فلسفة", "philosophie", "philo") to "Philosophie",
        listOf("اعلاميه", "إعلامية", "علوم الاعلاميه", "علوم الإعلامية", "informatique", "info") to "Informatique",
        listOf("تكنولوجيا", "التكنولوجيا", "تكنو", "technologie", "tech") to "Technologie",
        listOf("اقتصاد", "الاقتصاد", "économie", "economie", "éco", "eco") to "Économie",
        listOf("تصرف", "التصرف", "gestion", "compta", "gest") to "Gestion",
        listOf("تاريخ", "التاريخ", "histoire", "hist") to "Histoire",
        listOf("جغرافيا", "الجغرافيا", "جغرافيه", "géographie", "geographie", "géo", "geo") to "Géographie"
    )

    private val dayKeywords: List<Pair<List<String>, DayOfWeekTn>> = listOf(
        listOf("lundi", "lun", "الاثنين", "الإثنين") to DayOfWeekTn.LUNDI,
        listOf("mardi", "mar", "الثلاثاء") to DayOfWeekTn.MARDI,
        listOf("mercredi", "mer", "الاربعاء", "الأربعاء") to DayOfWeekTn.MERCREDI,
        listOf("jeudi", "jeu", "الخميس") to DayOfWeekTn.JEUDI,
        listOf("vendredi", "ven", "الجمعه", "الجمعة") to DayOfWeekTn.VENDREDI,
        listOf("samedi", "sam", "السبت") to DayOfWeekTn.SAMEDI
    )

    private val timeRegex = Regex("""(\d{1,2})\s*[hH:]\s*(\d{2})?""")
    private val roomCodeRegex = Regex("""\b(SP\d+|Sc\d+|PH\d+|Inf\d+|TP\d+|Lab\d*|Info\d*|\d{1,2})\b""", RegexOption.IGNORE_CASE)

    fun recognizeFromUri(
        context: Context,
        uri: Uri,
        onResult: (List<TimetableSlot>, String) -> Unit,
        onError: (String) -> Unit
    ) {
        executor.execute {
            try {
                val bitmap = decodeScaledAndOrientedBitmap(context, uri)
                    ?: throw IllegalArgumentException("Impossible de décoder l'image")
                try {
                    runTesseractSmart(context, bitmap, onResult, onError)
                } finally {
                    if (!bitmap.isRecycled) bitmap.recycle()
                }
            } catch (e: Exception) {
                mainHandler.post { onError(e.message ?: "Impossible de lire l'image") }
            }
        }
    }

    fun recognizeFromBitmap(
        context: Context,
        bitmap: Bitmap,
        onResult: (List<TimetableSlot>, String) -> Unit,
        onError: (String) -> Unit
    ) {
        executor.execute {
            try {
                runTesseractSmart(context, bitmap, onResult, onError)
            } catch (e: Exception) {
                mainHandler.post { onError(e.message ?: "Erreur lors du scan") }
            }
        }
    }

    private fun runTesseractSmart(
        context: Context,
        bitmap: Bitmap,
        onResult: (List<TimetableSlot>, String) -> Unit,
        onError: (String) -> Unit
    ) {
        val dataPath = ensureTessDataCopied(context)
        val tessAra = TessBaseAPI()
        val araOk = tessAra.init(dataPath, "ara")
        if (!araOk) {
            tessAra.recycle()
            mainHandler.post { onError("Modèle OCR (ara) introuvable") }
            return
        }

        try {
            // 1. Specialized Tunisian RTL grid-table detection (keeps ALL occupied time slots!)
            val gridResult = tryParseTunisianGrid(bitmap, tessAra)
            if (gridResult.first.size >= 2) {
                mainHandler.post { onResult(gridResult.first, gridResult.second) }
                return
            }
        } finally {
            tessAra.recycle()
        }

        // 2. Fallback: full-image ara+fra OCR + line-by-line parser (for plain lists/screenshots)
        val tessCombo = TessBaseAPI()
        if (!tessCombo.init(dataPath, "ara+fra")) {
            tessCombo.recycle()
            mainHandler.post { onError("Modèle OCR (ara+fra) introuvable") }
            return
        }
        try {
            tessCombo.setPageSegMode(TessBaseAPI.PageSegMode.PSM_AUTO)
            val enhanced = enhanceForOcr(bitmap, upscaleToMinHeight = 0)
            try {
                tessCombo.setImage(enhanced)
                val rawText = tessCombo.utF8Text ?: ""
                val slots = parseRawText(rawText)
                mainHandler.post { onResult(slots, rawText) }
            } finally {
                if (enhanced !== bitmap && !enhanced.isRecycled) enhanced.recycle()
            }
        } finally {
            tessCombo.recycle()
        }
    }

    private data class GridBounds(
        val tableLeft: Int,
        val tableTop: Int,
        val tableRight: Int,
        val tableBottom: Int,
        val bodyTop: Int,
        val dayColLeft: Int,
        val rowBoundaries: List<Int>,   // 7 entries for 6 day rows
        val colBoundaries: List<Int>    // 11 entries for 10 hour cols (left=17-18 .. right=08-09)
    )

    private data class CellBlock(
        val day: DayOfWeekTn,
        val startHour: Int,
        val endHour: Int,
        val left: Int,
        val top: Int,
        val right: Int,
        val bottom: Int
    )

    private fun tryParseTunisianGrid(bitmap: Bitmap, tess: TessBaseAPI): Pair<List<TimetableSlot>, String> {
        val bounds = detectTunisianGridBounds(bitmap) ?: return emptyList<TimetableSlot>() to ""
        val w = bitmap.width
        val h = bitmap.height

        // Build downsampled grayscale buffer inside the detected table for fast cell shading checks
        val gray = IntArray(w * h)
        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
        for (i in pixels.indices) {
            val p = pixels[i]
            gray[i] = ((p shr 16 and 0xFF) * 299 + (p shr 8 and 0xFF) * 587 + (p and 0xFF) * 114) / 1000
        }

        // Estimate "white" reference luminance from the top-90th percentile of cell centers
        val cellMeans = mutableListOf<Int>()
        for (r in 0 until 6) {
            val rTop = bounds.rowBoundaries[r]
            val rBot = bounds.rowBoundaries[r + 1]
            for (c in 0 until 10) {
                val cLeft = bounds.colBoundaries[c]
                val cRight = bounds.colBoundaries[c + 1]
                cellMeans.add(regionMeanLum(gray, w, h, cLeft, rTop, cRight, rBot, insetPct = 0.22f))
            }
        }
        if (cellMeans.isEmpty()) return emptyList<TimetableSlot>() to ""
        val sortedMeans = cellMeans.sorted()
        val whiteLum = sortedMeans[(sortedMeans.size * 0.85f).toInt().coerceIn(0, sortedMeans.lastIndex)]

        val blocks = mutableListOf<CellBlock>()
        val days = DayOfWeekTn.entries

        for (r in 0 until 6) {
            val rTop = bounds.rowBoundaries[r]
            val rBot = bounds.rowBoundaries[r + 1]
            val occupied = BooleanArray(10)
            for (c in 0 until 10) {
                val cLeft = bounds.colBoundaries[c]
                val cRight = bounds.colBoundaries[c + 1]
                val meanLum = regionMeanLum(gray, w, h, cLeft, rTop, cRight, rBot, insetPct = 0.16f)
                val inkRatio = regionDarkRatio(gray, w, h, cLeft, rTop, cRight, rBot, threshold = min(145, whiteLum - 45), insetPct = 0.14f)
                val isShaded = meanLum < whiteLum - 11
                val hasText = inkRatio > 0.032f
                occupied[c] = isShaded || hasText
            }

            // Walk left-to-right merging consecutive occupied columns when there is NO strong vertical divider
            var c = 0
            while (c < 10) {
                if (!occupied[c]) {
                    c++
                    continue
                }
                val startCol = c
                while (c + 1 < 10 && occupied[c + 1]) {
                    val dividerX = bounds.colBoundaries[c + 1]
                    val hasDivider = hasStrongVerticalLine(gray, w, h, dividerX, rTop, rBot)
                    if (hasDivider) break
                    c++
                }
                val endCol = c
                // RTL mapping: col 9 (rightmost) = 08:00..09:00, col 0 (leftmost) = 17:00..18:00
                val startHour = 8 + (9 - endCol)
                val endHour = 8 + (9 - startCol) + 1
                blocks.add(
                    CellBlock(
                        day = days[r],
                        startHour = startHour.coerceIn(8, 17),
                        endHour = endHour.coerceIn(9, 18),
                        left = bounds.colBoundaries[startCol],
                        top = rTop,
                        right = bounds.colBoundaries[endCol + 1],
                        bottom = rBot
                    )
                )
                c++
            }
        }

        if (blocks.isEmpty()) return emptyList<TimetableSlot>() to ""

        val slots = mutableListOf<TimetableSlot>()
        val debugText = StringBuilder()
        tess.setPageSegMode(TessBaseAPI.PageSegMode.PSM_SINGLE_BLOCK)

        for (block in blocks) {
            val padX = max(2, ((block.right - block.left) * 0.04f).roundToInt())
            val padY = max(2, ((block.bottom - block.top) * 0.07f).roundToInt())
            val x1 = (block.left + padX).coerceIn(0, w - 1)
            val y1 = (block.top + padY).coerceIn(0, h - 1)
            val cw = (block.right - padX - x1).coerceAtLeast(1).coerceAtMost(w - x1)
            val ch = (block.bottom - padY - y1).coerceAtLeast(1).coerceAtMost(h - y1)
            if (cw < 8 || ch < 8) continue

            val cellBitmap = Bitmap.createBitmap(bitmap, x1, y1, cw, ch)
            val rawCellText = try {
                val fullText = ocrPreparedCell(tess, cellBitmap)
                val fullMatches = matchAllSubjects(normalizeArabicForMatch(fullText))
                if (fullMatches.isNotEmpty()) {
                    fullText
                } else {
                    // Tunisian split cells (two groups separated by a diagonal slash) read better when split top/bottom
                    val halfH = (cellBitmap.height / 2).coerceAtLeast(1)
                    val topCrop = Bitmap.createBitmap(cellBitmap, 0, 0, cellBitmap.width, halfH)
                    val botCrop = Bitmap.createBitmap(cellBitmap, 0, halfH, cellBitmap.width, (cellBitmap.height - halfH).coerceAtLeast(1))
                    try {
                        val topText = ocrPreparedCell(tess, topCrop)
                        val botText = ocrPreparedCell(tess, botCrop)
                        "$fullText\n$topText\n$botText"
                    } finally {
                        if (!topCrop.isRecycled) topCrop.recycle()
                        if (!botCrop.isRecycled) botCrop.recycle()
                    }
                }
            } finally {
                if (!cellBitmap.isRecycled) cellBitmap.recycle()
            }

            val cleaned = normalizeArabicForMatch(rawCellText)
            val matchedSubjects = matchAllSubjects(cleaned)
            val room = extractRoomCode(rawCellText)
            val startStr = String.format(Locale.US, "%02d:00", block.startHour)
            val endStr = String.format(Locale.US, "%02d:00", block.endHour)

            debugText.appendLine("${block.day.shortLabel} $startStr-$endStr: ${rawCellText.replace('\n', ' ').trim()}")

            // ALWAYS keep every detected occupied grid block (even when low-res text was blurry)
            // so the student can tap unmatched cells in 1 click inside the scan review dialog.
            val label = if (matchedSubjects.isNotEmpty()) {
                matchedSubjects.take(2).joinToString(" / ")
            } else {
                ""
            }
            slots.add(
                TimetableSlot(
                    id = UUID.randomUUID().toString(),
                    day = block.day,
                    startTime = startStr,
                    endTime = endStr,
                    subjectName = label,
                    room = room
                )
            )
        }

        return slots.sortedWith(compareBy({ it.day.index }, { it.startTime })) to debugText.toString()
    }

    private fun ocrPreparedCell(tess: TessBaseAPI, cellBitmap: Bitmap): String {
        val prepared = enhanceForOcr(cellBitmap, upscaleToMinHeight = 200)
        return try {
            tess.setImage(prepared)
            tess.utF8Text ?: ""
        } finally {
            if (prepared !== cellBitmap && !prepared.isRecycled) prepared.recycle()
        }
    }

    private fun detectTunisianGridBounds(bitmap: Bitmap): GridBounds? {
        val w = bitmap.width
        val h = bitmap.height
        if (w < 200 || h < 120) return null

        val scale = if (w > 900) 900f / w else 1f
        val sw = (w * scale).roundToInt().coerceAtLeast(100)
        val sh = (h * scale).roundToInt().coerceAtLeast(80)
        val small = if (scale < 1f) Bitmap.createScaledBitmap(bitmap, sw, sh, true) else bitmap

        val pixels = IntArray(sw * sh)
        small.getPixels(pixels, 0, sw, 0, 0, sw, sh)
        if (small !== bitmap && !small.isRecycled) small.recycle()

        val dark = BooleanArray(sw * sh)
        val rowCounts = IntArray(sh)
        for (y in 0 until sh) {
            var count = 0
            val offset = y * sw
            for (x in 0 until sw) {
                val p = pixels[offset + x]
                val lum = ((p shr 16 and 0xFF) * 299 + (p shr 8 and 0xFF) * 587 + (p and 0xFF) * 114) / 1000
                if (lum < 135) {
                    dark[offset + x] = true
                    count++
                }
            }
            rowCounts[y] = count
        }

        // Find horizontal lines spanning at least 48% of the image width
        val hLineThreshold = (sw * 0.48f).toInt()
        val rawHLines = findPeakCenters(rowCounts, hLineThreshold, minGap = max(4, (sh * 0.028f).toInt()))
        if (rawHLines.size < 6) return null

        // The table outer span is from the first long horizontal line to the last
        val tableTopS = rawHLines.first()
        val tableBotS = rawHLines.last()
        val tableHeightS = tableBotS - tableTopS
        if (tableHeightS < sh * 0.25f) return null

        // Vertical projection restricted to the detected table height
        val colCounts = IntArray(sw)
        for (x in 0 until sw) {
            var count = 0
            for (y in tableTopS..tableBotS) {
                if (dark[y * sw + x]) count++
            }
            colCounts[x] = count
        }

        val vLineThreshold = (tableHeightS * 0.48f).toInt()
        val rawVLines = findPeakCenters(colCounts, vLineThreshold, minGap = max(4, (sw * 0.025f).toInt()))
        if (rawVLines.size < 3) return null

        val tableLeftS = rawVLines.first()
        val tableRightS = rawVLines.last()
        val tableWidthS = tableRightS - tableLeftS
        if (tableWidthS < sw * 0.45f) return null

        // Header row is the thin top row between hLines[0] and hLines[1] (if there are >= 8 lines)
        val bodyTopS = if (rawHLines.size >= 8 && (rawHLines[1] - rawHLines[0]) < tableHeightS * 0.14f) {
            rawHLines[1]
        } else {
            // Estimate header height (~8% of table height)
            tableTopS + (tableHeightS * 0.08f).roundToInt()
        }

        // Rightmost column is the day-label column (typically 8%–16% of table width)
        val secondLastV = rawVLines.getOrNull(rawVLines.size - 2) ?: (tableRightS - (tableWidthS * 0.11f).roundToInt())
        val dayColWidth = tableRightS - secondLastV
        val dayColLeftS = if (dayColWidth in (tableWidthS * 0.06f).toInt()..(tableWidthS * 0.18f).toInt()) {
            secondLastV
        } else {
            tableRightS - (tableWidthS * 0.11f).roundToInt()
        }

        val invScale = 1f / scale
        val tableLeft = (tableLeftS * invScale).roundToInt().coerceIn(0, w - 1)
        val tableTop = (tableTopS * invScale).roundToInt().coerceIn(0, h - 1)
        val tableRight = (tableRightS * invScale).roundToInt().coerceIn(tableLeft + 10, w)
        val tableBottom = (tableBotS * invScale).roundToInt().coerceIn(tableTop + 10, h)
        val bodyTop = (bodyTopS * invScale).roundToInt().coerceIn(tableTop, tableBottom - 12)
        val dayColLeft = (dayColLeftS * invScale).roundToInt().coerceIn(tableLeft + 20, tableRight)

        // Snap 6 equal row boundaries inside [bodyTop, tableBottom] using detected hLines when close
        val bodyHLines = rawHLines.filter { it >= bodyTopS - 2 }.map { (it * invScale).roundToInt() }
        val rowBoundaries = if (bodyHLines.size == 7) {
            bodyHLines
        } else {
            List(7) { i ->
                val expected = bodyTop + ((tableBottom - bodyTop) * i / 6f).roundToInt()
                bodyHLines.minByOrNull { kotlin.math.abs(it - expected) }
                    ?.takeIf { kotlin.math.abs(it - expected) < (tableBottom - bodyTop) / 14 }
                    ?: expected
            }
        }

        // Snap 10 equal hour column boundaries inside [tableLeft, dayColLeft]
        val scheduleVLines = rawVLines.filter { it <= dayColLeftS + 2 }.map { (it * invScale).roundToInt() }
        val colBoundaries = if (scheduleVLines.size == 11) {
            scheduleVLines
        } else {
            List(11) { i ->
                val expected = tableLeft + ((dayColLeft - tableLeft) * i / 10f).roundToInt()
                scheduleVLines.minByOrNull { kotlin.math.abs(it - expected) }
                    ?.takeIf { kotlin.math.abs(it - expected) < (dayColLeft - tableLeft) / 22 }
                    ?: expected
            }
        }

        return GridBounds(
            tableLeft = tableLeft,
            tableTop = tableTop,
            tableRight = tableRight,
            tableBottom = tableBottom,
            bodyTop = bodyTop,
            dayColLeft = dayColLeft,
            rowBoundaries = rowBoundaries,
            colBoundaries = colBoundaries
        )
    }

    private fun findPeakCenters(counts: IntArray, threshold: Int, minGap: Int): List<Int> {
        val runs = mutableListOf<Int>()
        var i = 0
        while (i < counts.size) {
            if (counts[i] >= threshold) {
                val start = i
                while (i < counts.size && counts[i] >= threshold) i++
                runs.add((start + i - 1) / 2)
            } else {
                i++
            }
        }
        if (runs.isEmpty()) return emptyList()
        val merged = mutableListOf(runs.first())
        for (idx in 1 until runs.size) {
            if (runs[idx] - merged.last() < minGap) {
                merged[merged.lastIndex] = (merged.last() + runs[idx]) / 2
            } else {
                merged.add(runs[idx])
            }
        }
        return merged
    }

    private fun regionMeanLum(
        gray: IntArray,
        w: Int,
        h: Int,
        left: Int,
        top: Int,
        right: Int,
        bottom: Int,
        insetPct: Float
    ): Int {
        val dx = ((right - left) * insetPct).roundToInt()
        val dy = ((bottom - top) * insetPct).roundToInt()
        val x1 = (left + dx).coerceIn(0, w - 1)
        val x2 = (right - dx).coerceIn(x1 + 1, w)
        val y1 = (top + dy).coerceIn(0, h - 1)
        val y2 = (bottom - dy).coerceIn(y1 + 1, h)
        var sum = 0L
        var count = 0L
        for (y in y1 until y2) {
            val rowOff = y * w
            for (x in x1 until x2) {
                sum += gray[rowOff + x]
                count++
            }
        }
        return if (count > 0) (sum / count).toInt() else 255
    }

    private fun regionDarkRatio(
        gray: IntArray,
        w: Int,
        h: Int,
        left: Int,
        top: Int,
        right: Int,
        bottom: Int,
        threshold: Int,
        insetPct: Float
    ): Float {
        val dx = ((right - left) * insetPct).roundToInt()
        val dy = ((bottom - top) * insetPct).roundToInt()
        val x1 = (left + dx).coerceIn(0, w - 1)
        val x2 = (right - dx).coerceIn(x1 + 1, w)
        val y1 = (top + dy).coerceIn(0, h - 1)
        val y2 = (bottom - dy).coerceIn(y1 + 1, h)
        var dark = 0
        var total = 0
        for (y in y1 until y2) {
            val rowOff = y * w
            for (x in x1 until x2) {
                if (gray[rowOff + x] < threshold) dark++
                total++
            }
        }
        return if (total > 0) dark.toFloat() / total else 0f
    }

    private fun hasStrongVerticalLine(
        gray: IntArray,
        w: Int,
        h: Int,
        boundaryX: Int,
        rowTop: Int,
        rowBottom: Int
    ): Boolean {
        val y1 = (rowTop + ((rowBottom - rowTop) * 0.14f).roundToInt()).coerceIn(0, h - 1)
        val y2 = (rowBottom - ((rowBottom - rowTop) * 0.14f).roundToInt()).coerceIn(y1 + 1, h)
        val xStart = (boundaryX - 3).coerceIn(0, w - 1)
        val xEnd = (boundaryX + 3).coerceIn(xStart, w - 1)
        var hitRows = 0
        val totalRows = (y2 - y1).coerceAtLeast(1)
        for (y in y1 until y2) {
            val rowOff = y * w
            var foundDark = false
            for (x in xStart..xEnd) {
                if (gray[rowOff + x] < 135) {
                    foundDark = true
                    break
                }
            }
            if (foundDark) hitRows++
        }
        return hitRows.toFloat() / totalRows >= 0.58f
    }

    private fun enhanceForOcr(src: Bitmap, upscaleToMinHeight: Int): Bitmap {
        val scale = if (upscaleToMinHeight > 0 && src.height < upscaleToMinHeight) {
            (upscaleToMinHeight.toFloat() / src.height).coerceIn(1f, 5.0f)
        } else {
            1f
        }
        val tw = (src.width * scale).roundToInt().coerceAtLeast(1)
        val th = (src.height * scale).roundToInt().coerceAtLeast(1)
        val quietPad = if (upscaleToMinHeight > 0) 20 else 0
        val out = Bitmap.createBitmap(tw + quietPad * 2, th + quietPad * 2, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        canvas.drawColor(Color.WHITE)

        // Draw upscaled grayscale image with strong background-whitening stretch
        val scaled = Bitmap.createScaledBitmap(src, tw, th, true)
        val px = IntArray(tw * th)
        scaled.getPixels(px, 0, tw, 0, 0, tw, th)
        if (scaled !== src && !scaled.isRecycled) scaled.recycle()

        // Find cell background luminance (80th percentile) so shaded grey cells turn pure white
        val sampleStep = max(1, px.size / 600)
        val samples = ArrayList<Int>(650)
        var si = 0
        while (si < px.size) {
            val p = px[si]
            samples.add(((p shr 16 and 0xFF) * 299 + (p shr 8 and 0xFF) * 587 + (p and 0xFF) * 114) / 1000)
            si += sampleStep
        }
        samples.sort()
        val bgLum = samples.getOrNull((samples.size * 0.78f).toInt().coerceIn(0, samples.lastIndex)) ?: 230
        val blackCut = (bgLum * 0.62f).toInt().coerceIn(45, 165)
        val whiteCut = (bgLum * 0.88f).toInt().coerceIn(blackCut + 20, 240)
        val range = (whiteCut - blackCut).coerceAtLeast(1)

        for (i in px.indices) {
            val p = px[i]
            val lum = ((p shr 16 and 0xFF) * 299 + (p shr 8 and 0xFF) * 587 + (p and 0xFF) * 114) / 1000
            val v = when {
                lum <= blackCut -> 0
                lum >= whiteCut -> 255
                else -> ((lum - blackCut) * 255) / range
            }
            px[i] = Color.rgb(v, v, v)
        }

        val clean = Bitmap.createBitmap(px, tw, th, Bitmap.Config.ARGB_8888)
        try {
            canvas.drawBitmap(clean, quietPad.toFloat(), quietPad.toFloat(), Paint(Paint.ANTI_ALIAS_FLAG))
        } finally {
            if (!clean.isRecycled) clean.recycle()
        }
        return out
    }

    private fun ensureTessDataCopied(context: Context): String {
        val rootDir = File(context.filesDir, "tesseract")
        val tessDir = File(rootDir, "tessdata")
        if (!tessDir.exists()) tessDir.mkdirs()

        for (fileName in listOf("ara.traineddata", "fra.traineddata")) {
            val outFile = File(tessDir, fileName)
            if (!outFile.exists() || outFile.length() == 0L) {
                context.assets.open("tessdata/$fileName").use { input ->
                    outFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
            }
        }
        return rootDir.absolutePath
    }

    private fun decodeScaledAndOrientedBitmap(context: Context, uri: Uri): Bitmap? {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, boundsOpts)
        }
        val maxDim = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
        if (maxDim <= 0) return null

        var sampleSize = 1
        while (maxDim / sampleSize > 2400) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, decodeOpts)
        } ?: return null

        val rotationDegrees = try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
        } catch (_: Exception) {
            0f
        }

        if (rotationDegrees == 0f) return decoded

        val matrix = Matrix().apply { postRotate(rotationDegrees) }
        val rotated = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        if (rotated != decoded && !decoded.isRecycled) {
            decoded.recycle()
        }
        return rotated
    }

    private fun normalizeArabicDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '٠'..'٩' -> sb.append(('0' + (ch - '٠')))
                in '۰'..'۹' -> sb.append(('0' + (ch - '۰')))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun normalizeArabicForMatch(input: String): String {
        val withDigits = normalizeArabicDigits(input).lowercase(Locale.ROOT)
        val sb = StringBuilder(withDigits.length)
        for (ch in withDigits) {
            when (ch) {
                'أ', 'إ', 'آ' -> sb.append('ا')
                'ة' -> sb.append('ه')
                'ى' -> sb.append('ي')
                '\u0640' -> Unit // tatweel
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun isLatinWord(keyword: String): Boolean =
        keyword.all { it.code < 0x0250 } && keyword.isNotEmpty()

    private fun matchesKeyword(lineLower: String, keyword: String): Boolean {
        val normKey = normalizeArabicForMatch(keyword)
        return if (isLatinWord(normKey) && normKey.length <= 5) {
            Regex("""(?<![\p{L}\p{N}])${Regex.escape(normKey)}(?![\p{L}\p{N}])""").containsMatchIn(lineLower)
        } else {
            lineLower.contains(normKey)
        }
    }

    private fun matchAllSubjects(normalizedText: String): List<String> {
        val found = mutableListOf<String>()
        for ((keys, label) in subjectKeywords) {
            if (label in found) continue
            // Avoid matching Histoire / Géographie separately when "Histoire - Géographie" matched
            if ((label == "Histoire" || label == "Géographie") && "Histoire - Géographie" in found) continue
            // Avoid matching Informatique when "Algorithmique & Prog." already matched
            if (label == "Informatique" && "Algorithmique & Prog." in found) continue
            if (keys.any { k -> matchesKeyword(normalizedText, k) }) {
                found.add(label)
            }
        }
        return found
    }

    private fun extractRoomCode(rawText: String): String {
        val normalized = normalizeArabicDigits(rawText)
        val lines = normalized.lines().map { it.trim() }.filter { it.isNotEmpty() }
        // Check from bottom line upward since Tunisian timetables put room code at the bottom
        for (line in lines.asReversed()) {
            val match = roomCodeRegex.find(line)
            if (match != null) {
                return match.value
            }
        }
        return ""
    }

    /**
     * Parses raw OCR text (Arabic and/or French) from a Tunisian paper "Emploi du temps".
     */
    fun parseRawText(rawText: String): List<TimetableSlot> {
        val normalized = normalizeArabicDigits(rawText)
        val lines = normalized.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val result = mutableListOf<TimetableSlot>()
        var currentDay = DayOfWeekTn.LUNDI
        var defaultHour = 8

        for (line in lines) {
            val lower = normalizeArabicForMatch(line)

            val matchedDay = dayKeywords.firstOrNull { (keys, _) ->
                keys.any { k -> matchesKeyword(lower, k) }
            }?.second
            if (matchedDay != null) {
                currentDay = matchedDay
                defaultHour = 8
            }

            val times = timeRegex.findAll(line).mapNotNull { match ->
                val rawHour = match.groupValues[1].toIntOrNull() ?: return@mapNotNull null
                if (rawHour !in 7..19) return@mapNotNull null
                val rawMin = if (match.groupValues[2].isNotEmpty()) {
                    match.groupValues[2].toIntOrNull()?.coerceIn(0, 59) ?: 0
                } else {
                    0
                }
                String.format(Locale.US, "%02d:%02d", rawHour, rawMin)
            }.toList()

            val matchedSubject = subjectKeywords.firstOrNull { (keys, _) ->
                keys.any { k -> matchesKeyword(lower, k) }
            }?.second

            if (matchedSubject != null) {
                val start = times.getOrNull(0) ?: String.format(Locale.US, "%02d:00", defaultHour)
                val startHour = start.substringBefore(":").toIntOrNull() ?: defaultHour
                val end = times.getOrNull(1) ?: String.format(Locale.US, "%02d:00", (startHour + 1).coerceAtMost(18))
                val endHour = end.substringBefore(":").toIntOrNull() ?: (startHour + 1)
                defaultHour = endHour.coerceIn(8, 17)

                result.add(
                    TimetableSlot(
                        id = UUID.randomUUID().toString(),
                        day = currentDay,
                        startTime = start,
                        endTime = end,
                        subjectName = matchedSubject
                    )
                )
            }
        }

        return result.sortedWith(compareBy({ it.day.index }, { it.startTime }))
    }
}
