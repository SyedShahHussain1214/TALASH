package com.example.talaash

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

class LostFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var btnAddLost: ExtendedFloatingActionButton
    private lateinit var tvLost: TextView
    private lateinit var adapter: LostAdapter
    private val itemList = mutableListOf<LostItem>()
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var listenerRegistration: ListenerRegistration? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_lost, container, false)

        initViews(view)
        setupRecyclerView()
        setupClickListeners()
        loadLostItems()

        return view
    }

    private fun initViews(view: View) {
        recyclerView = view.findViewById(R.id.recyclerViewLost)
        btnAddLost = view.findViewById(R.id.btnAddLost)
        tvLost = view.findViewById(R.id.tvLost)
        btnAddLost.text = "Add Lost Item"
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        adapter = LostAdapter(requireContext(), itemList) {
            if (::adapter.isInitialized) adapter.notifyDataSetChanged()
        }
        recyclerView.adapter = adapter
    }

    private fun setupClickListeners() {
        btnAddLost.setOnClickListener {
            val intent = Intent(requireContext(), MediaAdder::class.java)
            intent.putExtra("ITEM_TYPE", "lost") // Pass the type to MediaAdder
            startActivity(intent)
        }
    }

    private fun loadLostItems() {
        val currentUser = auth.currentUser ?: return

        listenerRegistration = db.collection("items")
            .whereEqualTo("status", "lost")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    Toast.makeText(requireContext(), "Error: ${error.message}", Toast.LENGTH_LONG).show()
                    return@addSnapshotListener
                }

                itemList.clear()
                snapshots?.documents?.forEach { doc ->
                    val item = LostItem(
                        itemId = doc.getString("itemId") ?: "",
                        ownerName = doc.getString("ownerName") ?: "Unknown",
                        ownerEmail = doc.getString("ownerEmail") ?: "",
                        place = doc.getString("place") ?: "",
                        imageUri = doc.getString("imageUri") ?: "",
                        description = doc.getString("description") ?: "",
                        timestamp = doc.getLong("timestamp") ?: 0L,
                        status = doc.getString("status") ?: "lost"
                    )

                    if (item.itemId.isNotEmpty()) {
                        itemList.add(item)
                    }
                }

                // Safe adapter update
                if (::adapter.isInitialized) {
                    adapter.notifyDataSetChanged()
                }
                tvLost.visibility = if (itemList.isEmpty()) View.VISIBLE else View.GONE
            }
    }

    override fun onResume() {
        super.onResume()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        listenerRegistration?.remove()
    }
}
