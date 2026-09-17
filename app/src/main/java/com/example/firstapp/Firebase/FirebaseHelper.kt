package com.example.firstapp.Firebase

import android.os.Bundle
import com.google.firebase.analytics.ktx.analytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.ktx.Firebase

object FirebaseHelper {

    val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    val realtimeDb: FirebaseDatabase by lazy { FirebaseDatabase.getInstance() }
    val crashlytics: FirebaseCrashlytics by lazy { FirebaseCrashlytics.getInstance() }

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    val isUserLoggedIn: Boolean
        get() = currentUser != null

    fun logEvent(eventName: String, params: Map<String, Any> = emptyMap()) {
        try {
            val analytics = Firebase.analytics
            val bundle = Bundle()
            params.forEach { (key, value) ->
                bundle.putString(key, value.toString())
            }
            analytics.logEvent(eventName, bundle)
        } catch (e: Exception) {
            crashlytics.recordException(e)
        }
    }

    fun logError(throwable: Throwable) {
        crashlytics.recordException(throwable)
    }
}
