package com.asimofficial.gameutility

import android.app.Application
import com.google.firebase.FirebaseApp

class ASIMApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        FirebaseApp.initializeApp(this)
    }
}