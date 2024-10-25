package com.example.tutorme.useraccount;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.tutorme.R;
import com.example.tutorme.appactivities.AppointmentFragment;
import com.example.tutorme.appactivities.ProfileFragment;
import com.example.tutorme.appactivities.SchedulesFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class FragmentActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fragment);

        UserViewModel userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        // Get email from the intent
        String userEmail = getIntent().getStringExtra("userEmail");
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
