package com.example.talaash

import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.firebase.firestore.FirebaseFirestore

class MediaAdder : AppCompatActivity() {

    private lateinit var imagePreview: ImageView
    private lateinit var btnBack: ImageView
    private lateinit var btnAddMedia: MaterialButton
    private lateinit var dropdownLocation: MaterialAutoCompleteTextView
    private lateinit var tvSelected: TextView
    private lateinit var btnSave: MaterialButton

    private var selectedImageUri: Uri? = null
    private val db = FirebaseFirestore.getInstance()

    private var itemType: String = "found"
    private var linkedLostItemId: String? = null
    private lateinit var etDescription: EditText


    // Gallery picker
    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) {
                selectedImageUri = uri
                imagePreview.setImageURI(uri)
            }
        }

    // Camera launcher
    private val takePhotoLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success && selectedImageUri != null) {
                imagePreview.setImageURI(selectedImageUri)
            } else {
                Toast.makeText(this, "Failed to capture image", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_media_adder)

        imagePreview = findViewById(R.id.imagePreview)
        btnAddMedia = findViewById(R.id.btnPickImage)
        dropdownLocation = findViewById(R.id.dropdownLocation)
        tvSelected = findViewById(R.id.tvSelected)
        btnSave = findViewById(R.id.btnSaveItem)
        btnBack = findViewById(R.id.btnBack)
        etDescription = findViewById(R.id.etDescription)


        btnBack.setOnClickListener { finish() }

        itemType = intent.getStringExtra("ITEM_TYPE") ?: "found"
        linkedLostItemId = intent.getStringExtra("LOST_ITEM_ID")

        setupDropdown()
        setupMediaPicker()

        btnSave.setOnClickListener { saveItem() }
    }

    private fun setupDropdown() {
        val locations = listOf(
            "Near Library",
            "Near Cafeteria",
            "Near Masjid",
            "Near Bus Stop",
            "Near Admin Office"
        )

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, locations)
        dropdownLocation.setAdapter(adapter)

        dropdownLocation.setOnItemClickListener { parent, _, position, _ ->
            val selectedLocation = parent.getItemAtPosition(position).toString()
            tvSelected.text = "Selected Location: $selectedLocation"
        }
    }

    private fun setupMediaPicker() {
        btnAddMedia.setOnClickListener {
            val options = arrayOf("Take Photo", "Choose from Gallery")

            AlertDialog.Builder(this)
                .setTitle("Add Media")
                .setItems(options) { _, which ->
                    when (which) {

                        // Camera
                        0 -> {
                            val values = ContentValues().apply {
                                put(MediaStore.Images.Media.TITLE, "New Picture")
                            }

                            selectedImageUri = contentResolver.insert(
                                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                                values
                            )

                            if (selectedImageUri != null) {
                                takePhotoLauncher.launch(selectedImageUri)
                            } else {
                                Toast.makeText(
                                    this,
                                    "Unable to create image file",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }

                        // Gallery
                        1 -> {
                            pickImageLauncher.launch("image/*")
                        }
                    }
                }
                .show()
        }
    }

    private fun saveItem() {

        val place = dropdownLocation.text.toString().trim()
        val description = etDescription.text.toString().trim()

        if (place.isEmpty()) {
            Toast.makeText(this, "Select a location", Toast.LENGTH_SHORT).show()
            return
        }

        if (description.isEmpty()) {
            Toast.makeText(this, "Enter item description", Toast.LENGTH_SHORT).show()
            return
        }

        val prefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
        val userName = prefs.getString("name", "Unknown") ?: "Unknown"
        val userEmail = prefs.getString("email", "Unknown") ?: "Unknown"

        val docId = db.collection("items").document().id

        val itemData = hashMapOf(
            "itemId" to docId,
            "ownerName" to userName,
            "ownerEmail" to userEmail,
            "place" to place,
            "imageUri" to (selectedImageUri?.toString() ?: ""),
            "description" to description,
            "timestamp" to System.currentTimeMillis(),
            "status" to itemType,
            "founderName" to if (itemType == "found") userName else "",
            "founderEmail" to if (itemType == "found") userEmail else ""
        )

        linkedLostItemId?.let {
            itemData["lostItemId"] = it
        }

        db.collection("items")
            .document(docId)
            .set(itemData)
            .addOnSuccessListener {
                Toast.makeText(this, "$itemType item added successfully", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to save item", Toast.LENGTH_SHORT).show()
            }
    }

}
