package com.studentubaya.sppg_tenggilis

import android.Manifest
import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.provider.ContactsContract
import android.provider.MediaStore
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.studentubaya.sppg_tenggilis.databinding.ActivityEditTransactionBinding
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


class EditTransactionActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditTransactionBinding
    private lateinit var transaksi: Transaction
    private val kategoriPengeluaran = arrayOf("Makan dan Minum", "Transportasi", "Belanja", "Hiburan", "Tagihan & TopUp", "Investasi", "Lainnya")
    private val kategoriPemasukan = arrayOf("Uang Saku", "Gaji / Upah", "Beasiswa", "Penjualan", "Cashback", "Lainnya")
    private var kategoriTerpilih: ArrayList<String> = ArrayList()
    private var userID = 0

    private var friendPhone = ""
    private var receiptBase64 = ""

    companion object {
        const val REQ_PICK_CONTACT = 1
        const val REQ_CAMERA = 2
        const val REQ_CAMERA_PERMISSION = 3
        const val EXTRA_TRANSACTION = "TRANSACTION"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityEditTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        transaksi = intent.getSerializableExtra(EXTRA_TRANSACTION) as Transaction

        val shared = getSharedPreferences(packageName, Context.MODE_PRIVATE)
        userID = shared.getInt(LoginActivity.USER_ID, 0)

        binding.btnBack.setOnClickListener { finish() }

        binding.etTitle.setText(transaksi.title)
        binding.etAmount.setText(transaksi.amount.toLong().toString())
        binding.etDate.setText(transaksi.transaction_date)

        val isPengeluaran = transaksi.type == "Expense"
        if (isPengeluaran) binding.rbPengeluaran.isChecked =
            true else binding.rbPemasukan.isChecked = true
        showMode(isPengeluaran, transaksi.category)
        binding.cbSplit.isChecked = transaksi.is_split_bill == 1

        if (transaksi.is_split_bill==1){
            binding.layoutSplitDetail.visibility=View.VISIBLE
            binding.etSplitAmount.setText(transaksi.split_amount.toLong().toString())
            friendPhone = transaksi.friend_phone
            if(friendPhone.isNotEmpty()){
                showContact("Teman")
            }
        }
        binding.rgTipe.setOnCheckedChangeListener { _, id ->
            showMode(id == R.id.rbPengeluaran, null)
        }

        binding.etDate.setOnClickListener { showDatePicker() }
        binding.tilDate.setEndIconOnClickListener { showDatePicker() }
        binding.btnSave.setOnClickListener { save() }
        binding.btnCancel.setOnClickListener { finish() }
        binding.btnDelete.setOnClickListener { ConfirmDelete() }

        binding.cbSplit.setOnClickListener {
            if(binding.cbSplit.isChecked){
                binding.layoutSplitDetail.visibility = View.VISIBLE
            }
            else{
                binding.layoutSplitDetail.visibility=View.GONE
            }
        }
        binding.btnPickContact.setOnClickListener { pickContact() }
        binding.btnRemoveContact.setOnClickListener { clearContact() }

        val fotoLama = transaksi.receipt_photo
        if (!fotoLama.isNullOrEmpty()) {
            receiptBase64 = fotoLama
            try {
                val bytes = Base64.decode(fotoLama, Base64.DEFAULT)
                val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                if (bmp != null) {
                    binding.imgReceipt.setImageBitmap(bmp)
                    binding.txtReceiptName.text = "Struk tersimpan"
                    binding.txtReceiptInfo.text = "${bytes.size / 1024} KB Tersimpan di Server"
                    binding.layoutReceipt.visibility = View.VISIBLE
                }
            } catch (e: Exception) {
                Log.e("trx_receipt", "Gagal decode: ${e.message}")
            }
        }

        binding.btnTakePhoto.setOnClickListener { openCamera() }
        binding.btnRetake.setOnClickListener { openCamera() }
        binding.btnDeleteReceipt.setOnClickListener { clearReceipt() }
    }

    private fun showMode(isPengeluaran: Boolean, pilihan: String?) {
        val sumber = if (isPengeluaran) kategoriPengeluaran else kategoriPemasukan
        val daftar = ArrayList<String>()
        for (k in sumber) {
            daftar.add(k)
        }
        if (pilihan != null && !daftar.contains(pilihan)) {
            daftar.add(0, pilihan)
        }
        kategoriTerpilih = daftar

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, daftar)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spCategory.adapter = adapter
        if (pilihan != null) binding.spCategory.setSelection(daftar.indexOf(pilihan))

        binding.layoutKhusus.visibility = if (isPengeluaran) View.VISIBLE else View.GONE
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
        binding.txtReceiptInfo.text = "${bytes.size / 1024} KB Siap diunggah"
        binding.layoutReceipt.visibility = View.VISIBLE
    }

    private fun clearReceipt() {
        receiptBase64 = ""
        binding.layoutReceipt.visibility = View.GONE
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, y, m, d ->
                val picked = Calendar.getInstance()
                picked.set(y, m, d)
                val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                binding.etDate.setText(fmt.format(picked.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DATE)
        ).show()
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
        val url = "http://10.0.2.2/backend/update_transaction.php"
        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                Log.d("trx_api", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS") {
                    Toast.makeText(this, "Transaksi diperbarui", Toast.LENGTH_SHORT).show()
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
                "id" to transaksi.id.toString(),
                "user_id" to userID.toString(),
                "title" to judul,
                "category" to kategori,
                "type" to tipe,
                "amount" to nilai,
                "transaction_date" to tanggal,
                "is_recurring" to transaksi.is_recurring.toString(),
                "is_split_bill" to isSplit.toString(),
                "friend_phone" to phoneTeman,
                "split_amount" to splitAmount,
                "receipt_photo" to struk
            )
        }
        q.add(stringRequest)
    }

    private fun ConfirmDelete()
    {
        AlertDialog.Builder(this).setTitle("Hapus Transaksi")
            .setMessage("\"${transaksi.title}\" akan dihapus permanen.")
            .setPositiveButton("Hapus"){
                    _,_-> deleteTransaction()}
            .setNegativeButton("Batal", null)
            .show()
    }


    private fun deleteTransaction(){
        val q = Volley.newRequestQueue(this)
        val url = "http://10.0.2.2/backend/delete_transaction.php"

        val stringRequest = object : StringRequest(Request.Method.POST, url,
            Response.Listener<String> {
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS") {
                    Toast.makeText(this, "Transaksi dihapus", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener {
                Toast.makeText(this, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams() = hashMapOf(
                "id" to transaksi.id.toString(),
                "user_id" to userID.toString()
            )
        }
        q.add(stringRequest)
    }
}
