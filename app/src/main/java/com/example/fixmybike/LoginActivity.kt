package com.example.fixmybike

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.lifecycleScope
import com.example.fixmybike.databinding.ActivityLoginBinding // <-- Sesuaikan dengan nama layout Anda
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
// Hapus import Firestore karena tidak dipakai
// import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var credentialManager: CredentialManager
    private lateinit var auth: FirebaseAuth
    // Hapus db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        credentialManager = CredentialManager.create(this)
        auth = FirebaseAuth.getInstance()
        // Hapus db = FirebaseFirestore.getInstance()

        // Cek dulu apakah sudah login
        if (isAuthenticated()) {
            // Jika sudah login, langsung lempar ke PilihRoleActivity
            startActivity(Intent(this, PilihRoleActivity::class.java))
            finish()
        }

        registerEvent()
    }

    private fun registerEvent() {
        binding.btnLogin.setOnClickListener {
            lifecycleScope.launch {
                val request = prepareRequest()
                loginByGoogle(request)
            }
        }
    }

    private fun prepareRequest(): GetCredentialRequest {
        val serverClientId = getString(R.string.default_web_client_id)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(serverClientId)
            .build()

        return GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
    }

    private suspend fun loginByGoogle(request: GetCredentialRequest) {
        try {
            val result = credentialManager.getCredential(context = this, request = request)
            val credential = result.credential
            val idToken = GoogleIdTokenCredential.createFrom(credential.data)
            firebaseLoginCallback(idToken.idToken)
        } catch (exc: NoCredentialException) {
            Toast.makeText(this, "Login gagal: Tidak ada kredensial.", Toast.LENGTH_LONG).show()
        } catch (exc: Exception) {
            Toast.makeText(this, "Login gagal: ${exc.message}", Toast.LENGTH_LONG).show()
        }
    }

    // --- INI ADALAH FUNGSI YANG DIPERBAIKI ---
    private fun firebaseLoginCallback(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)

        // ▼▼▼ DI SINI MASALAH AKAN TERJADI ▼▼▼
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Login Google Berhasil!", Toast.LENGTH_SHORT).show()

                    // Langsung pindah ke halaman PilihRoleActivity
                    startActivity(Intent(this, PilihRoleActivity::class.java))
                    finish()

                    // KITA HAPUS SEMUA KODE 'db.collection("users")...' DARI SINI

                } else {
                    // Login Firebase Gagal
                    Toast.makeText(this, "Login Firebase Gagal: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun isAuthenticated(): Boolean = auth.currentUser != null

    // HAPUS FUNGSI 'checkUserRole', 'goToMainActivity', dan 'goToAdminActivity'
    // KARENA SUDAH TIDAK DIPAKAI LAGI
}