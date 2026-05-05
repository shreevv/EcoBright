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
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class RegisterActivity extends AppCompatActivity {

    private static final String NODE_USERS = "users";
    private static final String NODE_PROFILE = "profile";
    private static final String FIELD_NAME = "name";
    private static final String FIELD_EMAIL = "email";
    private static final String FIELD_CREATED_AT = "createdAt";

    private EditText editTextUserName, editTextUserEmail, editTextUserPassword, editTextUserConfirmPassword;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        firebaseAuth = FirebaseAuth.getInstance();

        editTextUserName = findViewById(R.id.et_register_name);
        editTextUserEmail = findViewById(R.id.et_register_email);
        editTextUserPassword = findViewById(R.id.et_register_password);
        editTextUserConfirmPassword = findViewById(R.id.et_register_confirm_password);

        findViewById(R.id.btn_register).setOnClickListener(view -> registerUser());

        TextView goToLogin = findViewById(R.id.tv_go_to_login);
        goToLogin.setOnClickListener(view -> finish());
    }

    private void registerUser() {
        String name = editTextUserName.getText().toString().trim();
        String email = editTextUserEmail.getText().toString().trim();
        String password = editTextUserPassword.getText().toString().trim();
        String confirmPassword = editTextUserConfirmPassword.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            editTextUserName.setError(getString(R.string.error_name_required));
            return;
        }

        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editTextUserEmail.setError(getString(R.string.error_valid_email_required));
            return;
        }

        if (TextUtils.isEmpty(password)) {
            editTextUserPassword.setError(getString(R.string.error_password_required));
            return;
        }

        if (password.length() < 6) {
            editTextUserPassword.setError(getString(R.string.error_password_minimum));
            return;
        }

        if (!password.equals(confirmPassword)) {
            editTextUserConfirmPassword.setError(getString(R.string.error_password_not_match));
            return;
        }

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        String errorMessage = getString(R.string.registration_failed_message);
                        if (task.getException() instanceof FirebaseAuthInvalidCredentialsException) {
                            errorMessage = getString(R.string.toast_invalid_email);
                        } else if (task.getException() instanceof FirebaseAuthWeakPasswordException) {
                            errorMessage = getString(R.string.toast_weak_password);
                        } else if (task.getException() != null) {
                            errorMessage = getString(R.string.generic_firebase_error);
                        }

                        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
                        return;
                    }

                    FirebaseUser user = firebaseAuth.getCurrentUser();

                    if (user == null) {
                        Toast.makeText(this, getString(R.string.login_required_message), Toast.LENGTH_LONG).show();
                        return;
                    }

                    HashMap<String, Object> profile = new HashMap<>();
                    profile.put(FIELD_NAME, name);
                    profile.put(FIELD_EMAIL, email);
                    profile.put(FIELD_CREATED_AT, System.currentTimeMillis());

                    FirebaseDatabase.getInstance()
                            .getReference(NODE_USERS)
                            .child(user.getUid())
                            .child(NODE_PROFILE)
                            .setValue(profile)
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(
                                        this,
                                        getString(R.string.registration_success_message),
                                        Toast.LENGTH_SHORT
                                ).show();
                                startActivity(new Intent(this, MainActivity.class));
                                finish();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, getString(R.string.toast_profile_save_failed), Toast.LENGTH_LONG).show()
                            );
                })
                ;
    }
}
