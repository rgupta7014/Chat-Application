package com.example.chatapplication

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.chatapplication.com.example.chatapplication.UserAdapter
import com.example.chatapplication.databinding.FragmentChatsBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener


class ChatsFragment : Fragment() {

    private lateinit var binding : FragmentChatsBinding
    private lateinit var database: DatabaseReference
    private lateinit var auth: FirebaseAuth
    private lateinit var chatList: ArrayList<UserData>
    private lateinit var adapter: UserAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        binding = FragmentChatsBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.newContactBtn.setOnClickListener {
            val intent = Intent(requireContext(), NewMessageActivity::class.java)
            startActivity(intent)
        }

        binding.chatRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        chatList = ArrayList()
//        adapter = UserAdapter(requireContext(), chatList) { selectedUser ->
//            val intent = Intent(requireContext(), ChatsFragment::class.java)
//            intent.putExtra("receiverUid", selectedUser.uid)
//            intent.putExtra("receiverName", selectedUser.username)
//            startActivity(intent)
//
//        }

        adapter = UserAdapter(requireContext(), chatList) { selectedUser ->
            val intent = Intent(requireContext(), ChatActivity::class.java)
            intent.putExtra("receiverUid", selectedUser.uid)
            intent.putExtra("receiverName", selectedUser.username)
            startActivity(intent)
        }


        binding.chatRecyclerView.adapter = adapter
        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().reference

        fetchRecentChats()

    }



    private fun fetchRecentChats() {
        val currentUid = auth.currentUser?.uid ?: return

        database.child("chats").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                chatList.clear()
                val uniqueUsers = HashSet<String>()

                for (chatRoom in snapshot.children) {
                    for (msgSnap in chatRoom.children) {
                        val msg = msgSnap.getValue(ChatMessage::class.java)
                        if (msg != null) {
                            if (msg.senderId == currentUid) {
                                if (uniqueUsers.add(msg.receiverId)) {
                                    fetchUser(msg.receiverId!!)
                                }
                            } else if (msg.receiverId == currentUid) {
                                if (uniqueUsers.add(msg.senderId)) {
                                    fetchUser(msg.senderId!!)
                                }
                            }
                        }
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun fetchUser(uid: String) {
        database.child("users").child(uid)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val user = snapshot.getValue(UserData::class.java)
                    if (user != null) {
                        chatList.add(user)
                        adapter.notifyDataSetChanged()
                    }
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }
}

