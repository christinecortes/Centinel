package com.example.centinel.viewmodel

import android.content.ContentValues
import android.content.Context
import android.os.Environment
import android.provider.MediaStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.centinel.data.local.view.TransactionDetailsView
import com.example.centinel.data.repository.interfaces.AuthRepository
import com.example.centinel.data.repository.interfaces.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import com.example.centinel.data.export.TransactionExportJson
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import java.io.OutputStream
import android.graphics.Color
import android.graphics.BitmapFactory
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.core.content.res.ResourcesCompat
import com.example.centinel.R

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val userId: String
        get() = authRepository.getCurrentUserId()
            ?: error("User not logged in")

    // CSV + JSON
    private val csvJsonDateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val csvJsonTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

    // PDF
    private val pdfDateFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy")
    private val pdfTimeFormatter = DateTimeFormatter.ofPattern("h:mm a")
    private val jsonFormatter = Json {
        prettyPrint = true
    }

    fun exportTransactionsCsv(
        context: Context,
        start: LocalDate,
        end: LocalDate
    ) {

        viewModelScope.launch {

            val transactions =
                transactionRepository.getTransactionsForExport(
                    userId,
                    start,
                    end
                )

            val csv = buildCsv(transactions)

            val filename = buildFileName(start, end)

            saveFile(context, filename, "text/csv", csv)
        }
    }

    private fun buildCsv(
        transactions: List<TransactionDetailsView>
    ): String {

        val header =
            "Date,Time,Name,Type,Wallet,Target Wallet,Category,Amount,Transfer Fee,Note\n"

        val rows = transactions.joinToString("\n") { t ->

            listOf(
                escape(t.dateTime.toLocalDate().format(csvJsonDateFormatter)),
                escape(t.dateTime.toLocalTime().format(csvJsonTimeFormatter)),
                escape(t.transactionName),
                t.transactionType.name,
                escape(t.walletName),
                escape(t.targetWalletName ?: ""),
                escape(t.categoryName ?: ""),
                t.amount,
                t.transferFee ?: "",
                escape(t.note ?: "")
            ).joinToString(",")
        }

        return header + rows
    }

    private fun escape(value: String): String {
        return "\"${value.replace("\"", "\"\"")}\""
    }

    private fun buildFileName(
        start: LocalDate,
        end: LocalDate
    ): String {

        return "Centinel_Transactions_${start}_to_${end}.csv"
    }

    private fun saveFile(
        context: Context,
        filename: String,
        mimeType: String,
        content: String
    ) {

        val resolver = context.contentResolver

        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            put(
                MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_DOWNLOADS
            )
        }

        val uri = resolver.insert(
            MediaStore.Downloads.EXTERNAL_CONTENT_URI,
            values
        ) ?: return

        resolver.openOutputStream(uri)?.use {
            it.write(content.toByteArray())
        }
    }

    private fun buildJson(
        transactions: List<TransactionDetailsView>
    ): String {

        val exportList = transactions.map { t ->

            TransactionExportJson(
                date = t.dateTime.toLocalDate().format(csvJsonDateFormatter),
                time = t.dateTime.toLocalTime().format(csvJsonTimeFormatter),

                name = t.transactionName,
                type = t.transactionType.name,

                wallet = t.walletName,
                targetWallet = t.targetWalletName,

                category = t.categoryName,

                amount = t.amount.toPlainString(),
                transferFee = t.transferFee?.toPlainString(),

                note = t.note
            )
        }

        return jsonFormatter.encodeToString(exportList)
    }

    fun exportTransactionsJson(
        context: Context,
        start: LocalDate,
        end: LocalDate
    ) {

        viewModelScope.launch {

            val transactions =
                transactionRepository.getTransactionsForExport(
                    userId,
                    start,
                    end
                )

            val json = buildJson(transactions)

            val filename =
                "Centinel_Transactions_${start}_to_${end}.json"

            saveFile(
                context,
                filename,
                "application/json",
                json
            )
        }
    }

    private fun buildPdf(
        context: Context,
        transactions: List<TransactionDetailsView>,
        outputStream: OutputStream
    ) {

        val dateRange =
            if (transactions.isNotEmpty()) {
                val startDate = transactions.first().dateTime.toLocalDate().format(pdfDateFormatter)
                val endDate = transactions.last().dateTime.toLocalDate().format(pdfDateFormatter)
                "$startDate to $endDate"
            } else {
                "No transactions"
            }

        val document = PdfDocument()

        val pageWidth = 1200
        val pageHeight = 850

        val marginLeft = 40f
        val marginRight = 40f
        val marginTop = 70f
        val marginBottom = 25f

        val usableWidth = pageWidth - marginLeft - marginRight

        val rowHeight = 36f

        val titlePaint = Paint().apply {
            textSize = 42f
            isFakeBoldText = true
            typeface = ResourcesCompat.getFont(context, R.font.plusjakartasans_medium)
        }

        val headerPaint = Paint().apply {
            textSize = 18f
            isFakeBoldText = true
        }

        val textPaint = Paint().apply {
            textSize = 16f
        }

        val pageNumberPaint = Paint().apply {
            textSize = 14f
            color = Color.DKGRAY
        }

        val rowPaint = Paint()

        val headers = listOf(
            "Date","Time","Name","Type","Wallet",
            "To Wallet","Category","Amount","Transfer Fee"
        )

        val columnRatios = listOf(
            0.11f, // Date
            0.09f, // Time
            0.12f, // Name
            0.10f, // Type
            0.11f, // Wallet
            0.11f, // To Wallet
            0.13f, // Category
            0.12f, // Amount
            0.11f  // Transfer Fee
        )

        val columnWidths = columnRatios.map { it * usableWidth }

        val tableWidth = columnWidths.sum()
        val startX = marginLeft

        var pageNumber = 1

        var pageInfo =
            PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()

        var page = document.startPage(pageInfo)
        var canvas = page.canvas

        val logoBitmap = BitmapFactory.decodeResource(
            context.resources,
            R.drawable.centinel_icon
        )

        val logo = Bitmap.createScaledBitmap(logoBitmap, 80, 80, true)

        var y = drawPageHeader(canvas, logo, titlePaint, marginLeft, marginTop)

        y = drawTableHeader(
            canvas,
            headers,
            columnWidths,
            headerPaint,
            rowPaint,
            startX,
            y
        )

        transactions.forEachIndexed { index, t ->

            if (y + rowHeight > pageHeight - marginBottom - 30) {

                drawFooter(
                    canvas,
                    pageWidth,
                    pageHeight,
                    pageNumber,
                    pageNumberPaint,
                    dateRange,
                    marginLeft
                )

                document.finishPage(page)

                pageNumber++

                pageInfo =
                    PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()

                page = document.startPage(pageInfo)
                canvas = page.canvas

                y = drawPageHeader(canvas, logo, titlePaint, marginLeft, marginTop)

                y = drawTableHeader(
                    canvas,
                    headers,
                    columnWidths,
                    headerPaint,
                    rowPaint,
                    startX,
                    y
                )
            }

            rowPaint.color =
                if (index % 2 == 0)
                    Color.rgb(245,245,245)
                else
                    Color.WHITE

            canvas.drawRect(
                startX,
                y - 24,
                startX + tableWidth,
                y + 10,
                rowPaint
            )

            var x = startX

            val values = listOf(
                t.dateTime.toLocalDate().format(pdfDateFormatter),
                t.dateTime.toLocalTime().format(pdfTimeFormatter),
                t.transactionName,
                t.transactionType.name,
                t.walletName,
                t.targetWalletName ?: "",
                t.categoryName ?: "",
                t.amount.toPlainString(),
                t.transferFee?.toPlainString() ?: ""
            )

            values.forEachIndexed { i, value ->

                canvas.drawText(
                    value,
                    x + 6,
                    y,
                    textPaint
                )

                x += columnWidths[i]
            }

            y += rowHeight
        }

        drawFooter(
            canvas,
            pageWidth,
            pageHeight,
            pageNumber,
            pageNumberPaint,
            dateRange,
            marginLeft
        )

        document.finishPage(page)
        document.writeTo(outputStream)
        document.close()
    }

    private fun drawPageHeader(
        canvas: Canvas,
        logo: Bitmap,
        titlePaint: Paint,
        marginLeft: Float,
        marginTop: Float
    ): Float {

        val logoX = marginLeft
        val logoY = marginTop

        canvas.drawBitmap(
            logo,
            logoX,
            logoY,
            null
        )

        canvas.drawText(
            "Centinel Transaction Record",
            logoX + 100f,
            logoY + 50f,
            titlePaint
        )

        return logoY + 120
    }

    private fun drawTableHeader(
        canvas: Canvas,
        headers: List<String>,
        columnWidths: List<Float>,
        headerPaint: Paint,
        rowPaint: Paint,
        startX: Float,
        y: Float
    ): Float {

        rowPaint.color = Color.LTGRAY

        canvas.drawRect(
            startX,
            y - 24,
            startX + columnWidths.sum(),
            y + 10,
            rowPaint
        )

        var x = startX

        headers.forEachIndexed { i, header ->

            canvas.drawText(
                header,
                x + 6,
                y,
                headerPaint
            )

            x += columnWidths[i]
        }

        return y + 36f
    }

    private fun drawFooter(
        canvas: Canvas,
        pageWidth: Int,
        pageHeight: Int,
        pageNumber: Int,
        paint: Paint,
        dateRange: String,
        marginLeft: Float
    ){

        canvas.drawText(
            dateRange,
            marginLeft,
            pageHeight - 40f,
            paint
        )

        canvas.drawText(
            "Page $pageNumber",
            pageWidth - 80f,
            pageHeight - 40f,
            paint
        )
    }

    fun exportTransactionsPdf(
        context: Context,
        start: LocalDate,
        end: LocalDate
    ) {

        viewModelScope.launch {

            val transactions =
                transactionRepository.getTransactionsForExport(
                    userId,
                    start,
                    end
                )

            val filename =
                "Centinel_Transactions_${start}_to_${end}.pdf"

            val resolver = context.contentResolver

            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_DOWNLOADS
                )
            }

            val uri = resolver.insert(
                MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                values
            ) ?: return@launch

            resolver.openOutputStream(uri)?.use { stream ->
                buildPdf(context, transactions, stream)
            }
        }
    }
}