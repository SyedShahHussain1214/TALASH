package com.example.talaash

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileFragment : Fragment() {
    private lateinit var usernameText: TextView
    private lateinit var uidText: TextView
    private lateinit var emailText: TextView

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        // Bind views
        usernameText = view.findViewById(R.id.username)
        uidText = view.findViewById(R.id.uid)
        emailText = view.findViewById(R.id.email)

        loadUserData()

        return view
    }

    private fun loadUserData() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            // UID and email from Firebase Auth
            uidText.text = currentUser.uid
            emailText.text = currentUser.email


            firestore.collection("users").document(currentUser.uid)
                .get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        val name = document.getString("name") ?: "No Name"
                        usernameText.text = name
                    } else {
                        usernameText.text = "No Name"
                    }
                }
                .addOnFailureListener {
                    usernameText.text = "Error"
                }
        } else {
            uidText.text = "-"
            emailText.text = "-"
            usernameText.text = "Guest"
        }
    }
}
