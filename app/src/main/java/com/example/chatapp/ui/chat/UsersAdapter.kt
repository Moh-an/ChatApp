package com.example.chatapp.ui.chat

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import com.example.chatapp.data.UserExtra
import com.example.chatapp.databinding.ItemUserBinding
import com.example.chatapp.ui.base.BaseListAdapter
import io.getstream.chat.android.models.User

class UsersAdapter: BaseListAdapter<User,ItemUserBinding>(Comparator() ) {
    override fun getItemViewBinding(parent: ViewGroup): ItemUserBinding {
        return ItemUserBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
    }



   override fun bindItem(binding: ItemUserBinding, item: User) {
        binding.textViewName.text = item.name
        binding.textViewPhone.text = item.extraData[UserExtra.PHONE].toString()
    }

    class Comparator: DiffUtil.ItemCallback<User>(){
        override fun areItemsTheSame(oldItem: User, newItem: User): Boolean {
            return oldItem == newItem
        }

        override fun areContentsTheSame(oldItem: User, newItem: User): Boolean {
            return oldItem.id == newItem.id
        }

    }
}