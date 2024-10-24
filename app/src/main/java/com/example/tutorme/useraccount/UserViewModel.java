package com.example.tutorme.useraccount;

import androidx.lifecycle.ViewModel;

public class UserViewModel extends ViewModel {
    private String userEmail;

    public void setUserEmail(String email) {
        userEmail = email;
    }

    public String getUserEmail() {
        return userEmail;
    }
}