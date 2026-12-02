package com.studentubaya.sppg_tenggilis

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.studentubaya.sppg_tenggilis.databinding.FragmentGoalsBinding
import org.json.JSONObject

class GoalsFragment : Fragment() {
    private lateinit var binding: FragmentGoalsBinding
    private lateinit var goalAdapter: GoalAdapter
    private var userId: Int = 0
    private var goals: ArrayList<Goal> = ArrayList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentGoalsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val shared: SharedPreferences = requireActivity()
            .getSharedPreferences(requireActivity().packageName, Context.MODE_PRIVATE)
        userId = shared.getInt(LoginActivity.USER_ID, 0)

        goalAdapter = GoalAdapter(goals, this)
        binding.rvGoals.layoutManager = LinearLayoutManager(requireContext())
        binding.rvGoals.setHasFixedSize(true)
        binding.rvGoals.adapter = goalAdapter

        binding.fabAddGoal.setOnClickListener {
            val intent = Intent(requireContext(), GoalFormActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        if (userId != 0) {
            loadGoals()
        }
    }

    fun loadGoals() {
        val q = Volley.newRequestQueue(requireContext())
        val url = "http://10.0.2.2/backend/get_goals.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                if (activity != null) {
                    Log.d("goals_api", response)
                    try {
                        val obj = JSONObject(response)
                        goals.clear()
                        if (obj.getString("result") == "SUCCESS") {
                            val data = obj.getJSONArray("data")
                            val sType = object : TypeToken<ArrayList<Goal>>() {}.type
                            val parsed = Gson().fromJson(data.toString(), sType) as ArrayList<Goal>
                            goals.addAll(parsed)
                        }
                        updateSummary()
                        updateList()
                    } catch (e: Exception) {
                        Log.e("goals_api", "JSON Error: ${e.message}")
                        Toast.makeText(activity, "Format respons server tidak valid", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            Response.ErrorListener { error ->
                if (activity != null) {
                    Log.e("goals_api", "Error: ${error.message}")
                    Toast.makeText(activity, "Gagal memuat target tabungan", Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["user_id"] = userId.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    private fun updateSummary() {
        var totalSaved = 0.0
        var totalTarget = 0.0
        for (g in goals) {
            totalSaved += g.current_amount
            totalTarget += g.target_amount
        }

        var percent = 0
        if (totalTarget > 0) {
            percent = ((totalSaved / totalTarget) * 100).toInt()
        }

        var progressValue = percent
        if (progressValue < 0) {
            progressValue = 0
        } else if (progressValue > 100) {
            progressValue = 100
        }

        binding.txtTotalSaved.text = rupiah(totalSaved)
        binding.txtTotalTarget.text = "Dari total target: ${rupiah(totalTarget)}"
        binding.txtGoalOverallPercent.text = "$percent% tercapai"
        binding.progressTotalGoal.progress = progressValue
    }

    private fun updateList() {
        goalAdapter.notifyDataSetChanged()
        if (goals.isEmpty()) {
            binding.txtEmptyGoal.visibility = View.VISIBLE
        } else {
            binding.txtEmptyGoal.visibility = View.GONE
        }
    }
}