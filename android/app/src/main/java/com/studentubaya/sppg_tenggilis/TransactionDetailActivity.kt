package com.studentubaya.sppg_tenggilis

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.studentubaya.sppg_tenggilis.databinding.ActivityTransactionDetailBinding
import org.json.JSONObject

class TransactionDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTransactionDetailBinding
    private lateinit var  transaksi: Transaction
    private var userId: Int = 0
    private var isFirstLoad: Boolean = true

    companion object {
        const val EXTRA_TRANSACTION = "TRANSACTION"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityTransactionDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val extra = intent.getSerializableExtra(EXTRA_TRANSACTION) as? Transaction
        if (extra == null) {
            Toast.makeText(this, "Data transaksi tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        transaksi = extra

        val shared = getSharedPreferences(packageName, Context.MODE_PRIVATE)
        userId = shared.getInt(LoginActivity.USER_ID, 0)

        binding.btnBack.setOnClickListener { finish() }
        binding.btnTagihWa.setOnClickListener { tagihViaWhatsApp() }

        binding.btnEdit.setOnClickListener {
            val intent = Intent(this, EditTransactionActivity::class.java)
            intent.putExtra(EditTransactionActivity.EXTRA_TRANSACTION, transaksi)
            startActivity(intent)
        }

        binding.btnDelete.setOnClickListener { confirmDelete() }

        bindData(transaksi)
    }

    override fun onResume() {
        super.onResume()
        if (isFirstLoad) {
            isFirstLoad = false
        } else if (userId != 0) {
            refreshTransaction()
        }
    }

    private fun bindData(t: Transaction) {
        val green = Color.parseColor("#15803D")
        val red = Color.parseColor("#DC2626")
        val isIncome = t.type == "Income"

        binding.txtTitle.text = t.title
        binding.txtCategory.text = t.category
        binding.txtDate.text = t.transaction_date

        if(isIncome) {
            binding.txtTypeBadge.text = "Pemasukan"
            binding.txtTypeBadge.setTextColor(green)
            binding.txtTypeBadge.setBackgroundColor(Color.parseColor("#DCFCE7"))
            binding.txtAmount.text = "+" + rupiah(t.amount)
            binding.txtAmount.setTextColor(green)
        } else {
            binding.txtTypeBadge.text = "Pengeluaran"
            binding.txtTypeBadge.setTextColor(red)
            binding.txtTypeBadge.setBackgroundColor(Color.parseColor("#FEE2E2"))
            binding.txtAmount.text = "-" + rupiah(t.amount)
            binding.txtAmount.setTextColor(red)
        }

        // Splitbill + tombol tagih via WA
        if(t.is_split_bill == 1) {
            binding.cardSplitBill.visibility = View.VISIBLE
            binding.txtFriendPhone.text =
                if (t.friend_phone.isNotEmpty()) "+${t.friend_phone}" else "-"
            binding.txtSplitAmount.text = rupiah(t.split_amount)
        } else {
            binding.cardSplitBill.visibility = View.GONE
        }

        // Preview foto struk yang pake base64
        val foto = t.receipt_photo
        if (!foto.isNullOrEmpty()) {
            try {
                val bytes = Base64.decode(foto, Base64.DEFAULT)
                val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                if(bmp != null) {
                    binding.imgReceiptDetail.setImageBitmap(bmp)
                    binding.cardReceipt.visibility = View.VISIBLE
                } else {
                    binding.cardReceipt.visibility = View.GONE
                }
            } catch (e: Exception) {
                Log.e("trx_detail", "Gagal decode struk: ${e.message}")
                binding.cardReceipt.visibility = View.GONE
            }
        } else {
            binding.cardReceipt.visibility = View.GONE
        }
    }

    private fun tagihViaWhatsApp() {
        var phone = ""
        for (ch in transaksi.friend_phone) {
            if (ch >= '0' && ch <= '9') {
                phone += ch
            }
        }
        if (phone.startsWith("0")) {
            phone = "62" + phone.substring(1)
        }

        if (phone.isEmpty()) {
            Toast.makeText(this, "Nomor WhatsApp teman tidak tersedia", Toast.LENGTH_SHORT).show()
            return
        }

        val pesan = "Halo, jangan lupa ada patungan ${transaksi.title} " +
                "(${transaksi.transaction_date}) kemarin. " +
                "Bagianmu ${rupiah(transaksi.split_amount)} ya. Makasih banyak!"

        val sendIntent = Intent(Intent.ACTION_VIEW)
        sendIntent.data = Uri.parse(
            "https://api.whatsapp.com/send?phone=" + phone + "&text=" + pesan
        )
        val shareIntent = Intent.createChooser(sendIntent, "Tagih via WhatsApp")
        startActivity(shareIntent)
    }

    private fun refreshTransaction() {
        val q = Volley.newRequestQueue(this)
        val url = "http://10.0.2.2/backend/get_transaction.php?id=$userId"

        val stringRequest = StringRequest(
            Request.Method.GET, url,
            Response.Listener<String> { response ->
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "SUCCESS") {
                        val sType = object : TypeToken<List<Transaction>>() {}.type
                        val list: List<Transaction> =
                            Gson().fromJson(obj.getJSONArray("data").toString(), sType)
                        var updated: Transaction? = null
                        for (item in list) {
                            if (item.id == transaksi.id) {
                                updated = item
                                break
                            }
                        }
                        if (updated != null) {
                            transaksi = updated
                            bindData(transaksi)
                        } else {
                            // Transaksi sudah dihapus dari halaman Edit
                            finish()
                        }
                    } else {
                        finish()
                    }
                } catch (e: Exception) {
                    Log.e("trx_detail", "JSON Error: ${e.message}")
                }
            },
            Response.ErrorListener {
                Log.e("trx_detail", "Gagal refresh detail")
            }
        )
        q.add(stringRequest)
    }

    private fun confirmDelete() {
        AlertDialog.Builder(this)
            .setTitle("Hapus Transaksi")
            .setMessage("\"${transaksi.title}\" akan dihapus.")
            .setPositiveButton("Hapus") { _, _ -> deleteTransaction() }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteTransaction() {
        val q = Volley.newRequestQueue(this)
        val url = "http://10.0.2.2/backend/delete_transaction.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> { response ->
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "SUCCESS") {
                        Toast.makeText(this, "Transaksi dihapus", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Format respon server tidak valid", Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener {
                Toast.makeText(this, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams() = hashMapOf(
                "id" to transaksi.id.toString(),
                "user_id" to userId.toString()
            )
        }
        q.add(stringRequest)
    }
}