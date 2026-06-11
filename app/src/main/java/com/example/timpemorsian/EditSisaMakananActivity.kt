package com.example.timpemorsian

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.bumptech.glide.Glide
import com.example.timpemorsian.api.ApiClient
import com.example.timpemorsian.model.ApiResponse
import com.example.timpemorsian.model.UpdatePemorsianSisaRequest
import com.example.timpemorsian.utils.LoadingDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Calendar

class EditSisaMakananActivity : AppCompatActivity() {

    private lateinit var loading: LoadingDialog

    private lateinit var edtTanggal: TextInputEditText
    private lateinit var edtRute: AutoCompleteTextView
    private lateinit var edtWaktu: TextInputEditText
    private lateinit var edtJenisMakanan: AutoCompleteTextView
    private lateinit var edtBerat: TextInputEditText
    private lateinit var edtKeterangan: TextInputEditText
    private lateinit var edtNamaPetugas: TextInputEditText

    private lateinit var imgPreview: ImageView
    private lateinit var btnKamera: MaterialButton
    private lateinit var btnGaleri: MaterialButton
    private lateinit var btnSimpan: MaterialButton

    private var id = ""
    private var fotoBase64 = ""
    private var fotoName = ""

    private var cameraImageUri: Uri? = null

    private val requestCameraPermission =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                openCamera()
            } else {
                toast("Izin kamera ditolak")
            }
        }

    private val cameraLauncher =
        registerForActivityResult(
            ActivityResultContracts.TakePicture()
        ) { success ->
            if (success && cameraImageUri != null) {
                imgPreview.setImageURI(cameraImageUri)
                convertImageToBase64(cameraImageUri!!)
            }
        }

    private val galleryLauncher =
        registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->
            if (uri != null) {
                imgPreview.setImageURI(uri)
                convertImageToBase64(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.fragment_sisa_makanan)

        loading = LoadingDialog(this)

        initView()
        setupDropdown()
        getIntentData()
        setupListener()
    }

    private fun initView() {
        edtTanggal = findViewById(R.id.edtTanggal)
        edtRute = findViewById(R.id.edtRute)
        edtWaktu = findViewById(R.id.edtWaktu)
        edtJenisMakanan = findViewById(R.id.edtJenisMakanan)
        edtBerat = findViewById(R.id.edtBerat)
        edtKeterangan = findViewById(R.id.edtKeterangan)
        edtNamaPetugas = findViewById(R.id.edtNamaPetugas)

        imgPreview = findViewById(R.id.imgPreview)
        btnKamera = findViewById(R.id.btnKamera)
        btnGaleri = findViewById(R.id.btnGaleri)
        btnSimpan = findViewById(R.id.btnSimpan)

        btnSimpan.text = "Update Sisa Makanan"
    }

    private fun setupDropdown() {
        val daftarRute = listOf(
            "Rute 1",
            "Rute 2",
            "Rute 3",
            "Rute 4",
            "Rute 5"
        )

        val adapterRute = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            daftarRute
        )

        edtRute.setAdapter(adapterRute)
        edtRute.setOnClickListener {
            edtRute.showDropDown()
        }

        val daftarJenis = listOf(
            "Nasi",
            "Lauk",
            "Sayur",
            "Buah",
            "Susu",
            "Snack",
            "Lainnya"
        )

        val adapterJenis = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            daftarJenis
        )

        edtJenisMakanan.setAdapter(adapterJenis)
        edtJenisMakanan.setOnClickListener {
            edtJenisMakanan.showDropDown()
        }
    }

    private fun getIntentData() {
        id = intent.getStringExtra("id") ?: ""

        edtTanggal.setText(intent.getStringExtra("tanggal") ?: "")
        edtRute.setText(intent.getStringExtra("rute") ?: "")
        edtWaktu.setText(intent.getStringExtra("waktuCekSisa") ?: "")
        edtJenisMakanan.setText(intent.getStringExtra("jenisMakanan") ?: "")
        edtBerat.setText(intent.getStringExtra("beratSisaKg") ?: "")
        edtKeterangan.setText(intent.getStringExtra("keterangan") ?: "")
        edtNamaPetugas.setText(intent.getStringExtra("namaPetugas") ?: "")

        val fotoUrl = intent.getStringExtra("fotoUrl") ?: ""

        if (fotoUrl.isNotEmpty()) {
            Glide.with(this)
                .load(fotoUrl)
                .placeholder(R.drawable.ic_food)
                .error(R.drawable.ic_food)
                .into(imgPreview)
        }
    }

    private fun setupListener() {
        edtTanggal.setOnClickListener {
            showDatePicker()
        }

        edtWaktu.setOnClickListener {
            showTimePicker()
        }

        btnKamera.setOnClickListener {
            checkCameraPermission()
        }

        btnGaleri.setOnClickListener {
            galleryLauncher.launch("image/*")
        }

        btnSimpan.setOnClickListener {
            updateSisaMakanan()
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()

        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val bulan = String.format("%02d", month + 1)
                val hari = String.format("%02d", dayOfMonth)
                edtTanggal.setText("$year-$bulan-$hari")
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker() {
        val calendar = Calendar.getInstance()

        TimePickerDialog(
            this,
            { _, hourOfDay, minute ->
                val jam = String.format("%02d", hourOfDay)
                val menit = String.format("%02d", minute)
                edtWaktu.setText("$jam:$menit")
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        ).show()
    }

    private fun checkCameraPermission() {
        val permission = Manifest.permission.CAMERA

        if (
            ContextCompat.checkSelfPermission(
                this,
                permission
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            openCamera()
        } else {
            requestCameraPermission.launch(permission)
        }
    }

    private fun openCamera() {
        val file = File(
            cacheDir,
            "edit_sisa_${System.currentTimeMillis()}.jpg"
        )

        val uri = FileProvider.getUriForFile(
            this,
            "$packageName.provider",
            file
        )

        cameraImageUri = uri

        cameraLauncher.launch(uri)
    }

    private fun convertImageToBase64(uri: Uri) {
        try {
            val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(
                    contentResolver,
                    uri
                )
                ImageDecoder.decodeBitmap(source)
            } else {
                MediaStore.Images.Media.getBitmap(
                    contentResolver,
                    uri
                )
            }

            val resizedBitmap = resizeBitmap(bitmap, 900)

            val outputStream = ByteArrayOutputStream()

            resizedBitmap.compress(
                Bitmap.CompressFormat.JPEG,
                70,
                outputStream
            )

            val bytes = outputStream.toByteArray()

            fotoBase64 = Base64.encodeToString(
                bytes,
                Base64.NO_WRAP
            )

            fotoName = "edit_sisa_${System.currentTimeMillis()}.jpg"

        } catch (e: Exception) {
            toast(e.message ?: "Gagal memproses foto")
        }
    }

    private fun resizeBitmap(
        bitmap: Bitmap,
        maxSize: Int
    ): Bitmap {
        val width = bitmap.width
        val height = bitmap.height

        if (width <= maxSize && height <= maxSize) {
            return bitmap
        }

        val ratio = width.toFloat() / height.toFloat()

        val newWidth: Int
        val newHeight: Int

        if (ratio > 1) {
            newWidth = maxSize
            newHeight = (maxSize / ratio).toInt()
        } else {
            newHeight = maxSize
            newWidth = (maxSize * ratio).toInt()
        }

        return Bitmap.createScaledBitmap(
            bitmap,
            newWidth,
            newHeight,
            true
        )
    }

    private fun updateSisaMakanan() {
        val tanggal = edtTanggal.text.toString().trim()
        val rute = ""
        val waktu = edtWaktu.text.toString().trim()
        val jenis = edtJenisMakanan.text.toString().trim()
        val berat = edtBerat.text.toString().trim()
        val keterangan = edtKeterangan.text.toString().trim()
        val petugas = edtNamaPetugas.text.toString().trim()

        if (id.isEmpty()) {
            toast("ID data tidak valid")
            return
        }

        if (tanggal.isEmpty()) {
            toast("Tanggal wajib diisi")
            return
        }

        if (waktu.isEmpty()) {
            toast("Waktu cek wajib diisi")
            return
        }

        if (jenis.isEmpty()) {
            toast("Jenis makanan wajib diisi")
            return
        }

        if (berat.isEmpty()) {
            toast("Berat wajib diisi")
            return
        }

        val request = UpdatePemorsianSisaRequest(
            id = id,
            tanggal = tanggal,
            rute = rute,
            waktuCekSisa = waktu,
            jenisMakanan = jenis,
            beratSisaKg = berat,
            keterangan = keterangan,
            namaPetugas = petugas,
            fotoBase64 = fotoBase64,
            fotoName = fotoName
        )

        loading.show()

        ApiClient.instance
            .updatePemorsianSisa(request)
            .enqueue(object : Callback<ApiResponse> {

                override fun onResponse(
                    call: Call<ApiResponse>,
                    response: Response<ApiResponse>
                ) {
                    loading.dismiss()

                    val body = response.body()

                    if (response.isSuccessful && body?.success == true) {
                        toast(body.message)
                        finish()
                    } else {
                        toast(body?.message ?: "Gagal update sisa makanan")
                    }
                }

                override fun onFailure(
                    call: Call<ApiResponse>,
                    t: Throwable
                ) {
                    loading.dismiss()
                    toast(t.message ?: "Gagal update sisa makanan")
                }
            })
    }

    private fun toast(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}