package com.example.chatapp.ui.chat



// You need this import for the Result object to be recognized



//import com.example.chatapp.ui.chat.`<no name provided>`.RECIPIENTS_ID

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.chatapp.MainActivity.Companion.client
import com.example.chatapp.R
import com.example.chatapp.databinding.FragmentChatBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import io.getstream.chat.android.models.Channel
import io.getstream.chat.android.ui.common.state.messages.Edit
import io.getstream.chat.android.ui.common.state.messages.MessageMode
import io.getstream.chat.android.ui.common.state.messages.Reply
import io.getstream.chat.android.ui.viewmodel.messages.MessageComposerViewModel
import io.getstream.chat.android.ui.viewmodel.messages.MessageListHeaderViewModel
import io.getstream.chat.android.ui.viewmodel.messages.MessageListViewModel
import io.getstream.chat.android.ui.viewmodel.messages.MessageListViewModelFactory
import io.getstream.chat.android.ui.viewmodel.messages.bindView
import io.getstream.result.Result


//import io.getstream.chat.android.ui.message.list.MessageListView
//import io.getstream.chat.android.ui.message.list.header.MessageListHeaderView
//import io.getstream.chat.android.ui.message.input.MessageInputView
//
//import io.getstream.chat.android.ui.message.list.viewmodel.MessageListViewModel
//import io.getstream.chat.android.ui.message.list.viewmodel.MessageListViewModelFactory
//import io.getstream.chat.android.ui.message.list.header.viewmodel.MessageListHeaderViewModel
//import io.getstream.chat.android.ui.message.input.viewmodel.MessageInputViewModel
//
//
//import io.getstream.chat.android.ui.message.input.viewmodel.bindView
//import io.getstream.chat.android.ui.message.list.header.viewmodel.MessageListHeaderViewModel
//import io.getstream.chat.android.ui.message.list.header.viewmodel.bindView
//import io.getstream.chat.android.ui.message.list.viewmodel.bindView
//import io.getstream.chat.android.ui.message.list.viewmodel.factory.MessageListViewModelFactory
//import android.os.Bundle
//import android.view.View
//import android.widget.Toast
//import io.getstream.chat.android.ui.feature.messages.list.MessageListViewStyle
//import io.getstream.chat.android.ui.feature.messages.composer.MessageComposerView
//import androidx.activity.viewModels
//import com.example.chatapp.databinding.FragmentChatBinding
//import com.google.firebase.auth.FirebaseAuth
//import com.google.firebase.auth.FirebaseUser
//import io.getstream.chat.android.client.ChatClient
//import io.getstream.chat.android.ui.common.state.messages.MessageMode
//import io.getstream.chat.android.ui.viewmodel.messages.MessageComposerViewModel
//
//
class ChatFragment : Fragment(R.layout.fragment_chat) {

    private lateinit var binding: FragmentChatBinding
    private lateinit var currentUser: FirebaseUser
    private lateinit var factory: MessageListViewModelFactory

    private val messageInputViewModel: MessageComposerViewModel by viewModels()
    private val messageListHeaderViewModel: MessageListHeaderViewModel by viewModels { factory }
    private val messageListViewModel: MessageListViewModel by viewModels { factory }
    val messageComposerViewModel: MessageComposerViewModel by viewModels { factory }



    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentChatBinding.bind(view)

        currentUser = FirebaseAuth.getInstance().currentUser ?: return
        val recipientsId = arguments?.getString(RECIPIENTS_ID) ?: return
        val currentUsersId = currentUser.uid




// Create the channel with members


        client.createChannel(
            channelType = "messaging",
            channelId = "",
            memberIds = listOf(currentUsersId, recipientsId),
            extraData = emptyMap()
        ).enqueue { result ->
            if (result is Result.Success) {
                val channel = result.value
                initChat(channel)
            } else {
                val failure = result as Result.Failure

                // Access the underlying exception/error details
                val exception = failure.errorOrNull()

                // Log the error for debugging
                Log.e("ChatCreationError", "Failed to create channel: ${exception?.message}",
                    exception as Throwable?
                )

                // Optional: Display a Toast message to the user
                Toast.makeText(context, "Error creating chat: ${exception?.message}", Toast.LENGTH_SHORT).show()

            }
        }

    }

    private fun initChat(channel: Channel){
        messageListHeaderViewModel.bindView(binding.messageListHeaderView,viewLifecycleOwner)
        messageListViewModel.bindView(binding.messageListView,viewLifecycleOwner)
        messageComposerViewModel.bindView(binding.messageInputView,viewLifecycleOwner)

        messageListViewModel.mode.observe(viewLifecycleOwner) { mode ->
            when (mode) {
                is MessageMode.MessageThread -> {
                    // Set the active thread in both header and composer
                    messageListHeaderViewModel.setActiveThread(mode.parentMessage)
                    messageComposerViewModel.setMessageMode(MessageMode.MessageThread(mode.parentMessage))


                }

                    // Reset the thread in both header and composer
                is MessageMode.Normal -> {
                        messageComposerViewModel.leaveThread()
                    messageListHeaderViewModel.resetThread()
                    }
                }
            } // Set reply and edit handlers
        binding.messageListView.setMessageReplyHandler { _, message ->
            messageComposerViewModel.performMessageAction(Reply(message))
        }
        // Update the edit handler binding
        binding.messageListView.setMessageEditHandler { message ->
            messageComposerViewModel.performMessageAction(Edit(message))
        }
    }


    companion object {
        const val RECIPIENTS_ID = "recipients_id"
    }

}


////    private fun initChat(channel: Channel) {
////
//        messageListViewModel.mode.observe(this){ mode ->
//            when(mode){
//                is MessageListViewModel.Mode.Thread -> {
//                    messageListHeaderViewModel.setActiveThread(mode.parentMessage)
//                    messageInputViewModel.setActiveThread(mode.parentMessage)
//                }
//                MessageListViewModel.Mode.Normal -> {
//                    messageListHeaderViewModel.resetThread()
//                    messageInputViewModel.resetThread()
//                }
//            }
//        }
////
////        binding.messageListView.setMessageEditHandler(messageInputViewModel::postMessageToEdit)
////    }
////
////
////
////    companion object {
////        const val RECIPIENTS_ID = "recipients_id"
////    }
////
////    }
//
//class ChatFragment : Fragment(R.layout.fragment_chat) {
//
//    private lateinit var binding: FragmentChatBinding
//    private lateinit var currentUser: FirebaseUser
//
//    // Declare factory and ViewModels at class level
//    private lateinit var factory: MessageListViewModelFactory
//    private val messageListHeaderViewModel: MessageListHeaderViewModel by viewModels { factory }
//    private val messageListViewModel: MessageListViewModel by viewModels { factory }
//    private val messageInputViewModel: MessageInputViewModel by viewModels { factory }
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//        binding = FragmentChatBinding.bind(view)
//
//        currentUser = FirebaseAuth.getInstance().currentUser ?: return
//        val recipientsId = arguments?.getString(RECIPIENTS_ID) ?: return
//        val currentUsersId = currentUser.uid
//
//        // Create the channel with members
//        client.createChannel(
//            channelType = "messaging",
//            channelId = "", // you can generate a unique ID or leave empty for auto
//            memberIds = listOf(currentUsersId, recipientsId),
//            extraData = emptyMap()
//        ).enqueue { result ->
//            if (result is Result.Success) {
//                val channel = result.value
//
//                // Initialize factory AFTER channel is created
//                factory = MessageListViewModelFactory("${channel.type}:${channel.id}")
//
//                initChat(channel)
//            } else {
//                val failure = result as Result.Failure
//                val exception = failure.errorOrNull()
//                Log.e("ChatCreationError", "Failed to create channel: ${exception?.message}", exception)
//                Toast.makeText(context, "Error creating chat: ${exception?.message}", Toast.LENGTH_SHORT).show()
//            }
//        }
//    }
//
//    private fun initChat(channel: Channel) {
//        // Bind views
//        messageListHeaderViewModel.bindView(binding.messageListHeaderView, viewLifecycleOwner)
//        messageListViewModel.bindView(binding.messageListView, viewLifecycleOwner)
//        messageInputViewModel.bindView(binding.messageInputView, viewLifecycleOwner)
//
//        // Handle thread mode
//        messageListViewModel.mode.observe(viewLifecycleOwner) { mode ->
//            when (mode) {
//                is MessageListViewModel.Mode.Thread -> {
//                    messageListHeaderViewModel.setActiveThread(mode.parentMessage)
//                    messageInputViewModel.setActiveThread(mode.parentMessage)
//                }
//                MessageListViewModel.Mode.Normal -> {
//                    messageListHeaderViewModel.resetThread()
//                    messageInputViewModel.resetThread()
//                }
//            }
//        }
//
//        binding.messageListView.setMessageEditHandler(messageInputViewModel::postMessageToEdit)
//    }
//
//    companion object {
//        const val RECIPIENTS_ID = "recipients_id"
//    }
//}
//
//






// ... (other imports)

// 👇👇👇 USE THESE SPECIFIC, SLIGHTLY SHORTER IMPORTS 👇👇👇

// Imports for the Header ViewModel and its bind function
// Imports for the Views (used in your XML)



// Imports for the ViewModels and bindView functions (the paths you just found)


// ... (rest of your ChatFragment code) ...







//class ChatFragment : Fragment(R.layout.fragment_chat) {
//
//    private lateinit var binding: FragmentChatBinding
//    private lateinit var currentUser: FirebaseUser
//
//    // ViewModel factory will be initialized once we have a channel
////    private lateinit var factory: MessageListViewModelFactory
////
////    private val messageListHeaderViewModel: MessageListHeaderViewModel by viewModels { factory }
////    private val messageListViewModel: MessageListViewModel by viewModels { factory }
////    val messageComposerViewModel: MessageComposerViewModel by viewModels { factory }
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//        binding = FragmentChatBinding.bind(view)
//
//        currentUser = FirebaseAuth.getInstance().currentUser ?: return
//        val recipientsId = arguments?.getString(RECIPIENTS_ID) ?: return
//        val currentUsersId = currentUser.uid
//
//        val client = ChatClient.instance()
//
//        // Create or get channel with members
//        client.createChannel(
//            channelType = "messaging",
//            channelId = "${currentUsersId}_${recipientsId}", // unique ID
//            memberIds = listOf(currentUsersId, recipientsId),
//            extraData = emptyMap()
//        ).enqueue { result ->
//            if (result is Result.Success) {
//                val channel = result.value
//                factory = MessageListViewModelFactory("${channel.type}:${channel.id}")
//                initChat(channel)
//            } else {
//                val failure = result as Result.Failure
//                val exception = failure.
//                Log.e("ChatCreationError", "Failed to create channel: ${exception?.message}", exception)
//                Toast.makeText(context, "Error creating chat: ${exception?.message}", Toast.LENGTH_SHORT).show()
//            }
//        }
//    }

//    private fun initChat(channel: Channel) {
//        // Bind views with lifecycle owner
//        messageListHeaderViewModel.bindView(binding.messageListHeaderView, viewLifecycleOwner) // Use viewLifecycleOwner
//        messageListViewModel.bindView(binding.messageListView, viewLifecycleOwner)           // Use viewLifecycleOwner
//        messageInputViewModel.bindView(binding.messageInputView, viewLifecycleOwner)         // Use viewLifecycleOwner
//
//        // Handle thread mode
//        messageListViewModel.mode.observe(viewLifecycleOwner) { mode ->
//            when (mode) {
//                is MessageListViewModel.Mode.Thread -> {
//                    messageListHeaderViewModel.setActiveThread(mode.parentMessage)
//                    messageInputViewModel.setActiveThread(mode.parentMessage)
//                }
//                MessageListViewModel.Mode.Normal -> {
//                    messageListHeaderViewModel.resetThread()
//                    messageInputViewModel.resetThread()
//                }
//
//                is MessageMode.MessageThread -> TODO()
//                MessageMode.Normal -> TODO()
//            }
//        }
//        val listView: io.getstream.chat.android.ui.message.list.MessageListView? = null
//
//        // Enable editing messages
//        binding.messageListView.setMessageEditHandler(messageInputViewModel::postMessageToEdit)
//    }
//private fun initChat(channel: Channel) {
//    val factory = MessageListViewModelFactory("${channel.type}:${channel.id}")
//
//    val messageListHeaderViewModel: MessageListHeaderViewModel by viewModels { factory }
//    val messageListViewModel: MessageListViewModel by viewModels { factory }
//    // Change from MessageInputViewModel to MessageComposerViewModel
//    val messageComposerViewModel: MessageComposerViewModel by viewModels { factory }
//
//    messageListHeaderViewModel.bindView(binding.messageListHeaderView, viewLifecycleOwner)
//    messageListViewModel.bindView(binding.messageListView, viewLifecycleOwner)
//    messageComposerViewModel.bindView(binding.messageInputView, viewLifecycleOwner) // Make sure this line uses the new variable
//
//
//    // Update the observer logic to use the new ViewModel methods
//    messageListViewModel.mode.observe(viewLifecycleOwner){ mode -> // Use viewLifecycleOwner here too
//        when(mode){
//            is MessageListViewModel.Mode.Thread -> {
//                messageListHeaderViewModel.setActiveThread(mode.parentMessage)
//                messageComposerViewModel.setMessageMode(MessageMode.MessageThread(mode.parentMessage)) // Use the new method name
//            }
//            MessageListViewModel.Mode.Normal -> {
//                messageListHeaderViewModel.resetThread()
//                messageComposerViewModel.leaveThread() // Use the new method name
//            }
//        }
//    }
//
//    // Update the edit handler binding
//    binding.messageListView.setMessageEditHandler(messageComposerViewModel::editMessage)
//}




