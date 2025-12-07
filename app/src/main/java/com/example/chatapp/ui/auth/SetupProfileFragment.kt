package com.example.chatapp.ui.auth

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import com.example.chatapp.R
import com.example.chatapp.data.StreamTokenApi
import com.example.chatapp.data.UserExtra
import com.example.chatapp.databinding.FragmentSetupProfileBinding
import com.example.chatapp.ui.chat.ChatActivity
import com.example.chatapp.ui.snackbar
import com.example.chatapp.ui.startNewActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import io.getstream.chat.android.client.ChatClient
import io.getstream.chat.android.models.User

class SetupProfileFragment: Fragment(R.layout.fragment_setup_profile) {
    private lateinit var binding: FragmentSetupProfileBinding
    private lateinit var currentUser: FirebaseUser
    private val streamApi = StreamTokenApi()
    private val tokenProvider = StreamTokenProvider(streamApi)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentSetupProfileBinding.bind(view)
        binding.buttonNext.isEnabled = false
        binding.editTextName.addTextChangedListener {
            binding.buttonNext.isEnabled = it?.isNotEmpty() == true
        }

        currentUser = FirebaseAuth.getInstance().currentUser ?: return

        binding.buttonNext.setOnClickListener {
            setupProfile()
        }
    }
    private fun setupProfile() {
        val user = User(
            currentUser.uid,
            extraData = mutableMapOf(
                UserExtra.NAME to binding.editTextName.text.toString().trim(),
                UserExtra.PHONE to currentUser.phoneNumber!!,
                UserExtra.IMAGE to UserExtra.DEFAULT_AVATAR
            )
        )

        ChatClient
            .instance()
            .connectUser(user, tokenProvider.getTokenProvider(currentUser.uid))
            .enqueue {  result ->
                if(result.isSuccess){
                    //User Connected to the BAckend Successfully
                    requireActivity().startNewActivity(ChatActivity::class.java)
                }else {
                    Log.e("ChatConnection", "Error connecting: ${result.errorOrNull()?.message}")
                    snackbar("Connection failed: ${result.errorOrNull()?.message}")
                }
            }
    }


}