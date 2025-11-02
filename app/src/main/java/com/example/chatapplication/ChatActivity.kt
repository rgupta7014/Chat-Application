package com.example.chatapplication

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.chatapplication.databinding.ActivityChatBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class ChatActivity : AppCompatActivity() {
    private lateinit var binding : ActivityChatBinding
    private lateinit var database: DatabaseReference
    private lateinit var auth: FirebaseAuth
    private lateinit var adapter: ChatAdapter
    private lateinit var chatList: ArrayList<ChatMessage>

    private var receiverUid: String? = null
    private var receiverName: String? = null
    private var senderUid: String? = null
    private var chatRoomId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val actionBar = supportActionBar

        /*if(actionBar != null) {
            actionBar.setHomeAsUpIndicator(R.drawable.outline_arrow_back_24)
            actionBar.setDisplayHomeAsUpEnabled(true)
        }*/

        receiverUid = intent.getStringExtra("receiverUid")
        receiverName = intent.getStringExtra("receiverName")

        auth = FirebaseAuth.getInstance()
        senderUid = auth.currentUser?.uid
        database = FirebaseDatabase.getInstance().getReference()

        chatRoomId = if (senderUid!! < receiverUid!!) {
            senderUid + "_" + receiverUid
        } else {
            receiverUid + "_" + senderUid
        }

        binding.userName.text = receiverName ?: "Chat"

        chatList = ArrayList()
        adapter = ChatAdapter(chatList, senderUid!!)
        binding.chatRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.chatRecyclerView.adapter = adapter

/*        binding.backBtn.setOnClickListener {
            onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                        startActivity(Intent(this@ChatActivity, DashboardActivity::class.java))
                        finish()
                }
            })
        }*/

        binding.sendBtn.setOnClickListener {
            val messageText = binding.textMsg.text.toString()
            if (messageText.isNotEmpty()) {
                sendMessage(messageText)
                binding.textMsg.text.clear()
            } else {
                Toast.makeText(this, "Please write a message first!...", Toast.LENGTH_SHORT).show()
            }
        }

        fetchMessage()
    }

/*    override fun onContextItemSelected(item: MenuItem): Boolean {

        when(item.itemId) {
            android.R.id.home -> {
                finish()
                return true
            }
        }
        return super.onContextItemSelected(item)
    }*/

/*    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher
        return true
    }*/

    private fun sendMessage(message: String) {
        val messageId = database.child("chats").child(chatRoomId!!).push().key ?: return

        val msg = ChatMessage(
            messageId = messageId,
            senderId = senderUid!!,
            receiverId = receiverUid!!,
            message = message,
            timestamp = System.currentTimeMillis()
        )

        database.child("chats").child(chatRoomId!!).child(messageId).setValue(msg)
    }

    private fun fetchMessage() {
        database.child("chats").child(chatRoomId!!)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    chatList.clear()
                    for (msgSnap in snapshot.children) {
                        val msg = msgSnap.getValue(ChatMessage::class.java)
                        if (msg != null) {
                            if((msg.senderId == senderUid && msg.receiverId == receiverUid) || (msg.senderId == receiverUid && msg.receiverId == senderUid))
                                chatList.add(msg)
                        }
                    }
                    adapter.notifyDataSetChanged()
                    binding.chatRecyclerView.scrollToPosition(chatList.size - 1)
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@ChatActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }
}
