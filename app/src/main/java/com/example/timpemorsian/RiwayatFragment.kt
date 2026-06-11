package com.example.timpemorsian

import android.app.DatePickerDialog
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.timpemorsian.R
import com.example.timpemorsian.adapter.OmprengAdapter
import com.example.timpemorsian.adapter.SisaMakananAdapter
import com.example.timpemorsian.api.ApiClient
import com.example.timpemorsian.model.ApiResponse
import com.example.timpemorsian.model.DeletePemorsianOmprengRequest
import com.example.timpemorsian.model.DeletePemorsianSisaRequest
import com.example.timpemorsian.model.GetPemorsianOmprengRequest
import com.example.timpemorsian.model.GetPemorsianSisaRequest
import com.example.timpemorsian.model.PemorsianOmprengItem
import com.example.timpemorsian.model.PemorsianOmprengResponse
import com.example.timpemorsian.model.PemorsianSisaItem
import com.example.timpemorsian.model.PemorsianSisaResponse
import com.example.timpemorsian.utils.LoadingDialog
import com.google.android.material.button.MaterialButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Calendar
import android.content.Intent
import com.example.timpemorsian.EditOmprengActivity
import com.example.timpemorsian.EditSisaMakananActivity
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.core.content.FileProvider
import com.example.timpemorsian.model.PemorsianExportRequest
import com.example.timpemorsian.model.PemorsianExportResponse
import com.itextpdf.io.image.ImageDataFactory
import com.itextpdf.kernel.colors.ColorConstants
import com.itextpdf.kernel.geom.PageSize
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.borders.SolidBorder
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Image
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.properties.HorizontalAlignment
import com.itextpdf.layout.properties.TextAlignment
import com.itextpdf.layout.properties.UnitValue
import java.io.ByteArrayOutputStream
import java.io.File

class RiwayatFragment : Fragment() {

    private lateinit var loading: LoadingDialog

    private lateinit var cardTanggal: CardView
    private lateinit var txtTanggal: TextView
    private lateinit var txtSummary: TextView

    private lateinit var btnOmpreng: MaterialButton
    private lateinit var btnSisa: MaterialButton
    private lateinit var btnExportPdf: MaterialButton

    private lateinit var rvRiwayat: RecyclerView

    private var selectedDate = ""
    private var currentMode = "ompreng"

    private val listOmpreng = ArrayList<PemorsianOmprengItem>()
    private val listSisa = ArrayList<PemorsianSisaItem>()

    private lateinit var omprengAdapter: OmprengAdapter
    private lateinit var sisaAdapter: SisaMakananAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_riwayat,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        loading = LoadingDialog(requireContext())

        initView(view)
        setupDefaultDate()
        setupRecycler()
        setupAdapter()
        setupListener()
        setupSwipeDelete()

        updateMode()
        loadData()
    }

    private fun initView(view: View) {
        cardTanggal = view.findViewById(R.id.cardTanggal)
        txtTanggal = view.findViewById(R.id.txtTanggal)
        txtSummary = view.findViewById(R.id.txtSummary)

        btnOmpreng = view.findViewById(R.id.btnOmpreng)
        btnSisa = view.findViewById(R.id.btnSisa)
        btnExportPdf = view.findViewById(R.id.btnExportPdf)

        rvRiwayat = view.findViewById(R.id.rvRiwayat)
    }

    private fun setupDefaultDate() {
        selectedDate = getTodayDate()
        txtTanggal.text = selectedDate
    }

    private fun setupRecycler() {
        rvRiwayat.layoutManager = LinearLayoutManager(requireContext())
        rvRiwayat.setHasFixedSize(true)
    }

    private fun setupAdapter() {
        omprengAdapter = OmprengAdapter(listOmpreng) { item ->
            val intent = Intent(
                requireContext(),
                EditOmprengActivity::class.java
            )

            intent.putExtra("id", item.id)
            intent.putExtra("tanggal", item.tanggal)
            intent.putExtra("rute", item.rute)
            intent.putExtra("qtyOmprengKecil", item.qtyOmprengKecil)
            intent.putExtra("qtyOmprengBesar", item.qtyOmprengBesar)
            intent.putExtra("waktuPemorsian", item.waktuPemorsian)
            intent.putExtra("namaPetugas", item.namaPetugas)
            intent.putExtra("fotoUrl", item.fotoUrl)

            startActivity(intent)
        }

        sisaAdapter = SisaMakananAdapter(listSisa) { item ->
            val intent = Intent(
                requireContext(),
                EditSisaMakananActivity::class.java
            )

            intent.putExtra("id", item.id)
            intent.putExtra("tanggal", item.tanggal)
            intent.putExtra("rute", item.rute)
            intent.putExtra("waktuCekSisa", item.waktuCekSisa)
            intent.putExtra("jenisMakanan", item.jenisMakanan)
            intent.putExtra("beratSisaKg", item.beratSisaKg)
            intent.putExtra("keterangan", item.keterangan)
            intent.putExtra("namaPetugas", item.namaPetugas)
            intent.putExtra("fotoUrl", item.fotoUrl)

            startActivity(intent)
        }
    }

    private fun setupListener() {
        cardTanggal.setOnClickListener {
            showDatePicker()
        }

        btnOmpreng.setOnClickListener {
            currentMode = "ompreng"
            updateMode()
            loadData()
        }

        btnSisa.setOnClickListener {
            currentMode = "sisa"
            updateMode()
            loadData()
        }
        btnExportPdf.setOnClickListener {
            exportPdf()
        }
    }

    private fun updateMode() {
        if (currentMode == "ompreng") {
            btnOmpreng.backgroundTintList =
                ContextCompat.getColorStateList(
                    requireContext(),
                    R.color.primary_green
                )

            btnSisa.backgroundTintList =
                ContextCompat.getColorStateList(
                    requireContext(),
                    android.R.color.darker_gray
                )

            rvRiwayat.adapter = omprengAdapter

        } else {
            btnSisa.backgroundTintList =
                ContextCompat.getColorStateList(
                    requireContext(),
                    R.color.primary_green
                )

            btnOmpreng.backgroundTintList =
                ContextCompat.getColorStateList(
                    requireContext(),
                    android.R.color.darker_gray
                )

            rvRiwayat.adapter = sisaAdapter
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()

        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                val bulan = String.format("%02d", month + 1)
                val hari = String.format("%02d", dayOfMonth)

                selectedDate = "$year-$bulan-$hari"
                txtTanggal.text = selectedDate

                loadData()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun loadData() {
        if (currentMode == "ompreng") {
            loadOmpreng()
        } else {
            loadSisa()
        }
    }

    private fun loadOmpreng() {
        loading.show()

        val request = GetPemorsianOmprengRequest(
            tanggal = selectedDate
        )

        ApiClient.instance
            .getPemorsianOmpreng(request)
            .enqueue(object : Callback<PemorsianOmprengResponse> {

                override fun onResponse(
                    call: Call<PemorsianOmprengResponse>,
                    response: Response<PemorsianOmprengResponse>
                ) {
                    loading.dismiss()

                    val body = response.body()

                    if (response.isSuccessful && body?.success == true) {
                        listOmpreng.clear()
                        listOmpreng.addAll(body.data ?: emptyList())

                        omprengAdapter.notifyDataSetChanged()
                        updateSummaryOmpreng()
                    } else {
                        listOmpreng.clear()
                        omprengAdapter.notifyDataSetChanged()
                        txtSummary.text = "Total Ompreng: 0"
                        toast(body?.message ?: "Gagal memuat ompreng")
                    }
                }

                override fun onFailure(
                    call: Call<PemorsianOmprengResponse>,
                    t: Throwable
                ) {
                    loading.dismiss()
                    toast(t.message ?: "Gagal memuat ompreng")
                }
            })
    }

    private fun loadSisa() {
        loading.show()

        val request = GetPemorsianSisaRequest(
            tanggal = selectedDate
        )

        ApiClient.instance
            .getPemorsianSisa(request)
            .enqueue(object : Callback<PemorsianSisaResponse> {

                override fun onResponse(
                    call: Call<PemorsianSisaResponse>,
                    response: Response<PemorsianSisaResponse>
                ) {
                    loading.dismiss()

                    val body = response.body()

                    if (response.isSuccessful && body?.success == true) {
                        listSisa.clear()
                        listSisa.addAll(body.data ?: emptyList())

                        sisaAdapter.notifyDataSetChanged()
                        updateSummarySisa()
                    } else {
                        listSisa.clear()
                        sisaAdapter.notifyDataSetChanged()
                        txtSummary.text = "Total Sisa: 0 Kg"
                        toast(body?.message ?: "Gagal memuat sisa makanan")
                    }
                }

                override fun onFailure(
                    call: Call<PemorsianSisaResponse>,
                    t: Throwable
                ) {
                    loading.dismiss()
                    toast(t.message ?: "Gagal memuat sisa makanan")
                }
            })
    }

    private fun updateSummaryOmpreng() {
        var totalKecil = 0
        var totalBesar = 0

        for (item in listOmpreng) {
            totalKecil += item.qtyOmprengKecil.toIntSafe()
            totalBesar += item.qtyOmprengBesar.toIntSafe()
        }

        txtSummary.text =
            "Kecil: $totalKecil | Besar: $totalBesar | Total: ${totalKecil + totalBesar}"
    }

    private fun updateSummarySisa() {
        var totalBerat = 0.0

        for (item in listSisa) {
            totalBerat += item.beratSisaKg.toDoubleSafe()
        }

        txtSummary.text =
            "Total Sisa Makanan: $totalBerat Kg"
    }

    private fun setupSwipeDelete() {
        val swipeHandler =
            object : ItemTouchHelper.SimpleCallback(
                0,
                ItemTouchHelper.LEFT
            ) {
                private val deleteIcon =
                    ContextCompat.getDrawable(
                        requireContext(),
                        R.drawable.ic_delete
                    )

                private val background =
                    ColorDrawable(Color.RED)

                override fun onMove(
                    recyclerView: RecyclerView,
                    viewHolder: RecyclerView.ViewHolder,
                    target: RecyclerView.ViewHolder
                ): Boolean {
                    return false
                }

                override fun onSwiped(
                    viewHolder: RecyclerView.ViewHolder,
                    direction: Int
                ) {
                    val position = viewHolder.bindingAdapterPosition

                    if (position == RecyclerView.NO_POSITION) {
                        return
                    }

                    if (currentMode == "ompreng") {
                        val item = listOmpreng[position]

                        AlertDialog.Builder(requireContext())
                            .setTitle("Hapus Ompreng")
                            .setMessage("Yakin ingin menghapus data ${item.rute}?")
                            .setPositiveButton("Hapus") { _, _ ->
                                deleteOmpreng(item.id ?: "")
                            }
                            .setNegativeButton("Batal") { _, _ ->
                                omprengAdapter.notifyItemChanged(position)
                            }
                            .setCancelable(false)
                            .show()

                    } else {
                        val item = listSisa[position]

                        AlertDialog.Builder(requireContext())
                            .setTitle("Hapus Sisa Makanan")
                            .setMessage("Yakin ingin menghapus data ${item.jenisMakanan}?")
                            .setPositiveButton("Hapus") { _, _ ->
                                deleteSisa(item.id ?: "")
                            }
                            .setNegativeButton("Batal") { _, _ ->
                                sisaAdapter.notifyItemChanged(position)
                            }
                            .setCancelable(false)
                            .show()
                    }
                }

                override fun onChildDraw(
                    c: Canvas,
                    recyclerView: RecyclerView,
                    viewHolder: RecyclerView.ViewHolder,
                    dX: Float,
                    dY: Float,
                    actionState: Int,
                    isCurrentlyActive: Boolean
                ) {
                    val itemView = viewHolder.itemView
                    val icon = deleteIcon ?: return

                    background.setBounds(
                        itemView.right + dX.toInt(),
                        itemView.top,
                        itemView.right,
                        itemView.bottom
                    )

                    background.draw(c)

                    val iconMargin =
                        (itemView.height - icon.intrinsicHeight) / 2

                    val iconTop =
                        itemView.top +
                                (itemView.height - icon.intrinsicHeight) / 2

                    val iconLeft =
                        itemView.right -
                                iconMargin -
                                icon.intrinsicWidth

                    val iconRight =
                        itemView.right - iconMargin

                    val iconBottom =
                        iconTop + icon.intrinsicHeight

                    icon.setBounds(
                        iconLeft,
                        iconTop,
                        iconRight,
                        iconBottom
                    )

                    icon.draw(c)

                    super.onChildDraw(
                        c,
                        recyclerView,
                        viewHolder,
                        dX,
                        dY,
                        actionState,
                        isCurrentlyActive
                    )
                }
            }

        ItemTouchHelper(swipeHandler)
            .attachToRecyclerView(rvRiwayat)
    }

    private fun deleteOmpreng(id: String) {
        if (id.isEmpty()) {
            toast("ID ompreng tidak valid")
            loadOmpreng()
            return
        }

        loading.show()

        val request = DeletePemorsianOmprengRequest(
            tanggal = selectedDate,
            id = id
        )

        ApiClient.instance
            .deletePemorsianOmpreng(request)
            .enqueue(object : Callback<ApiResponse> {

                override fun onResponse(
                    call: Call<ApiResponse>,
                    response: Response<ApiResponse>
                ) {
                    loading.dismiss()

                    val body = response.body()

                    if (response.isSuccessful && body?.success == true) {
                        toast(body.message)
                    } else {
                        toast(body?.message ?: "Gagal hapus ompreng")
                    }

                    loadOmpreng()
                }

                override fun onFailure(
                    call: Call<ApiResponse>,
                    t: Throwable
                ) {
                    loading.dismiss()
                    toast(t.message ?: "Gagal hapus ompreng")
                    loadOmpreng()
                }
            })
    }

    private fun deleteSisa(id: String) {
        if (id.isEmpty()) {
            toast("ID sisa makanan tidak valid")
            loadSisa()
            return
        }

        loading.show()

        val request = DeletePemorsianSisaRequest(
            tanggal = selectedDate,
            id = id
        )

        ApiClient.instance
            .deletePemorsianSisa(request)
            .enqueue(object : Callback<ApiResponse> {

                override fun onResponse(
                    call: Call<ApiResponse>,
                    response: Response<ApiResponse>
                ) {
                    loading.dismiss()

                    val body = response.body()

                    if (response.isSuccessful && body?.success == true) {
                        toast(body.message)
                    } else {
                        toast(body?.message ?: "Gagal hapus sisa makanan")
                    }

                    loadSisa()
                }

                override fun onFailure(
                    call: Call<ApiResponse>,
                    t: Throwable
                ) {
                    loading.dismiss()
                    toast(t.message ?: "Gagal hapus sisa makanan")
                    loadSisa()
                }
            })
    }

    private fun exportPdf() {
        loading.show()

        val request = PemorsianExportRequest(
            tanggal = selectedDate
        )

        ApiClient.instance
            .getPemorsianExport(request)
            .enqueue(object : Callback<PemorsianExportResponse> {

                override fun onResponse(
                    call: Call<PemorsianExportResponse>,
                    response: Response<PemorsianExportResponse>
                ) {
                    loading.dismiss()

                    val body = response.body()

                    if (response.isSuccessful && body?.success == true) {
                        val data = body.data

                        val ompreng = data?.ompreng ?: emptyList()
                        val sisa = data?.sisa ?: emptyList()

                        if (ompreng.isEmpty() && sisa.isEmpty()) {
                            toast("Data tanggal ini kosong")
                            return
                        }

                        generatePdfPemorsian(
                            tanggal = selectedDate,
                            omprengList = ompreng,
                            sisaList = sisa
                        )

                    } else {
                        toast(body?.message ?: "Gagal mengambil data export")
                    }
                }

                override fun onFailure(
                    call: Call<PemorsianExportResponse>,
                    t: Throwable
                ) {
                    loading.dismiss()
                    toast(t.message ?: "Gagal export PDF")
                }
            })
    }

    private fun generatePdfPemorsian(
        tanggal: String,
        omprengList: List<PemorsianOmprengItem>,
        sisaList: List<PemorsianSisaItem>
    ) {
        try {
            val file = File(
                requireContext().cacheDir,
                "Form_Pengawasan_Pengemasan_$tanggal.pdf"
            )

            val writer = PdfWriter(file)
            val pdfDocument = PdfDocument(writer)
            val document = Document(
                pdfDocument,
                PageSize.A4.rotate()
            )

            document.setMargins(20f, 20f, 20f, 20f)

            addHeaderPdf(document)
            addTanggalPdf(document, tanggal)
            addTablePemorsian(document, omprengList, sisaList)
            addSignaturePdf(document)

            document.close()

            sharePdf(file)

        } catch (e: Exception) {
            toast(e.message ?: "Gagal membuat PDF")
        }
    }

    private fun addHeaderPdf(document: Document) {
        val headerTable = Table(
            UnitValue.createPercentArray(
                floatArrayOf(1.2f, 4f, 2f)
            )
        ).useAllAvailableWidth()

        val logoCell = Cell(3, 1)
            .setTextAlignment(TextAlignment.CENTER)
            .setVerticalAlignment(
                com.itextpdf.layout.properties.VerticalAlignment.MIDDLE
            )

        try {
            val originalBitmap = BitmapFactory.decodeResource(
                resources,
                R.drawable.logo_bgn
            )

            val scaledBitmap = Bitmap.createScaledBitmap(
                originalBitmap,
                100,
                100,
                true
            )

            val stream = ByteArrayOutputStream()

            scaledBitmap.compress(
                Bitmap.CompressFormat.PNG,
                70,
                stream
            )

            val logoImage = Image(
                ImageDataFactory.create(
                    stream.toByteArray()
                )
            )
                .setWidth(60f)
                .setHorizontalAlignment(
                    HorizontalAlignment.CENTER
                )

            logoCell.add(logoImage)

        } catch (e: Exception) {
            logoCell.add(
                Paragraph("LOGO")
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER)
            )
        }

        headerTable.addCell(logoCell)

        headerTable.addCell(
            Cell()
                .add(
                    Paragraph("SPPG SLEMAN GAMPING NOGOTIRTO")
                        .setBold()
                        .setFontSize(11f)
                        .setTextAlignment(TextAlignment.CENTER)
                )
        )

        headerTable.addCell(
            Cell()
                .add(
                    Paragraph("No. Dokumen : FR/PN/01")
                        .setFontSize(9f)
                )
        )

        headerTable.addCell(
            Cell()
                .add(
                    Paragraph("FORM")
                        .setBold()
                        .setFontSize(11f)
                        .setTextAlignment(TextAlignment.CENTER)
                )
        )

        headerTable.addCell(
            Cell()
                .add(
                    Paragraph("Revisi : 00")
                        .setFontSize(9f)
                )
        )

        headerTable.addCell(
            Cell()
                .add(
                    Paragraph("FORM PENGAWASAN PENGEMASAN")
                        .setBold()
                        .setFontSize(12f)
                        .setTextAlignment(TextAlignment.CENTER)
                )
        )

        headerTable.addCell(
            Cell()
                .add(
                    Paragraph("Tanggal Berlaku : 01 November 2025")
                        .setFontSize(9f)
                )
        )

        document.add(headerTable)
    }
    private fun addTanggalPdf(
        document: Document,
        tanggal: String
    ) {
        document.add(
            Paragraph("Tanggal : $tanggal")
                .setMarginTop(12f)
                .setMarginBottom(8f)
                .setFontSize(10f)
                .setBold()
        )
    }

    private fun addTablePemorsian(
        document: Document,
        omprengList: List<PemorsianOmprengItem>,
        sisaList: List<PemorsianSisaItem>
    ) {
        val table = Table(
            UnitValue.createPercentArray(
                floatArrayOf(
                    0.7f,
                    1.2f,
                    1.1f,
                    1.1f,
                    1.6f,
                    2.2f,
                    1.4f,
                    2.2f
                )
            )
        ).useAllAvailableWidth()

        table.addHeaderCell(headerCell("No", 2, 1))
        table.addHeaderCell(headerCell("Rute", 2, 1))
        table.addHeaderCell(headerCell("Qty Ompreng", 1, 2))
        table.addHeaderCell(headerCell("Waktu Pemorsian", 2, 1))
        table.addHeaderCell(headerCell("Sisa Makanan di Pemorsian", 1, 2))
        table.addHeaderCell(headerCell("Keterangan", 2, 1))

        table.addHeaderCell(headerCell("Kecil"))
        table.addHeaderCell(headerCell("Besar"))
        table.addHeaderCell(headerCell("Menu Makanan"))
        table.addHeaderCell(headerCell("Berat (kg)"))

        val maxRows = maxOf(
            omprengList.size,
            sisaList.size
        )

        for (i in 0 until maxRows) {
            val ompreng = omprengList.getOrNull(i)
            val sisa = sisaList.getOrNull(i)

            table.addCell(bodyCell((i + 1).toString()))

            table.addCell(
                bodyCell(
                    ompreng?.rute ?: ""
                )
            )

            table.addCell(
                bodyCell(
                    ompreng?.qtyOmprengKecil ?: ""
                )
            )

            table.addCell(
                bodyCell(
                    ompreng?.qtyOmprengBesar ?: ""
                )
            )

            table.addCell(
                bodyCell(
                    ompreng?.waktuPemorsian ?: ""
                )
            )

            table.addCell(
                bodyCell(
                    sisa?.jenisMakanan ?: ""
                )
            )

            table.addCell(
                bodyCell(
                    sisa?.beratSisaKg ?: ""
                )
            )

            table.addCell(
                bodyCell(
                    sisa?.keterangan ?: ""
                )
            )
        }

        document.add(table)
    }

    private fun headerCell(
        text: String,
        rowspan: Int = 1,
        colspan: Int = 1
    ): Cell {
        return Cell(rowspan, colspan)
            .add(
                Paragraph(text)
                    .setBold()
                    .setFontSize(8f)
                    .setTextAlignment(TextAlignment.CENTER)
            )
            .setBackgroundColor(ColorConstants.LIGHT_GRAY)
            .setTextAlignment(TextAlignment.CENTER)
            .setVerticalAlignment(
                com.itextpdf.layout.properties.VerticalAlignment.MIDDLE
            )
            .setBorder(SolidBorder(0.7f))
    }

    private fun bodyCell(text: String): Cell {
        return Cell()
            .add(
                Paragraph(text)
                    .setFontSize(8f)
                    .setTextAlignment(TextAlignment.CENTER)
            )
            .setTextAlignment(TextAlignment.CENTER)
            .setVerticalAlignment(
                com.itextpdf.layout.properties.VerticalAlignment.MIDDLE
            )
            .setBorder(SolidBorder(0.5f))
    }

    private fun addSignaturePdf(document: Document) {
        document.add(
            Paragraph("\n")
        )

        val signatureTable = Table(
            UnitValue.createPercentArray(
                floatArrayOf(1f, 1f)
            )
        ).useAllAvailableWidth()

        signatureTable.addCell(
            Cell()
                .add(
                    Paragraph(
                        "Koordinator Pemorsian,\n\n\n\n" +
                                "Yani Sofiatiningrum"
                    )
                        .setFontSize(10f)
                        .setTextAlignment(TextAlignment.CENTER)
                )
                .setBorder(null)
        )

        signatureTable.addCell(
            Cell()
                .add(
                    Paragraph(
                        "Diverifikasi Oleh,\n\n\n\n" +
                                "Mulyadi\n" +
                                "Asisten Lapangan"
                    )
                        .setFontSize(10f)
                        .setTextAlignment(TextAlignment.CENTER)
                )
                .setBorder(null)
        )

        document.add(signatureTable)
    }

    private fun sharePdf(file: File) {
        val uri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.provider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        startActivity(
            Intent.createChooser(
                intent,
                "Bagikan PDF"
            )
        )
    }

    private fun getTodayDate(): String {
        val calendar = Calendar.getInstance()

        val year = calendar.get(Calendar.YEAR)
        val month = String.format("%02d", calendar.get(Calendar.MONTH) + 1)
        val day = String.format("%02d", calendar.get(Calendar.DAY_OF_MONTH))

        return "$year-$month-$day"
    }

    private fun String?.toIntSafe(): Int {
        return this?.toIntOrNull() ?: 0
    }

    private fun String?.toDoubleSafe(): Double {
        return this?.replace(",", ".")?.toDoubleOrNull() ?: 0.0
    }

    private fun toast(message: String) {
        Toast.makeText(
            requireContext(),
            message,
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onResume() {
        super.onResume()
        if (::rvRiwayat.isInitialized) {
            loadData()
        }
    }
}