package com.ims.app.data.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.ims.app.data.model.AppUser
import com.ims.app.data.model.UserRole
import kotlinx.coroutines.tasks.await

class FirebaseAuthService(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    suspend fun signInWithEmail(
        email: String,
        password: String
    ): AppUser {
        val credentials = auth.signInWithEmailAndPassword(email.trim(), password).await()
        val uid = credentials.user?.uid ?: error("Firebase Auth sign-in failed.")
        return loadProfile(uid)
    }

    suspend fun signInWithRole(
        email: String,
        password: String,
        expectedRole: UserRole
    ): AppUser {
        val profile = signInWithEmail(email, password)
        if (profile.role.uppercase() != expectedRole.name) {
            auth.signOut()
            error("Signed-in role ${profile.role} does not match ${expectedRole.name}.")
        }
        return profile
    }

    suspend fun registerUser(
        email: String,
        password: String,
        displayName: String,
        role: UserRole,
        rollNo: String? = null
    ): AppUser {
        val credentials = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val uid = credentials.user?.uid ?: error("Firebase Auth registration failed.")
        val profile = AppUser(
            uid = uid,
            email = email.trim(),
            displayName = displayName.trim(),
            role = role.name,
            rollNo = rollNo?.trim().takeUnless { it.isNullOrBlank() }
        )
        firestore.collection(FirebaseCollections.USERS)
            .document(uid)
            .set(profile)
            .await()
        return profile
    }

    suspend fun loadProfile(uid: String = currentUid() ?: error("No Firebase user is signed in.")): AppUser {
        val snapshot = firestore.collection(FirebaseCollections.USERS)
            .document(uid)
            .get()
            .await()

        val profile = snapshot.toObject(AppUser::class.java)
        if (profile != null) return profile

        val email = auth.currentUser?.email.orEmpty()
        return AppUser(
            uid = uid,
            email = email,
            displayName = auth.currentUser?.displayName.orEmpty(),
            role = UserRole.STUDENT.name
        )
    }

    suspend fun upsertProfile(profile: AppUser) {
        val uid = profile.uid.ifBlank { auth.currentUser?.uid.orEmpty() }
        require(uid.isNotBlank()) { "Cannot save Firebase user profile without a uid." }
        firestore.collection(FirebaseCollections.USERS)
            .document(uid)
            .set(profile.copy(uid = uid))
            .await()
    }

    fun currentUid(): String? = auth.currentUser?.uid

    fun signOut() {
        auth.signOut()
    }
}
