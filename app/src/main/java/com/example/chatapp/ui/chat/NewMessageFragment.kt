package com.example.chatapp.ui.chat

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.chatapp.MainActivity.Companion.client
import com.example.chatapp.R
import com.example.chatapp.databinding.FragmentNewMessageBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import io.getstream.chat.android.client.api.models.QueryUsersRequest
import io.getstream.chat.android.models.Filters
import io.getstream.chat.android.models.User
import io.getstream.result.Result

class NewMessageFragment : Fragment(R.layout.fragment_new_message) {

    private lateinit var binding: FragmentNewMessageBinding
    private val adapter = UsersAdapter()
    private lateinit var currentUser: FirebaseUser

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentNewMessageBinding.bind(view)
        binding.recyclerViewUsers.adapter = adapter
        currentUser = FirebaseAuth.getInstance().currentUser ?: return
        getUsers()
        adapter.itemClickListener = { item, position, _ ->
            findNavController().navigate(
                R.id.chatFragment,
                bundleOf(ChatFragment.RECIPIENTS_ID to item.id)
            )
        }
    }

    private fun getUsers() {
        val request = QueryUsersRequest(
            filter = Filters.`in`("id", listOf(currentUser.uid)),
            offset = 0,
            limit = 100
        )
//        ChatClient.instance().queryUsers(request).enqueue {
//            if (it.isSuccess) {
//                adapter.submitList(it.data())
//            } else {
//                //handle error here
//            }
//        }
        client.queryUsers(request).enqueue { result ->
            if (result is Result.Success) {
                val users: List<User> = result.value
            } else {
                // Handle Result.Failure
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
}