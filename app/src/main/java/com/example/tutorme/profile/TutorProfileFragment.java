package com.example.tutorme.profile;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.tutorme.R;

public class TutorProfileFragment extends Fragment {

    private String userId;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tutor_profile, container, false);

        if (getArguments() != null) {
            userId = getArguments().getString("userId");
        }

//        TextView userIdTextView = view.findViewById(R.id.userIdTextView);
//        userIdTextView.setText("User ID: " + userId);

        return view;
    }
}
