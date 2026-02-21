package com.example.talaash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.util.Patterns
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.biometric.BiometricPrompt.PromptInfo
import androidx.core.content.ContextCompat
import androidx.core.view.OnApplyWindowInsetsListener
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth

class SignIn : AppCompatActivity() {
    private var isPasswordVisible = false
    private var mailEt: EditText? = null
    private var passwordEt: EditText? = null
    private var progressBar: ProgressBar? = null
    private var mAuth: FirebaseAuth? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()
        setContentView(R.layout.activity_sign_in)

        mAuth = FirebaseAuth.getInstance()

        // Views
        mailEt = findViewById<EditText>(R.id.email)
        passwordEt = findViewById<EditText>(R.id.password)
        progressBar = findViewById<ProgressBar>(R.id.bar)
        val registerBtn = findViewById<RelativeLayout>(R.id.sign_up)
        val loginBtn = findViewById<TextView>(R.id.login)
        val showPassword = findViewById<ImageView>(R.id.show_pass)
        val fingerPrint = findViewById<ImageView>(R.id.finger)


        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById<View?>(R.id.main),
            OnApplyWindowInsetsListener { v: View?, insets: WindowInsetsCompat? ->
                val systemBars = insets!!.getInsets(WindowInsetsCompat.Type.systemBars())
                v!!.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            })


        registerBtn.setOnClickListener(View.OnClickListener { v: View? ->
            startActivity(Intent(this@SignIn, Register::class.java))
            finish()
        })


        loginBtn.setOnClickListener(View.OnClickListener { v: View? -> validateAndLogin() })


        showPassword.setOnClickListener(View.OnClickListener { view: View? ->
            if (isPasswordVisible) {
                showPassword.setImageResource(R.drawable.eye_close)
                passwordEt!!.setInputType(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
            } else {
                showPassword.setImageResource(R.drawable.eye_open)
                passwordEt!!.setInputType(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD)
            }
            isPasswordVisible = !isPasswordVisible
            passwordEt!!.setSelection(passwordEt!!.length())
        })

        fingerPrint.setOnClickListener(View.OnClickListener { v: View? ->
            val prefs = getSharedPreferences(SHARED_PREFS, MODE_PRIVATE)
            val isRegistered = prefs.getBoolean("isRegistered", false)
            if (isRegistered) {
                handleBiometricAuthentication()
            } else {
                Toast.makeText(this, "Register first to enable biometric login", Toast.LENGTH_SHORT)
                    .show()
            }
        })
    }

    private fun validateAndLogin() {
        val email = mailEt!!.getText().toString().trim { it <= ' ' }
        val password = passwordEt!!.getText().toString().trim { it <= ' ' }

        if (!validateInputs(email, password)) return

        progressBar!!.setVisibility(ProgressBar.VISIBLE)


        mAuth!!.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(OnCompleteListener { task: Task<AuthResult?>? ->
                progressBar!!.setVisibility(ProgressBar.GONE)
                if (task!!.isSuccessful()) {
                    val user = mAuth!!.getCurrentUser()


                    val prefs = getSharedPreferences(SHARED_PREFS, MODE_PRIVATE)
                    val name: String = prefs.getString("name", "")!!
                    val editor = prefs.edit()
                    editor.putString("email", email)
                    editor.putString("name", name)
                    editor.apply()

                    Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show()

                    startActivity(Intent(this@SignIn, MainActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(
                        this,
                        "Login Failed: " + task.getException()!!.message,
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    private fun validateInputs(email: String, password: String): Boolean {
        if (email.isEmpty()) {
            mailEt!!.setError("Enter your email")
            return false
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches() || !email.endsWith("@umt.edu.pk")) {
            mailEt!!.setError("Enter a valid UMT email")
            return false
        }
        if (password.isEmpty() || password.length < 6) {
            passwordEt!!.setError("Password must be at least 6 characters")
            return false
        }
        return true
    }


    @SuppressLint("SwitchIntDef")
    fun handleBiometricAuthentication() {
        val biometricManager = BiometricManager.from(this)
        when (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)) {
            BiometricManager.BIOMETRIC_SUCCESS -> {
                val biometricPrompt = this.prompt
                val promptInfo = PromptInfo.Builder()
                    .setTitle("Please Verify")
                    .setDescription("Authentication is required to proceed")
                    .setNegativeButtonText("Cancel")
                    .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                    .build()
                biometricPrompt.authenticate(promptInfo)
            }

            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> notifyUser("Biometric authentication not supported on this device.")
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> notifyUser("Biometric authentication is currently unavailable.")
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> notifyUser("No biometric credentials are currently enrolled.")
        }
    }

    private val prompt: BiometricPrompt
        get() {
            val executor = ContextCompat.getMainExecutor(this)
            val callback: BiometricPrompt.AuthenticationCallback =
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationError(
                        errorCode: Int,
                        errString: CharSequence
                    ) {
                        super.onAuthenticationError(errorCode, errString)
                        notifyUser(errString.toString())
                    }

                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        super.onAuthenticationSucceeded(result)
                        notifyUser("Authentication successful")
                        startActivity(Intent(this@SignIn, MainActivity::class.java))
                        finish()
                        onBackPressed()
                    }

                    override fun onAuthenticationFailed() {
                        super.onAuthenticationFailed()
                        notifyUser("Authentication Failed")
                    }
                }
            return BiometricPrompt(this, executor, callback)
        }

    private fun notifyUser(message: String?) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val SHARED_PREFS = "user_prefs"
    }
}
