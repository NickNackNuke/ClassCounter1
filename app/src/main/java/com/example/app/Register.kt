package com.classcounter.app

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class Register : AppCompatActivity() {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db   by lazy { FirebaseFirestore.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val etEmail   = findViewById<EditText>(R.id.etEmail)              // <-- email
        val etPass    = findViewById<EditText>(R.id.etPassword)
        val etConfirm = findViewById<EditText>(R.id.etConfirmPassword)

        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }

        findViewById<Button>(R.id.btnRegister).setOnClickListener { btn ->
            val email = etEmail.text.toString().trim()
            val pass  = etPass.text.toString()
            val conf  = etConfirm.text.toString()

            if (email.isEmpty() || pass.isEmpty() || conf.isEmpty()) {
                toast("Please fill all fields."); return@setOnClickListener
            }
            if (pass.length < 6) {
                toast("Password must be at least 6 characters."); return@setOnClickListener
            }
            if (pass != conf) {
                toast("Passwords don’t match."); return@setOnClickListener
            }

            btn.isEnabled = false

            auth.createUserWithEmailAndPassword(email, pass)
                .addOnSuccessListener { res ->
                    val uid = res.user!!.uid
                    val profile = mapOf(
                        "uid" to uid,
                        "email" to email,
                        "name" to email.substringBefore('@'), // simple default; change to your own field if you add a Name input
                        "createdAt" to System.currentTimeMillis()
                    )
                    db.collection("users").document(uid).set(profile)
                        .addOnSuccessListener {
                            toast("Account created. Please log in.")
                            finish() // returns to Login
                        }
                        .addOnFailureListener { e ->
                            // Profile save failed, but auth account was created
                            // Clean up by deleting the auth account
                            auth.currentUser?.delete()
                            btn.isEnabled = true
                            toast("Registration failed: ${e.message}")
                        }
                }
                .addOnFailureListener { e ->
                    btn.isEnabled = true
                    toast(e.message ?: "Signup failed.")
                }
        }
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
