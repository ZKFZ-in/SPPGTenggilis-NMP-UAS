package com.studentubaya.sppg_tenggilis

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.studentubaya.sppg_tenggilis.databinding.ActivityMainBinding

class   MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    val fragments: ArrayList<Fragment> = ArrayList()
    val titles = arrayOf("Home", "Transactions", "Budgets", "Goals", "Profile")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // enable edge to edge biarin saja yh ges hehehe
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        // Jadiin toolbar jadi actionbar
        setSupportActionBar(binding.toolbar)

        val sharedFile = packageName
        val shared: SharedPreferences = getSharedPreferences(sharedFile, Context.MODE_PRIVATE)
        val fullName = shared.getString(LoginActivity.FULL_NAME, "User")

        supportActionBar?.title = "Halo, $fullName!"
        supportActionBar?.subtitle = "Kelola keuanganmu hari ini"

        // Masukin fragment
        fragments.add(HomeFragment())
        fragments.add(TransactionsFragment())
        fragments.add(BudgetsFragment())
        fragments.add(GoalsFragment())
        fragments.add(ProfileFragment())

        // Pasang adapter ke viewpager
        binding.viewPager.adapter = MyAdapter(this, fragments)

        // Syncronize tampilan sama navigation bar
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.bottomNav.selectedItemId = binding.bottomNav.menu.getItem(position).itemId
            }
        })

        // Syncronize navbar sama tampilan
        binding.bottomNav.setOnItemSelectedListener {
            binding.viewPager.currentItem = when(it.itemId) {
                R.id.itemHome -> 0
                R.id.itemTransactions -> 1
                R.id.itemBudgets -> 2
                R.id.itemGoals -> 3
                R.id.itemProfile -> 4
                else -> 0
            }
            true
        }
    }

    // Nampilin menu titik 3
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.toolbar_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.itemLogout -> {
                val shared: SharedPreferences = getSharedPreferences(packageName, Context.MODE_PRIVATE)
                val editor = shared.edit()
                editor.clear()
                editor.apply()

                Toast.makeText(this, "Berhasil logout :D", Toast.LENGTH_SHORT).show()

                val intent = Intent(this, LoginActivity::class.java)
                startActivity(intent)
                finish()
            }
        }
        return true
    }
}