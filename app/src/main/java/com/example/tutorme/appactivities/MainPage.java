package com.example.tutorme.appactivities;

import android.os.Bundle;
import android.provider.ContactsContract;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.tutorme.R;
import com.example.tutorme.profile.ProfileFragment;
import com.example.tutorme.profile.UserViewModel;
import com.example.tutorme.schedule.AppointmentFragment;
import com.example.tutorme.schedule.ChatFragment;
import com.example.tutorme.schedule.SchedulesFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainPage extends AppCompatActivity {
    public String Email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_page);

        UserViewModel userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        // Get email from the intent
        String userEmail = getIntent().getStringExtra("userEmail");
        if (Email == null){
            Email = userEmail;
        }
        userViewModel.setUserEmail(userEmail); // Set email in ViewModel

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            if (item.getItemId() == R.id.navigation_profile) {
                selectedFragment = new ProfileFragment();
            } else if (item.getItemId() == R.id.navigation_schedules) {
                selectedFragment = new SchedulesFragment();
            } else if (item.getItemId() == R.id.navigation_appointment) {
                selectedFragment = new AppointmentFragment();
            } else if (item.getItemId() == R.id.navigation_chat) {
                selectedFragment = new ChatFragment();
            }
            return loadFragment(selectedFragment);
        });

        // Load the default fragment if there is no saved instance state
        if (savedInstanceState == null) {
            bottomNavigationView.setSelectedItemId(R.id.navigation_profile); // Set the default item
        }
    }

    private boolean loadFragment(Fragment fragment) {
        if (fragment != null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit();
            return true;
        }
        return false;
    }
}
