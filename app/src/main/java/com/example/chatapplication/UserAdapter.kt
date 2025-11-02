package com.example.chatapplication.com.example.chatapplication

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.example.chatapplication.ChatsFragment
import com.example.chatapplication.R
import com.example.chatapplication.UserData

class UserAdapter(
    private val context: Context,
    private val userList: ArrayList<UserData>,
    private val onItemClick: (UserData) -> Unit
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.contact_view, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = userList[position]
        holder.userName.text = user.username
        holder.email.text = user.email

        holder.itemView.setOnClickListener {
            onItemClick(user)
        }
    }

    override fun getItemCount() = userList.size

    class UserViewHolder(itemView : View) : RecyclerView.ViewHolder(itemView) {
        val userName: TextView = itemView.findViewById(R.id.userName)
        val email: TextView = itemView.findViewById(R.id.email)
    }

    fun updateList(newList: ArrayList<UserData>) {
        userList.clear()
        userList.addAll(newList)
        notifyDataSetChanged()
    }
}

