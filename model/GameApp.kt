package com.asimofficial.gameutility.model

import android.graphics.drawable.Drawable

data class GameApp(
    val packageName: String,
    val appName: String,
    val icon: Drawable,
    val isManuallyAdded: Boolean = false
)