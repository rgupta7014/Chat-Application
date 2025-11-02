package com.example.chatapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.chatapplication.com.example.chatapplication.UserAdapter
import com.example.chatapplication.databinding.ActivityNewMessageBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class NewMessageActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNewMessageBinding
    private lateinit var database: DatabaseReference
    private lateinit var userList: ArrayList<UserData>
    private lateinit var adapter: UserAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNewMessageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val searchView = binding.searchView

        // Toggle search icon
        binding.searchIcon.setOnClickListener {
            if (searchView.visibility == View.GONE) {
                searchView.visibility = View.VISIBLE
                searchView.requestFocus()
            } else {
                searchView.visibility = View.GONE
            }
        }

        // RecyclerView setup
        recyclerView = binding.userRecyclerView
        recyclerView.layoutManager = LinearLayoutManager(this)
        userList = ArrayList()
        adapter = UserAdapter(this,userList) { selectedUser ->

            Toast.makeText(this, "Selected: ${selectedUser.username}", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, ChatActivity::class.java)
            intent.putExtra("receiverUid", selectedUser.uid)
            intent.putExtra("receiverName", selectedUser.username)
            startActivity(intent)
            finish()
        }
        recyclerView.adapter = adapter

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().getReference("users")

        fetchUsers()

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                filterUsers(query)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterUsers(newText)
                return true
            }
        })
    }

    private fun fetchUsers() {
        val currentUserId = auth.currentUser?.uid

        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                userList.clear()
                for (userSnap in snapshot.children) {
                    val user = userSnap.getValue(UserData::class.java)
                    if (user != null && user.uid != currentUserId) {
                        userList.add(user)
                    }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@NewMessageActivity, "Failed: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun filterUsers(query: String?) {
        val filteredList = if (!query.isNullOrEmpty()) {
            userList.filter {
                it.username?.contains(query, ignoreCase = true) == true ||
                        it.email?.contains(query, ignoreCase = true) == true
            }
        } else {
            userList
        }
        adapter.updateList(ArrayList(filteredList))
    }

}
