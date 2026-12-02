package com.studentubaya.sppg_tenggilis

import android.Manifest
import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.ContactsContract
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.toolbox.Volley
import com.studentubaya.sppg_tenggilis.databinding.ActivityAddTransactionBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import org.json.JSONObject
import android.graphics.Bitmap
import android.provider.MediaStore
import android.util.Base64
import java.io.ByteArrayOutputStream

class AddTransactionActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddTransactionBinding
    private val kategoriPengeluaran = arrayOf("Makan dan Minum", "Transportasi", "Belanja", "Hiburan", "Tagihan & TopUp", "Investasi", "Lainnya")
    private val kategoriPemasukan = arrayOf("Uang Saku", "Gaji / Upah", "Beasiswa", "Penjualan", "Cashback", "Lainnya")
    private var kategoriTerpilih = kategoriPengeluaran
    private var userID = 0
    private var friendPhone = ""
    private var receiptBase64 = ""

    companion object {
        const val REQ_PICK_CONTACT = 1
        const val REQ_CAMERA = 2
        const val REQ_CAMERA_PERMISSION = 3
        const val EXTRA_AUTO_SPLIT = "AUTO_SPLIT"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAddTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val shared: SharedPreferences = getSharedPreferences(packageName, Context.MODE_PRIVATE)
        userID = shared.getInt(LoginActivity.USER_ID,0)

        binding.btnBack.setOnClickListener{finish()}

        val storageFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        binding.etDate.setText(storageFormat.format(Calendar.getInstance().time))

        binding.etDate.setOnClickListener { showDatePicker() }
        binding.tilDate.setEndIconOnClickListener { showDatePicker() }

        binding.rgTipe.setOnCheckedChangeListener { _, id ->
            showMode(id == R.id.rbPengeluaran)
        }
        showMode(true)

        binding.btnSave.setOnClickListener { save() }

        binding.cbSplit.setOnClickListener {
            binding.layoutSplitDetail.visibility =
                if (binding.cbSplit.isChecked) View.VISIBLE else View.GONE
        }

        if (intent.getBooleanExtra(EXTRA_AUTO_SPLIT, false)) {
            binding.cbSplit.isChecked = true
            binding.layoutSplitDetail.visibility = View.VISIBLE
        }

        binding.btnPickContact.setOnClickListener { pickContact() }
        binding.btnRemoveContact.setOnClickListener { clearContact() }

        binding.btnTakePhoto.setOnClickListener { openCamera() }
        binding.btnRetake.setOnClickListener { openCamera() }
        binding.btnDeleteReceipt.setOnClickListener { clearReceipt() }
    }

    private fun showMode(isExpense: Boolean) {
        kategoriTerpilih = if (isExpense) kategoriPengeluaran else kategoriPemasukan

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, kategoriTerpilih)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spCategory.adapter = adapter

        binding.layoutKhusus.visibility = if (isExpense) View.VISIBLE else View.GONE
    }

    private fun pickContact() {
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE
        startActivityForResult(intent, REQ_PICK_CONTACT)
    }

    private fun openCamera()
    {
        if(ContextCompat.checkSelfPermission(this,Manifest.permission.CAMERA)== PackageManager
                .PERMISSION_GRANTED){
            launchCamera()
        }
        else{
            ActivityCompat.requestPermissions(
                this, arrayOf(Manifest.permission.CAMERA), REQ_CAMERA_PERMISSION)
        }
    }

    private fun launchCamera(){
        try{
            startActivityForResult(Intent(MediaStore.ACTION_IMAGE_CAPTURE), REQ_CAMERA)
        }
        catch(e: Exception){
            Toast.makeText(this, "Aplikasi kamera tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQ_CAMERA_PERMISSION) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                launchCamera()
            } else {
                Toast.makeText(this, "Izin kamera ditolak, foto struk tidak bisa diambil", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == RESULT_OK) {
            if (requestCode == REQ_PICK_CONTACT) {
                val contactUri = data?.data
                if (contactUri != null) {
                    val projection = arrayOf(
                        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                        ContactsContract.CommonDataKinds.Phone.NUMBER
                    )
                    val cursor = contentResolver.query(contactUri, projection, null, null, null)
                    if (cursor != null && cursor.moveToFirst()) {
                        val nama = cursor.getString(0) ?: "Teman"
                        val hp = cursor.getString(1) ?: ""
                        friendPhone = normalisasiNomer(hp)
                        showContact(nama)
                        cursor.close()
                    }
                }
            } else if (requestCode == REQ_CAMERA) {
                val extras = data?.extras
                val bmp = extras?.get("data") as? Bitmap
                if (bmp != null) {
                    showReceipt(bmp)
                }
            }
        }
    }

    private fun normalisasiNomer(raw:String): String{
        var digit=""
        raw.forEach {
                ch -> if(ch>='0' && ch <= '9'){
            digit += ch
        }
        }
        if (digit.length > 0 && digit[0] == '0') {
            var tanpaNol = ""
            for (i in 1 until digit.length) {
                tanpaNol += digit[i]
            }
            digit = "62" + tanpaNol
        }
        return digit
    }
    private fun clearReceipt() {
        receiptBase64 = ""
        binding.layoutReceipt.visibility = View.GONE
    }
    private fun bitmapToJpeg(bmp: Bitmap): ByteArray {
        val out = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.JPEG, 80, out)
        return out.toByteArray()
    }

    private fun showContact(name: String) {
        val parts = name.trim().split(" ")
        var initials = ""
        for (p in parts) {
            if (p.isNotEmpty() && initials.length < 2) {
                initials += p.substring(0, 1).uppercase()
            }
        }
        binding.txtInitials.text = initials
        binding.txtContactName.text = name
        binding.txtContactPhone.text = "+$friendPhone"
        binding.layoutContact.visibility = View.VISIBLE
    }

    private fun clearContact() {
        friendPhone = ""
        binding.layoutContact.visibility = View.GONE
    }

    private fun showReceipt(bmp: Bitmap) {
        val bytes = bitmapToJpeg(bmp)
        receiptBase64 = Base64.encodeToString(bytes, Base64.NO_WRAP)

        val waktu = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Calendar.getInstance().time)
        binding.imgReceipt.setImageBitmap(bmp)
        binding.txtReceiptName.text = "struk_$waktu.jpg"
        binding.txtReceiptInfo.text = "${bytes.size / 1024} KB • Siap diunggah"
        binding.layoutReceipt.visibility = View.VISIBLE
    }

    private fun showDatePicker(){
        val calendar: Calendar =  Calendar.getInstance()
        val tahun:Int= calendar.get(Calendar.YEAR)
        val bulan:Int = calendar.get(Calendar.MONTH)
        val tanggal:Int = calendar.get(Calendar.DATE)

        val datePickerDialog = DatePickerDialog(this,
            {_, tahunTerpilih, bulanTerpilih, tanggalTerpilih->
                val selectedDate = Calendar.getInstance()
                selectedDate.set(tahunTerpilih, bulanTerpilih, tanggalTerpilih)
                val storageFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                binding.etDate.setText(storageFormat.format(selectedDate.time))
            },tahun,bulan,tanggal)
        datePickerDialog.show()
    }
    private fun save() {
        val judul = binding.etTitle.text.toString()
        val nilai = binding.etAmount.text.toString()

        if (judul.isEmpty() || nilai.isEmpty()) {
            Toast.makeText(this, "Judul dan nominal wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        val kategori = kategoriTerpilih[binding.spCategory.selectedItemPosition]
        val tipe = if (binding.rbPengeluaran.isChecked) "Expense" else "Income"
        val tanggal = binding.etDate.text.toString()

        val isSplit = if (tipe == "Expense" && binding.cbSplit.isChecked) 1 else 0
        var splitAmount = binding.etSplitAmount.text.toString()
        var phoneTeman = friendPhone
        if (isSplit == 1) {
            if (friendPhone.isEmpty()) {
                Toast.makeText(this, "Pilih kontak teman dulu", Toast.LENGTH_SHORT).show()
                return
            }
            if (splitAmount.isEmpty()) {
                Toast.makeText(this, "Isi nominal patungan", Toast.LENGTH_SHORT).show()
                return
            }
        } else {
            splitAmount = "0"
            phoneTeman = ""
        }
        val struk = if (tipe == "Expense") receiptBase64 else ""

        val q = Volley.newRequestQueue(this)
        val url = "http://10.0.2.2/backend/add_transaction.php"
        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                Log.d("trx_api", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS") {
                    Toast.makeText(this, "Transaksi disimpan", Toast.LENGTH_SHORT).show()
                    finish() // balik ke riwayat, daftar ter-refresh lewat onResume()
                } else {
                    Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener {
                Log.e("trx_api", it.message.toString())
                Toast.makeText(this, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams() = hashMapOf(
                "user_id" to userID.toString(),
                "title" to judul,
                "category" to kategori,
                "type" to tipe,
                "amount" to nilai,
                "transaction_date" to tanggal,
                "is_recurring" to "0",
                "is_split_bill" to isSplit.toString(),
                "friend_phone" to phoneTeman,
                "split_amount" to splitAmount,
                "receipt_photo" to struk
            )
        }
        q.add(stringRequest)
    }
}