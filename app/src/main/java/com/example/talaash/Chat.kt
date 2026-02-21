package com.example.talaash

import android.os.Bundle
import android.text.TextUtils
import android.view.WindowManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.*

class Chat : AppCompatActivity() {

    private lateinit var recyclerChat: RecyclerView
    private lateinit var back: ImageView
    private lateinit var etMessage: EditText
    private lateinit var btnSend: ImageButton
    private lateinit var chatTitle: TextView
    private lateinit var tvLostPerson: TextView
    private lateinit var tvFoundPerson: TextView

    private val messages = mutableListOf<ChatMessage>()
    private lateinit var chatAdapter: ChatAdapter

    private val db = FirebaseFirestore.getInstance()
    private lateinit var itemId: String
    private lateinit var founderEmail: String
    private lateinit var currentUserEmail: String
    private lateinit var currentUserName: String
    private var messagesListener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)

        recyclerChat = findViewById(R.id.recyclerChat)
        etMessage = findViewById(R.id.etMessage)
        btnSend = findViewById(R.id.btnSend)
        chatTitle = findViewById(R.id.chatTitle)
        tvLostPerson = findViewById(R.id.tvLostPerson)
        tvFoundPerson = findViewById(R.id.tvFoundPerson)
        back = findViewById(R.id.Back)

        back.setOnClickListener {
            finish()
        }



        itemId = intent.getStringExtra("itemId") ?: ""
        founderEmail = intent.getStringExtra("founderEmail") ?: ""
        val founderName = intent.getStringExtra("founderName") ?: "Founder"
        val lostName = intent.getStringExtra("lostName") ?: "Lost User"


        val prefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
        currentUserEmail = prefs.getString("email", "") ?: ""
        currentUserName = prefs.getString("name", "You") ?: "You"


        tvLostPerson.text = lostName
        tvFoundPerson.text = founderName
        chatTitle.text = "$lostName ↔ $founderName"

        chatAdapter = ChatAdapter(messages, currentUserEmail, founderEmail)
        recyclerChat.adapter = chatAdapter
        recyclerChat.layoutManager = LinearLayoutManager(this)

        loadMessages()

        btnSend.setOnClickListener {
            sendMessage()
        }
    }

    private fun loadMessages() {
        val messagesRef = db.collection("found_items")
            .document(itemId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)

        messagesListener = messagesRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Toast.makeText(this, "Error loading chat: ${error.message}", Toast.LENGTH_SHORT).show()
                return@addSnapshotListener
            }

            if (snapshot != null) {
                messages.clear()
                for (doc in snapshot.documents) {
                    val msg = ChatMessage(
                        senderEmail = doc.getString("senderEmail") ?: "",
                        senderName = doc.getString("senderName") ?: "",
                        message = doc.getString("message") ?: "",
                        timestamp = doc.getLong("timestamp") ?: 0L
                    )
                    messages.add(msg)
                }
                chatAdapter.notifyDataSetChanged()
                recyclerChat.scrollToPosition(messages.size - 1)
            }
        }
    }

    private fun sendMessage() {
        val text = etMessage.text.toString().trim()
        if (TextUtils.isEmpty(text)) return

        val messageData = hashMapOf(
            "senderEmail" to currentUserEmail,
            "senderName" to currentUserName,
            "message" to text,
            "timestamp" to System.currentTimeMillis()
        )

        db.collection("found_items")
            .document(itemId)
            .collection("messages")
            .add(messageData)
            .addOnSuccessListener { etMessage.setText("") }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to send message: ${e.message}", Toast.LENGTH_SHORT).show()
            }

        val lastMsgData = hashMapOf(
            "lastMessage" to text,
            "lastTimestamp" to System.currentTimeMillis()
        )
        db.collection("found_items")
            .document(itemId)
            .set(lastMsgData, SetOptions.merge())
    }

    override fun onDestroy() {
        super.onDestroy()
        messagesListener?.remove()
    }
}
