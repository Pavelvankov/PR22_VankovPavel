package com.example.pr_22_vankovpavel

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.fragment.app.Fragment
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class AuthFragment : Fragment(R.layout.fragment_auth) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val etLogin = view.findViewById<EditText>(R.id.etLogin)
        val btn = view.findViewById<Button>(R.id.btnLogin)

        val prefs = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val gson = Gson()


        val savedUserJson = prefs.getString("current_user", null)

        if (savedUserJson != null) {

            btn.text = "ВОЙТИ"
            Toast.makeText(context, "Введите ваш логин для входа", Toast.LENGTH_SHORT).show()
        } else {
            btn.text = "ЗАРЕГИСТРИРОВАТЬСЯ"
        }

        btn.setOnClickListener {
            val inputLogin = etLogin.text.toString()

            if (inputLogin.isEmpty()) {
                Toast.makeText(context, "Введите имя!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (savedUserJson == null) {

                val newUser = mapOf("name" to inputLogin)
                val json = gson.toJson(newUser)
                prefs.edit().putString("current_user", json).apply()

                Toast.makeText(context, "Логин сохранен", Toast.LENGTH_SHORT).show()


                parentFragmentManager.beginTransaction().replace(R.id.container, AuthFragment()).commit()
            } else {

                val type = object : TypeToken<Map<String, String>>() {}.type
                val savedUser: Map<String, String> = gson.fromJson(savedUserJson, type)
                val savedName = savedUser["name"]

                if (inputLogin == savedName) {
                    Toast.makeText(context, "Вход выполнен!", Toast.LENGTH_SHORT).show()
                    parentFragmentManager.beginTransaction()
                        .replace(R.id.container, SearchFragment()).commit()
                } else {
                    Toast.makeText(context, "Неверный логин! Вспомните, что вводили в первый раз.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}