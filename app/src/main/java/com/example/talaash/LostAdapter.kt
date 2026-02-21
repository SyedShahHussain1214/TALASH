package com.example.talaash

import android.content.Context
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

class LostAdapter(
    private val context: Context,
    private val itemList: MutableList<LostItem>,
    private val onItemDeleted: (() -> Unit)? = null
) : RecyclerView.Adapter<LostAdapter.LostViewHolder>() {

    private val db = FirebaseFirestore.getInstance()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LostViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.lost_tile, parent, false)
        return LostViewHolder(view)
    }

    override fun onBindViewHolder(holder: LostViewHolder, position: Int) {

        if (position >= itemList.size) return
        val item = itemList[position]

        val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val currentUserEmail = prefs.getString("email", "") ?: ""

        holder.tvOwnerName.text = item.ownerName
        holder.tvPlace.text = item.place
        holder.tvDescription.text = item.description
        holder.tvTimestamp.text = android.text.format.DateFormat.format(
            "dd/MM/yyyy hh:mm a",
            item.timestamp
        )


        if (currentUserEmail == item.ownerEmail) {
            holder.ivDelete.visibility = View.VISIBLE
        } else {
            holder.ivDelete.visibility = View.GONE
        }

        if (item.imageUri.isNotEmpty()) {
            Glide.with(context)
                .load(Uri.parse(item.imageUri))
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(holder.itemImage)
        } else {
            holder.itemImage.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        holder.ivDelete.setOnClickListener {


            val currentPos = holder.adapterPosition
            if (currentPos == RecyclerView.NO_POSITION || currentPos >= itemList.size) return@setOnClickListener


            val lostItemToDelete = itemList[currentPos]

            db.collection("items").document(lostItemToDelete.itemId)
                .delete()
                .addOnSuccessListener {


                    db.collection("items")
                        .whereEqualTo("lostItemId", lostItemToDelete.itemId)
                        .get()
                        .addOnSuccessListener { query ->
                            for (doc in query.documents) {
                                doc.reference.delete()
                            }
                        }


                    val index = itemList.indexOf(lostItemToDelete)
                    if (index != -1) {
                        itemList.removeAt(index)
                        notifyItemRemoved(index)
                    }

                    Toast.makeText(
                        context,
                        "Lost item deleted",
                        Toast.LENGTH_SHORT
                    ).show()

                    onItemDeleted?.invoke()
                }
                .addOnFailureListener {
                    Toast.makeText(context, "Failed to delete lost item", Toast.LENGTH_SHORT).show()
                }
        }

    }

    override fun getItemCount(): Int = itemList.size

    class LostViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val itemImage: ImageView = itemView.findViewById(R.id.itemImage)
        val tvOwnerName: TextView = itemView.findViewById(R.id.tvOwnerName)
        val tvPlace: TextView = itemView.findViewById(R.id.tvPlace)
        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        val tvTimestamp: TextView = itemView.findViewById(R.id.tvTimestamp)
        val ivDelete: ImageView = itemView.findViewById(R.id.ivDelete)
    }
}
