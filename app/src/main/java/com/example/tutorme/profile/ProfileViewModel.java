package com.example.tutorme.profile;

import androidx.lifecycle.ViewModel;

/**
 * ViewModel to store and manage the user's email address across activity or fragment lifecycle changes.
 */
public class ProfileViewModel extends ViewModel {

    // Field to hold the user's email address
    private String userEmail;

    /**
     * Sets the email address of the user.
     *
     * @param email The email address of the user.
     */
    public void setUserEmail(String email) {
        userEmail = email;
    }

    /**
     * Gets the email address of the user.
     *
     * @return The email address of the user.
     */
    public String getUserEmail() {
        return userEmail;
    }
}
