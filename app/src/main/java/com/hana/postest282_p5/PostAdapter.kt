package com.hana.postest282_p5

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.hana.postest282_p5.databinding.LayoutPostBinding
import com.hana.postest282_p5.Post

class PostAdapter(
    private val postList: MutableList<Post>,
    private val onMenuClickListener: (Post, Int) -> Unit
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    class PostViewHolder(private val binding: LayoutPostBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(post: Post, onMenuClickListener: (Post, Int) -> Unit) {
            binding.tvPostUsername.text = post.username
            binding.tvPostCaption.text = post.caption
            binding.ivPostProfile.setImageResource(post.profileImageResId)
            binding.ivPostImage.setImageURI(post.postImageUri)
            binding.ivPostMenu.setOnClickListener {
                onMenuClickListener(post, adapterPosition)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = LayoutPostBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PostViewHolder(binding)
    }
    override fun getItemCount(): Int = postList.size
    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        holder.bind(postList[position], onMenuClickListener)
    }
    fun addPost(post: Post) {
        postList.add(0, post)
        notifyItemInserted(0)
    }
    fun deletePost(position: Int) {
        postList.removeAt(position)
        notifyItemRemoved(position)
    }
    fun editPost(post: Post, position: Int) {
        postList[position] = post
        notifyItemChanged(position)
    }
}