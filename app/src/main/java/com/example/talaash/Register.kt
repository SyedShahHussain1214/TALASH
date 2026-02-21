package com.example.talaash

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class Register : AppCompatActivity() {

    private lateinit var usernameEt: EditText
    private lateinit var back: ImageView
    private lateinit var emailEt: EditText
    private lateinit var passwordEt: EditText
    private lateinit var password2Et: EditText
    private lateinit var registerBtn: TextView
    private lateinit var progressBar: ProgressBar

    private lateinit var mAuth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        mAuth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        usernameEt = findViewById(R.id.Username)
        emailEt = findViewById(R.id.email)
        passwordEt = findViewById(R.id.password1)
        password2Et = findViewById(R.id.password2)
        registerBtn = findViewById(R.id.register)
        progressBar = findViewById(R.id.bar)
        back = findViewById(R.id.back)

        back.setOnClickListener {
           startActivity(Intent(this, SignIn::class.java))
            finish()
        }


        registerBtn.setOnClickListener {
            registerUser()
        }
    }

    private fun registerUser() {

        val name = usernameEt.text.toString().trim()
        val email = emailEt.text.toString().trim()
        val pass1 = passwordEt.text.toString().trim()
        val pass2 = password2Et.text.toString().trim()

        if (!validateInputs(name, email, pass1, pass2)) return

        progressBar.visibility = View.VISIBLE

        mAuth.createUserWithEmailAndPassword(email, pass1)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {

                    val user = mAuth.currentUser
                    val userId = user?.uid ?: return@addOnCompleteListener

                    val userData = hashMapOf(
                        "name" to name,
                        "email" to email
                    )

                    db.collection("users")
                        .document(userId)
                        .set(userData)
                        .addOnSuccessListener {

                            progressBar.visibility = View.GONE

                            saveUserInPrefs(name, email)

                            Toast.makeText(
                                this,
                                "Registration Successful",
                                Toast.LENGTH_SHORT
                            ).show()

                            startActivity(Intent(this, SignIn::class.java))
                            finish()
                        }
                        .addOnFailureListener { e ->

                            progressBar.visibility = View.GONE

                            Toast.makeText(
                                this,
                                "Firestore Error: ${e.message}",
                                Toast.LENGTH_LONG
                            ).show()

                            user.delete()
                        }

                } else {

                    progressBar.visibility = View.GONE

                    Toast.makeText(
                        this,
                        "Registration Failed: ${task.exception?.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    private fun validateInputs(
        name: String,
        email: String,
        pass1: String,
        pass2: String
    ): Boolean {

        if (name.isEmpty()) {
            usernameEt.error = "Enter your name"
            return false
        }

        if (email.isEmpty()) {
            emailEt.error = "Enter email"
            return false
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches() ||
            !email.endsWith("@umt.edu.pk")
        ) {
            emailEt.error = "Enter a valid UMT email"
            return false
        }

        if (pass1.length < 6) {
            passwordEt.error = "Password must be at least 6 characters"
            return false
        }

        if (pass1 != pass2) {
            password2Et.error = "Passwords do not match"
            return false
        }

        return true
    }

    private fun saveUserInPrefs(name: String, email: String) {
        val prefs = getSharedPreferences(SHARED_PREFS, MODE_PRIVATE)
        val editor = prefs.edit()
        editor.putString("name", name)
        editor.putString("email", email)
        editor.putBoolean("isRegistered", true)
        editor.apply()
    }

    companion object {
        private const val SHARED_PREFS = "user_prefs"
    }
}
