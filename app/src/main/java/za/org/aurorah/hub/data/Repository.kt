package za.org.aurorah.hub.data

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

private const val TAG = "AurorahRepo"

// References (Harvard):
// Google (2025) Firebase Authentication on Android. https://firebase.google.com/docs/auth/android/start
// Google (2025) Cloud Firestore: get started. https://firebase.google.com/docs/firestore/quickstart
// Google (2025) Sign in with Google using Credential Manager. https://developer.android.com/identity/sign-in/credential-manager-siwg
/**
 * Single access point to the hosted services:
 *  - Firebase Authentication (email/password + Google single sign-on). Passwords are never stored by the app;
 *    Firebase hashes them server-side (scrypt) and transmits over TLS.
 *  - Cloud Firestore (hosted NoSQL database) for volunteers, needs, donations, news and user profiles.
 */
class Repository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    val uid: String? get() = auth.currentUser?.uid
    val isSignedIn: Boolean get() = auth.currentUser != null

    // ---------- Authentication ----------
    suspend fun register(name: String, email: String, password: String): Result<Unit> = runCatching {
        Log.d(TAG, "register: creating account")
        val res = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        createProfileIfMissing(res.user!!.uid, name.trim(), email.trim())
    }.onFailure { Log.e(TAG, "register failed", it) }

    suspend fun login(email: String, password: String): Result<Unit> = runCatching {
        Log.d(TAG, "login: attempting sign-in")
        auth.signInWithEmailAndPassword(email.trim(), password).await()
        Unit
    }.onFailure { Log.e(TAG, "login failed", it) }

    /** Single sign-on: exchange a Google ID token for a Firebase session. */
    suspend fun signInWithGoogle(idToken: String): Result<Unit> = runCatching {
        Log.d(TAG, "SSO: exchanging Google token")
        val res = auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
        val u = res.user!!
        createProfileIfMissing(u.uid, u.displayName ?: "Aurorah member", u.email ?: "")
    }.onFailure { Log.e(TAG, "SSO failed", it) }

    fun signOut() { Log.d(TAG, "signOut"); auth.signOut() }

    private suspend fun createProfileIfMissing(uid: String, name: String, email: String) {
        val ref = db.collection("users").document(uid)
        if (!ref.get().await().exists()) {
            ref.set(mapOf("fullName" to name, "email" to email, "role" to "member")).await()
        }
    }

    // ---------- Profile / settings ----------
    suspend fun profile(): UserProfile? = runCatching {
        val id = uid ?: return null
        db.collection("users").document(id).get().await().toObject(UserProfile::class.java)
    }.onFailure { Log.e(TAG, "profile load failed", it) }.getOrNull()

    suspend fun updateName(name: String): Result<Unit> = runCatching {
        db.collection("users").document(uid!!).update("fullName", name.trim()).await()
        Unit
    }.onFailure { Log.e(TAG, "updateName failed", it) }

    // ---------- Writes ----------
    suspend fun addVolunteer(v: Volunteer) = write("volunteers", v.copy(ownerUid = uid ?: ""))
    suspend fun addNeed(n: Need) = write("needs", n.copy(ownerUid = uid ?: ""))
    suspend fun addDonation(d: Donation) = write("donations", d.copy(ownerUid = uid ?: ""))

    private suspend fun write(collection: String, data: Any): Result<Unit> = runCatching {
        db.collection(collection).add(data).await()
        Log.d(TAG, "write ok -> $collection")
        Unit
    }.onFailure { Log.e(TAG, "write failed -> $collection", it) }

    // ---------- Reads ----------
    suspend fun news(): List<NewsItem> = read("news", NewsItem::class.java)
        .sortedByDescending { it.date }
    suspend fun volunteers(): List<Volunteer> = read("volunteers", Volunteer::class.java)
    suspend fun needs(): List<Need> = read("needs", Need::class.java)
    suspend fun donations(): List<Donation> = read("donations", Donation::class.java)

    private suspend fun <T : Any> read(collection: String, type: Class<T>): List<T> = runCatching {
        db.collection(collection).get().await().toObjects(type)
    }.onFailure { Log.e(TAG, "read failed <- $collection", it) }.getOrDefault(emptyList())

    /** Admin helper: inserts the simulated records (10 per collection). */
    suspend fun seed(): Result<Unit> = runCatching {
        val batch = db.batch()
        SeedData.users().forEach { batch.set(db.collection("users").document(), it) }
        SeedData.volunteers().forEach { batch.set(db.collection("volunteers").document(), it) }
        SeedData.needs().forEach { batch.set(db.collection("needs").document(), it) }
        SeedData.donations().forEach { batch.set(db.collection("donations").document(), it) }
        SeedData.news().forEach { batch.set(db.collection("news").document(), it) }
        batch.commit().await()
        Log.d(TAG, "seed complete")
        Unit
    }.onFailure { Log.e(TAG, "seed failed", it) }
}
