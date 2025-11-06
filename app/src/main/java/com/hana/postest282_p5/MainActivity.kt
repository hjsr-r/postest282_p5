package com.hana.postest282_p5

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.PopupMenu
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.hana.postest282_p5.databinding.ActivityMainBinding
import androidx.core.net.toUri

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val postList = mutableListOf<Post>()
    private lateinit var postAdapter: PostAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        addInitialData()
        setupStoryRecyclerView()
        setupPostRecyclerView()
        binding.fabAdd.setOnClickListener {
            showAddPostFragment(null, -1)
        }
    }

    private fun addInitialData() {
        postList.add(Post("hana", "Liburan ke Italyy",
            "android.resource://$packageName/${R.drawable.italy}".toUri(), R.drawable.profile_1))
        postList.add(Post("jelita", "Foto Profil Baru!",
            "android.resource://$packageName/${R.drawable.profile_2}".toUri(), R.drawable.profile_2))
        postList.add(Post("sari", "Soon to be Professional Programmer!",
            "android.resource://$packageName/${R.drawable.codangcoding}".toUri(), R.drawable.profile_3))
    }

    private fun setupStoryRecyclerView() {
        val stories = listOf(
            Story("hana", R.drawable.profile_1),
            Story("jelita", R.drawable.profile_2),
            Story("sari", R.drawable.profile_3),
            Story("hjs", R.drawable.profile_4),
            Story("hnajsr", R.drawable.profile_5),
            Story("hannuy", R.drawable.profile_6),
            Story("its_hana", R.drawable.profile_7)
        )
        val storyAdapter = StoryAdapter(stories)
        binding.rvStories.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvStories.adapter = storyAdapter
    }

    private fun setupPostRecyclerView() {
        postAdapter = PostAdapter(postList) { post, position ->
            val anchorView = binding.rvPosts.layoutManager
                ?.findViewByPosition(position)
                ?.findViewById<View>(R.id.iv_post_menu)

            if (anchorView != null) {
                showPostMenu(anchorView, post, position)
            }
        }
        binding.rvPosts.layoutManager = LinearLayoutManager(this)
        binding.rvPosts.adapter = postAdapter
    }

    private fun showPostMenu(anchorView: View, post: Post, position: Int) {
        val popupMenu = PopupMenu(this, anchorView)
        popupMenu.menuInflater.inflate(R.menu.post, popupMenu.menu)
        popupMenu.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.menu_edit -> {
                    showAddPostFragment(post, position)
                    true
                }
                R.id.menu_delete -> {
                    postAdapter.deletePost(position)
                    Toast.makeText(this, "Hapus ${post.username}", Toast.LENGTH_SHORT).show()
                    true
                }
                else -> false
            }
        }
        popupMenu.show()
    }
    private fun showAddPostFragment(post: Post?, position: Int) {
        val postFragment = if (post == null) {
            AddPostFragment.newInstance()
        } else {
            AddPostFragment.newInstance(post, position)
        }
        postFragment.onPostSavedListener = { savedPost, savedPosition ->
            if (savedPosition == -1) {
                postAdapter.addPost(savedPost)
                binding.rvPosts.scrollToPosition(0)
            } else {
                postAdapter.editPost(savedPost, savedPosition)
            }
        }
        postFragment.show(supportFragmentManager, "AddPostFragment")
    }
}