package com.example.tutorme.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.tutorme.R;

public class TutorFragment extends Fragment {

    private TutorViewModel mViewModel;

    String tutorName, tutorEmail;

    TextView tutorNameTv, tutorEmailTv;
    ImageView tutorCoverV, tutorProfilePicV;


    public static TutorFragment newInstance() {
        return new TutorFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tutor_profile, container, false);

    }

    public void initializeUI(View view){


    }
}