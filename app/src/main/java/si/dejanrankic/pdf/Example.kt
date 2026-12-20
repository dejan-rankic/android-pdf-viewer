package si.dejanrankic.pdf

import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import java.io.ByteArrayOutputStream
import kotlin.random.Random

internal fun example(): ByteArray {
    val pdf = PdfDocument()
    try {
        val peaks = listOf("Triglav" to "2.864 m", "Škrlatica" to "2.740 m", "Mangart" to "2.679 m")
        val tips = listOf("Za naslednjo stran povlecite navzgor.",
            "Za povečavo dvakrat tapnite stran.", "Za svoj dokument izberite Odpri PDF.")
        peaks.forEachIndexed { i, (name, height) ->
            val sheet = pdf.startPage(PdfDocument.PageInfo.Builder(480, 660, i + 1).create())
            val ink = Paint(Paint.ANTI_ALIAS_FLAG)
            val canvas = sheet.canvas
            fun color(hex: String) { ink.color = Color.parseColor("#$hex") }
            fun label(text: String, x: Float, y: Float, size: Float, serif: Boolean = false) {
                ink.typeface = if (serif) Typeface.SERIF else Typeface.DEFAULT_BOLD
                ink.textSize = size
                canvas.drawText(text, x, y, ink)
            }
            canvas.drawColor(Color.rgb(250, 248, 239))
            color("17483F")
            label("S L O V E N S K E   A L P E", 34f, 50f, 13f)
            label("0${i + 1}   /   03", 380f, 50f, 13f)
            canvas.drawRect(34f, 70f, 446f, 71f, ink)
            label(name, 30f, 157f, 74f, true)
            label("JULIJSKE ALPE     •     $height", 36f, 193f, 15f)
            color(listOf("EFA654", "E98261", "F2C765")[i])
            canvas.drawCircle(358f - i * 105, 285f, 54f, ink)
            val random = Random(i)
            val ridges = listOf(
                listOf(350, 302, 342, 290, 319, 353, 301, 332, 286),
                listOf(370, 340, 310, 242, 324, 348, 384, 350, 323),
                listOf(372, 398, 382, 417, 394, 380, 363, 385, 365),
                listOf(404, 431, 455, 478, 471, 435, 422, 414, 397),
                listOf(492, 483, 468, 489, 503, 480, 462, 446, 428)
            )
            ridges.forEachIndexed { layer, points ->
                color(listOf("C1D8CD", "81ADA4", "44877E", "23645C", "103E39")[layer])
                val path = Path()
                path.moveTo(0f, 545f)
                for (x in 0 until 480) {
                    val j = x / 60
                    val y = points[j] + (points[j + 1] - points[j]) * (x % 60) / 60f
                    val top = y - random.nextFloat() * (if (layer >= 3) 14 else 5)
                    path.lineTo(x.toFloat(), top)
                }
                path.lineTo(480f, 545f)
                path.close()
                canvas.drawPath(path, ink)
            }
            label("NAMIG ZA BRANJE", 34f, 587f, 13f)
            label(tips[i], 34f, 622f, 20f, true)
            pdf.finishPage(sheet)
        }
        return ByteArrayOutputStream().also { pdf.writeTo(it) }.toByteArray()
    } finally {
        pdf.close()
    }
}
