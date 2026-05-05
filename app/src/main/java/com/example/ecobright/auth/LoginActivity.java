package com.example.ecobright.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ecobright.MainActivity;
import com.example.ecobright.R;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    // UI Components
    private EditText editTextUserEmail;
    private EditText editTextUserPassword;
    private TextView buttonGoToRegister;

    // Firebase
    private FirebaseAuth firebaseAuthenticationInstance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        firebaseAuthenticationInstance = FirebaseAuth.getInstance();

        initializeAllViews();
        setAllClickListeners();

        if (firebaseAuthenticationInstance.getCurrentUser() != null) {
            openMainActivity();
        }
    }

    private void initializeAllViews() {
        editTextUserEmail = findViewById(R.id.et_login_email);
        editTextUserPassword = findViewById(R.id.et_login_password);
        buttonGoToRegister = findViewById(R.id.tv_go_to_register);

        findViewById(R.id.btn_login).setOnClickListener(v -> performUserLoginProcess());
    }

    private void setAllClickListeners() {
        buttonGoToRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void performUserLoginProcess() {

        String enteredUserEmail = editTextUserEmail.getText().toString().trim();
        String enteredUserPassword = editTextUserPassword.getText().toString().trim();

        if (TextUtils.isEmpty(enteredUserEmail)) {
            editTextUserEmail.setError(getString(R.string.error_email_required));
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(enteredUserEmail).matches()) {
            editTextUserEmail.setError(getString(R.string.error_valid_email_required));
            return;
        }

        if (TextUtils.isEmpty(enteredUserPassword)) {
            editTextUserPassword.setError(getString(R.string.error_password_required));
            return;
        }

        if (enteredUserPassword.length() < 6) {
            editTextUserPassword.setError(getString(R.string.error_password_minimum));
            return;
        }

        firebaseAuthenticationInstance.signInWithEmailAndPassword(enteredUserEmail, enteredUserPassword)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {
                        Toast.makeText(
                                LoginActivity.this,
                                getString(R.string.login_success_message),
                                Toast.LENGTH_SHORT
                        ).show();
                        openMainActivity();
                    } else {
                        String errorMessage = getString(R.string.login_failed_message);
                        if (task.getException() instanceof FirebaseAuthInvalidCredentialsException) {
                            errorMessage = getString(R.string.toast_invalid_email);
                        } else if (task.getException() instanceof FirebaseAuthInvalidUserException) {
                            errorMessage = getString(R.string.login_required_message);
                        } else if (task.getException() != null) {
                            errorMessage = getString(R.string.generic_firebase_error);
                        }

                        Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void openMainActivity() {
        startActivity(new Intent(LoginActivity.this, MainActivity.class));
        finish();
    }
}
