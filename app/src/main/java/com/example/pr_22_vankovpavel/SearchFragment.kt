package com.example.pr_22_vankovpavel

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.room.Room
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class SearchFragment : Fragment(R.layout.fragment_search) {


    private val API_KEY = "ffb2cef4c46e4346904836041bc4eae9"

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etQuery = view.findViewById<EditText>(R.id.etQuery)
        val btnSearch = view.findViewById<Button>(R.id.btnSearch)
        val tvResult = view.findViewById<TextView>(R.id.tvApiResult)
        val btnSave = view.findViewById<Button>(R.id.btnSaveToRoom)
        val btnToRoom = view.findViewById<Button>(R.id.btnToRoom)

        var lastRecipeTitle = ""

        btnSearch.setOnClickListener {
            val query = etQuery.text.toString().trim()
            if (query.isEmpty()) {
                Toast.makeText(requireContext(), "Введите запрос (например: pasta)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val url = "https://api.spoonacular.com/recipes/complexSearch?query=$query&apiKey=$API_KEY&number=1"

            val queue = Volley.newRequestQueue(requireContext())
            val request = StringRequest(Request.Method.GET, url, { response ->
                Log.d("DEBUG_API", response)

                val json = JSONObject(response)
                val results = json.getJSONArray("results")
                if (results.length() > 0) {
                    lastRecipeTitle = results.getJSONObject(0).getString("title")
                    tvResult.text = "Найдено: $lastRecipeTitle"
                    btnSave.visibility = View.VISIBLE
                } else {
                    tvResult.text = "Ничего не найдено"
                    btnSave.visibility = View.GONE
                }
            }, {
                tvResult.text = "Ошибка сети"
                btnSave.visibility = View.GONE
            })

            queue.add(request)
        }

        btnSave.setOnClickListener {
            if (lastRecipeTitle.isBlank()) return@setOnClickListener

            val db = Room.databaseBuilder(requireContext(), AppDatabase::class.java, "recipe_db").build()
            Thread {
                db.recipeDao().insert(Recipe(title = lastRecipeTitle, summary = "Вкусно и полезно"))
                requireActivity().runOnUiThread {
                    Toast.makeText(requireContext(), "Сохранено в базу!", Toast.LENGTH_SHORT).show()
                }
            }.start()
        }

        btnToRoom.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.container, FavoritesFragment())
                .addToBackStack(null)
                .commit()
        }
    }
}
