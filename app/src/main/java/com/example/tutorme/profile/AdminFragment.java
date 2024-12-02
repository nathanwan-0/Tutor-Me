package com.example.tutorme.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tutorme.R;
import com.example.tutorme.adapter.userProfileAdapter;
import com.example.tutorme.database.UserManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AdminFragment extends Fragment {

    private List<Map<String, String>> usersList;
    private userProfileAdapter userProfileAdapter;

    private RecyclerView recyclerViewUsers;

    private String receiverUserId;


    /**
     * @param savedInstanceState If the fragment is being re-created from
     *                           a previous saved state, this is the state.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_users_list, container, false);

        initializeUI(view);

        listAllUsers();

        return view;

    }

    /**
     * Initializes UI components and database handler.
     *
     * @param view The root view of the fragment's layout.
     */
    private void initializeUI(View view) {
        recyclerViewUsers = view.findViewById(R.id.recyclerViewUsers);

        usersList = new ArrayList<>();

        userProfileAdapter = new userProfileAdapter(getContext(), usersList, this::loadUserProfile);
        recyclerViewUsers.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewUsers.setAdapter(userProfileAdapter);


    }

    private void listAllUsers() {
        List<Integer> allUsers = UserManager.getAllUsers();
        for (Integer userId : allUsers) {
            Map<String, String> user = UserManager.getUserById(userId);
            usersList.add(user);
        }

        if (userProfileAdapter != null) {
            userProfileAdapter.notifyDataSetChanged();
        }
    }


    private void loadUserProfile(String receiverUserId) {
        this.receiverUserId = receiverUserId;

        // Pass the userId to fragment_tutor_profile
        Fragment fragment = new TutorProfileFragment();
        Bundle bundle = new Bundle();
        bundle.putString("userId", receiverUserId);
        fragment.setArguments(bundle);

        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.main, fragment)
                .addToBackStack(null)
                .commit();

    }
}
