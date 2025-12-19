package com.example.pr_22_vankovpavel

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.room.Room

class FavoritesFragment : Fragment(R.layout.fragment_favorites) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvList = view.findViewById<TextView>(R.id.tvDbList)
        val btnClear = view.findViewById<Button>(R.id.btnClear)
        val db = Room.databaseBuilder(requireContext(), AppDatabase::class.java, "recipe_db").build()

        Thread {
            val recipes = db.recipeDao().getAll()
            val sb = StringBuilder()
            recipes.forEach { sb.append("${it.id}. ${it.title}\n") }
            requireActivity().runOnUiThread {
                tvList.text = if (sb.isEmpty()) "База пуста" else sb.toString()
            }
        }.start()

        btnClear.setOnClickListener {
            Thread {
                db.recipeDao().deleteAll()
                requireActivity().runOnUiThread {
                    tvList.text = "База очищена"
                }
            }.start()
        }
    }
}
