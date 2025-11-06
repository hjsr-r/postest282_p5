package com.hana.postest282_p5

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.DialogFragment
import com.hana.postest282_p5.databinding.TambahPostBinding

class AddPostFragment : DialogFragment() {
    private var _binding: TambahPostBinding? = null
    private val binding get() = _binding!!
    private var selectedImageUri: Uri? = null
    private var editingPost: Post? = null
    private var editingPostPosition: Int = -1
    var onPostSavedListener: ((Post, Int) -> Unit)? = null
    private val galleryLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                selectedImageUri = it
                binding.ivImagePreview.setImageURI(it)
                binding.previewCard.isVisible = true
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = TambahPostBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        arguments?.let {
            editingPost = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                it.getParcelable(ARG_POST, Post::class.java)
            } else {
                @Suppress("DEPRECATION")
                it.getParcelable(ARG_POST)
            }
            editingPostPosition = it.getInt(ARG_POSITION, -1)
        }
        if (editingPost != null) {
            setupEditMode()
        } else {
            setupAddMode()
        }
        binding.btnAddImage.setOnClickListener {
            galleryLauncher.launch("image/*")
        }
        binding.btnSave.setOnClickListener {
            savePost()
        }
    }

    override fun onStart() {
        super.onStart()

        val dialog = dialog
        if (dialog != null) {
            val window = dialog.window
            if (window != null) {
                val width = (resources.displayMetrics.widthPixels * 0.90).toInt()
                window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)
            }
        }
    }

    private fun setupEditMode() {
        binding.tvTitle.text = "Edit Post"
        binding.btnSave.text = "Update"
        binding.tvBuatPostBaru.isVisible = true
        editingPost?.let { post ->
            binding.etUsername.setText(post.username)
            binding.etCaption.setText(post.caption)
            binding.ivImagePreview.setImageURI(post.postImageUri)
            binding.previewCard.isVisible = true
            selectedImageUri = post.postImageUri
        }
    }

    private fun setupAddMode() {
        binding.tvTitle.text = "Tambah Post Baru"
        binding.btnSave.text = "Simpan"
        binding.tvBuatPostBaru.isVisible = false
    }

    private fun savePost() {
        val username = binding.etUsername.text.toString().trim()
        val caption = binding.etCaption.text.toString().trim()

        if (username.isEmpty() || caption.isEmpty() || selectedImageUri == null) {
            Toast.makeText(context, "Isi semua kolom dulu", Toast.LENGTH_SHORT).show()
            return
        }

        val newPost = Post(
            id = editingPost?.id ?: System.currentTimeMillis(),
            username = username,
            caption = caption,
            postImageUri = selectedImageUri!!,
            profileImageResId = R.drawable.profile_3
        )
        onPostSavedListener?.invoke(newPost, editingPostPosition)
        Toast.makeText(context, if(editingPostPosition == -1) "Post ditambahkan" else "Post diperbarui", Toast.LENGTH_SHORT).show()
        dismiss()
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
    companion object {
        private const val ARG_POST = "arg_post"
        private const val ARG_POSITION = "arg_position"
        fun newInstance(): AddPostFragment {
            return AddPostFragment()
        }
        fun newInstance(post: Post, position: Int): AddPostFragment {
            val fragment = AddPostFragment()
            fragment.arguments = Bundle().apply {
                putParcelable(ARG_POST, post)
                putInt(ARG_POSITION, position)
            }
            return fragment
        }
    }
}