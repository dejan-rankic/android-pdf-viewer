package si.dejanrankic.pdf

import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import com.github.barteksc.pdfviewer.PDFView
import java.io.ByteArrayOutputStream

class MainActivity : ComponentActivity() {
    private lateinit var viewer: PDFView
    private lateinit var status: TextView
    private var document: Uri? = null
    private var page = 0

    private val picker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) display(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            fitsSystemWindows = true
            setBackgroundColor(Color.rgb(21, 43, 61))
        }
        val controls = LinearLayout(this).apply { gravity = Gravity.CENTER }
        controls.addView(Button(this).apply {
            text = "Odpri PDF"
            setOnClickListener { picker.launch(arrayOf("application/pdf")) }
        })
        controls.addView(Button(this).apply {
            text = "Primer"
            setOnClickListener { display(null) }
        })
        root.addView(controls)
        viewer = PDFView(this, null)
        root.addView(viewer, LinearLayout.LayoutParams(-1, 0, 1f))
        status = TextView(this).apply {
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(16, 24, 16, 24)
        }
        root.addView(status)
        setContentView(root)
        display(savedInstanceState?.getString("uri")?.let(Uri::parse), savedInstanceState?.getInt("page") ?: 0)
    }

    private fun display(uri: Uri?, start: Int = 0) {
        document = uri
        page = start
        status.text = "Nalaganje …"
        viewer.recycle()
        val source = if (uri == null) viewer.fromBytes(example()) else viewer.fromUri(uri)
        source.defaultPage(start)
            .spacing(10)
            .enableSwipe(true)
            .enableDoubletap(true)
            .onPageChange { index, count ->
                page = index
                status.text = "Stran ${index + 1} / $count"
            }
            .onError { status.text = "PDF-ja ni mogoče odpreti. Izberite drugo datoteko." }
            .onPageError { index, _ -> status.text = "Napaka na strani ${index + 1}." }
            .load()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("uri", document?.toString())
        outState.putInt("page", page)
        super.onSaveInstanceState(outState)
    }

    private fun example(): ByteArray {
        val pdf = PdfDocument()
        try {
            val tips = listOf(
                "Listanje" to "Povlecite navzgor za naslednjo stran.",
                "Povečava" to "Dvakrat se dotaknite besedila ali razmaknite prsta.",
                "Vaš dokument" to "Z gumbom Odpri PDF izberite datoteko iz naprave."
            )
            tips.forEachIndexed { index, (title, tip) ->
                val sheet = pdf.startPage(PdfDocument.PageInfo.Builder(480, 540, index + 1).create())
                val ink = Paint(Paint.ANTI_ALIAS_FLAG)
                with(sheet.canvas) {
                    ink.color = Color.rgb(0, 119, 111)
                    drawRect(36f, 44f, 100f, 50f, ink)
                    ink.textSize = 14f
                    drawText("ANDROID PDF VIEWER     /     0${index + 1}", 36f, 86f, ink)
                    ink.color = Color.rgb(21, 43, 61)
                    ink.textSize = 36f
                    drawText(title, 36f, 198f, ink)
                    ink.textSize = 16f
                    drawText(tip, 36f, 240f, ink)
                }
                pdf.finishPage(sheet)
            }
            return ByteArrayOutputStream().also { pdf.writeTo(it) }.toByteArray()
        } finally {
            pdf.close()
        }
    }
}
