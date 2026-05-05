package com.example.ecobright.firebase;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;

/*
 * AuthHelper handles:
 * - Login
 * - Registration
 * - Logout
 *
 * Keeps Activities clean.
 */
public class AuthHelper {

    private FirebaseAuth firebaseAuthInstance;

    public interface AuthCallback {
        void onSuccess();
        void onFailure(String errorMessage);
    }

    public AuthHelper() {
        firebaseAuthInstance = FirebaseHelper.getFirebaseAuthInstance();
    }

    /*
     * Register new user
     */
    public void registerUserWithEmailAndPassword(String email,
                                                 String password,
                                                 AuthCallback callback) {

        firebaseAuthInstance.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {
                        callback.onSuccess();
                    } else {
                        callback.onFailure(task.getException() != null ?
                                task.getException().getMessage() : "");
                    }
                });
    }

    /*
     * Login existing user
     */
    public void loginUserWithEmailAndPassword(String email,
                                              String password,
                                              AuthCallback callback) {

        firebaseAuthInstance.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {
                        callback.onSuccess();
                    } else {
                        callback.onFailure(task.getException() != null ?
                                task.getException().getMessage() : "");
                    }
                });
    }

    /*
     * Logout user
     */
    public void logoutCurrentUser() {
        firebaseAuthInstance.signOut();
    }
}