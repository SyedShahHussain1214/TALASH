package com.example.talaash

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.firestore.FirebaseFirestore

class FoundAdapter(
    private val context: Context,
    private val itemList: MutableList<FoundItem>
) : RecyclerView.Adapter<FoundAdapter.FoundViewHolder>() {

    private val db = FirebaseFirestore.getInstance()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoundViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.found_tile, parent, false)
        return FoundViewHolder(view)
    }

    override fun onBindViewHolder(holder: FoundViewHolder, position: Int) {

        if (position >= itemList.size) return
        val item = itemList[position]

        // 🔹 Get current logged-in user email
        val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val currentUserEmail = prefs.getString("email", "") ?: ""

        holder.tvFounderName.text = item.founderName
        holder.tvEmail.text = item.founderEmail
        holder.tvPlace.text = item.place
        holder.tvDescription.text = item.description


        if (currentUserEmail == item.founderEmail) {
            holder.ivDelete.visibility = View.VISIBLE
        } else {
            holder.ivDelete.visibility = View.GONE
        }

        if (item.imageUri.isNotEmpty()) {
            try {
                Glide.with(context)
                    .load(Uri.parse(item.imageUri))
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(holder.itemImage)
            } catch (e: Exception) {
                holder.itemImage.setImageResource(android.R.drawable.ic_menu_gallery)
            }
        } else {
            holder.itemImage.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        holder.ivChat.setOnClickListener {
            val intent = Intent(context, Chat::class.java).apply {
                putExtra("founderName", item.founderName)
                putExtra("founderEmail", item.founderEmail)
                putExtra("itemId", item.itemId)
            }
            context.startActivity(intent)
        }

        holder.ivDelete.setOnClickListener {


            val currentPos = holder.adapterPosition
            if (currentPos == RecyclerView.NO_POSITION || currentPos >= itemList.size) return@setOnClickListener


            val foundItemToDelete = itemList[currentPos]

            db.collection("items").document(foundItemToDelete.itemId)
                .delete()
                .addOnSuccessListener {

                    val index = itemList.indexOf(foundItemToDelete)
                    if (index != -1) {
                        itemList.removeAt(index)
                        notifyItemRemoved(index)
                    }
                    Toast.makeText(context, "Found item deleted", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener {
                    Toast.makeText(context, "Failed to delete found item", Toast.LENGTH_SHORT).show()
                }
        }


    }

    override fun getItemCount(): Int = itemList.size

    class FoundViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val itemImage: ImageView = itemView.findViewById(R.id.itemImage)
        val tvFounderName: TextView = itemView.findViewById(R.id.tvFounderName)
        val tvEmail: TextView = itemView.findViewById(R.id.tvEmail)
        val tvPlace: TextView = itemView.findViewById(R.id.tvPlace)
        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        val ivChat: ImageView = itemView.findViewById(R.id.ivChat)
        val ivDelete: ImageView = itemView.findViewById(R.id.ivDelete)
    }
}
