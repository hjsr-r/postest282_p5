package com.hana.postest282_p5

import android.net.Uri
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Post(
    val username: String,
    val caption: String,
    val postImageUri: Uri,
    val profileImageResId: Int,
    val id: Long = System.currentTimeMillis()
) : Parcelable