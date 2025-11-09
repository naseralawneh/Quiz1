package com.naserhalloum.userlistapp

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import com.naserhalloum.userlistapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val userList = ArrayList<User>()
    private lateinit var adapter: UserAdapter
    private val minSpinnerMs = 600L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = UserAdapter(userList)
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        binding.btnFetch.setOnClickListener { fetchUsers() }
    }

    private fun fetchUsers() {
        val url = "https://jsonplaceholder.typicode.com/users"
        val start = SystemClock.elapsedRealtime()
        binding.progressBar.visibility = View.VISIBLE
        binding.btnFetch.isEnabled = false

        val request = JsonArrayRequest(
            Request.Method.GET, url, null,
            { response ->
                userList.clear()
                for (i in 0 until response.length()) {
                    val obj = response.getJSONObject(i)
                    val name = obj.getString("name")
                    val email = obj.getString("email")
                    val phone = obj.getString("phone")
                    userList.add(User(name, email, phone))
                }
                adapter.notifyDataSetChanged()
                val elapsed = SystemClock.elapsedRealtime() - start
                val remaining = (minSpinnerMs - elapsed).coerceAtLeast(0)
                binding.progressBar.postDelayed({
                    binding.progressBar.visibility = View.GONE
                    binding.btnFetch.isEnabled = true
                }, remaining)
            },
            {
                val elapsed = SystemClock.elapsedRealtime() - start
                val remaining = (minSpinnerMs - elapsed).coerceAtLeast(0)
                binding.progressBar.postDelayed({
                    binding.progressBar.visibility = View.GONE
                    binding.btnFetch.isEnabled = true
                    Toast.makeText(this, "Failed to fetch data.", Toast.LENGTH_SHORT).show()
                }, remaining)
            }
        ).apply { setShouldCache(false) }

        Volley.newRequestQueue(this).add(request)
    }
}
