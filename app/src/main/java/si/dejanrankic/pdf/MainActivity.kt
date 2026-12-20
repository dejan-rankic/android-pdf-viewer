package si.dejanrankic.pdf

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.provider.OpenableColumns
import androidx.core.view.WindowCompat
import android.widget.Button

import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import com.github.barteksc.pdfviewer.PDFView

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
        setContentView(R.layout.reader)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
        viewer = findViewById(R.id.viewer)
        status = findViewById(R.id.status)
        findViewById<Button>(R.id.openFile).setOnClickListener {
            picker.launch(arrayOf("application/pdf"))
        }
        findViewById<Button>(R.id.example).setOnClickListener { display(null) }
        findViewById<Button>(R.id.previous).setOnClickListener { viewer.jumpTo(page - 1, true) }
        findViewById<Button>(R.id.next).setOnClickListener { viewer.jumpTo(page + 1, true) }
        findViewById<Button>(R.id.plus).setOnClickListener { viewer.zoomWithAnimation((viewer.zoom * 1.5f).coerceAtMost(3f)) }
        findViewById<Button>(R.id.minus).setOnClickListener { viewer.zoomWithAnimation((viewer.zoom / 1.5f).coerceAtLeast(1f)) }
        display(savedInstanceState?.getString("uri")?.let(Uri::parse), savedInstanceState?.getInt("page") ?: 0)
    }

    private fun display(uri: Uri?, start: Int = 0) {
        document = uri
        page = start
        val message = findViewById<TextView>(R.id.message)
        fun controls(count: Int) {
            status.text = if (count > 0) "${page + 1} / $count" else "—"
            for ((id, enabled) in listOf(R.id.previous to (count > 0 && page > 0),
                R.id.next to (page + 1 < count), R.id.minus to (count > 0), R.id.plus to (count > 0))) {
                findViewById<Button>(id).apply {
                    isEnabled = enabled
                    alpha = if (enabled) 1f else 0.3f
                }
            }
        }
        controls(0)
        message.visibility = View.VISIBLE
        message.text = "Nalaganje …"
        findViewById<TextView>(R.id.titleFile).text = if (uri == null) "Slovenske Alpe.pdf" else {
            runCatching {
                contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                    ?.use { if (it.moveToFirst()) it.getString(0) else null }
            }.getOrNull() ?: "Dokument PDF"
        }
        viewer.recycle()
        val source = if (uri == null) viewer.fromBytes(example()) else viewer.fromUri(uri)
        source.defaultPage(start)
            .spacing(10)
            .enableSwipe(true)
            .enableDoubletap(true)
            .onPageChange { index, count ->
                page = index
                message.visibility = View.GONE
                controls(count)
            }
            .onError {
                controls(0)
                message.visibility = View.VISIBLE
                message.text = "PDF-ja ni mogoče odpreti.\nIzberite drugo datoteko ali primer."
            }
            .onPageError { index, _ -> android.widget.Toast.makeText(this, "Napaka na strani ${index + 1}.", android.widget.Toast.LENGTH_LONG).show() }
            .load()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("uri", document?.toString())
        outState.putInt("page", page)
        super.onSaveInstanceState(outState)
    }

}
