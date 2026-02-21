package com.example.talaash

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

class FoundFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var fabAdd: ExtendedFloatingActionButton
    private lateinit var adapter: FoundAdapter

    private val itemList = mutableListOf<FoundItem>()
    private val db = FirebaseFirestore.getInstance()
    private var listenerRegistration: ListenerRegistration? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(R.layout.fragment_found, container, false)

        recyclerView = view.findViewById(R.id.recyclerViewFound)
        fabAdd = view.findViewById(R.id.btnAddFound)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        adapter = FoundAdapter(requireContext(), itemList)
        recyclerView.adapter = adapter

        fabAdd.setOnClickListener {
            startActivity(Intent(requireContext(), MediaAdder::class.java))
        }

        loadFoundItems()

        return view
    }

    private fun loadFoundItems() {
        listenerRegistration = db.collection("items")
            .whereEqualTo("status", "found")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    Toast.makeText(requireContext(), error.message, Toast.LENGTH_LONG).show()
                    return@addSnapshotListener
                }

                itemList.clear()
                snapshots?.documents?.forEach { doc ->
                    val timestampField = doc.get("timestamp")
                    val timestampMillis: Long = when (timestampField) {
                        is Long -> timestampField
                        is Timestamp -> timestampField.toDate().time
                        else -> 0L
                    }

                    val item = FoundItem(
                        itemId = doc.getString("itemId") ?: "",
                        founderName = doc.getString("ownerName") ?: "Unknown",
                        founderEmail = doc.getString("ownerEmail") ?: "Unknown",
                        place = doc.getString("place") ?: "",
                        imageUri = doc.getString("imageUri") ?: "",
                        description = doc.getString("description") ?: "",
                        timestamp = timestampMillis
                    )


                    if (item.itemId.isNotEmpty()) itemList.add(item)
                }

                adapter.notifyDataSetChanged()

                if (itemList.isEmpty()) {
                    Toast.makeText(requireContext(), "No found items yet", Toast.LENGTH_SHORT).show()
                }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        listenerRegistration?.remove()
    }
}
