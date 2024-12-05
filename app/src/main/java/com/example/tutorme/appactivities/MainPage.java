package com.example.tutorme.appactivities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.DisplayMetrics;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.tutorme.R;
import com.example.tutorme.database.ManagerManager;
import com.example.tutorme.database.UserManager;
import com.example.tutorme.profile.AdminFragment;
import com.example.tutorme.profile.ChatFragment;
import com.example.tutorme.profile.ProfileFragment;
import com.example.tutorme.profile.ProfileViewModel;
import com.example.tutorme.schedule.AppointmentFragment;
import com.example.tutorme.schedule.SchedulesFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Objects;

/**
 * MainPage activity serves as the main activity with a bottom navigation view,
 * allowing users to navigate between Profile, Schedules, Appointment, and Chat fragments.
 */
public class MainPage extends AppCompatActivity {

    public String Email;
    private Handler handler;
    private Runnable keyboardVisibilityRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_page);

        initializeViewModel();
        setupBottomNavigation();

        // Load the default fragment if there is no saved instance state
        if (savedInstanceState == null) {
            setDefaultFragment();
        }

        Intent mintent = getIntent();
        String previousActivity= mintent.getStringExtra("FROM_ACTIVITY");
        if (Objects.equals(previousActivity, "A")){
        super.onResume();
        setAppointmentFragment();
        }

        ManagerManager.initializeAll(this);

        // Start checking the keyboard visibility periodically
        startKeyboardVisibilityCheck();

    }

    /**
     * Initializes the ProfileViewModel and sets the user email if not already set.
     */
    private void initializeViewModel() {
        ProfileViewModel profileViewModel = new ViewModelProvider(this).get(ProfileViewModel.class);
        String userEmail = getIntent().getStringExtra("userEmail");
        if (Email == null) {
            Email = userEmail;
        }
        profileViewModel.setUserEmail(userEmail);
    }

    /**
     * Sets up the bottom navigation view and item selection listener
     * to load the appropriate fragment based on user selection.
     */
    private void setupBottomNavigation() {
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);

        int roleCOde = Integer.parseInt(UserManager.getProfInfo(Email)[3]);

        // Hide the admin navigation item if the user is not an admin
        if (roleCOde == 0 || roleCOde == 1) {
            bottomNavigationView.getMenu().removeItem(R.id.navigation_admin);
        } else {
            bottomNavigationView.getMenu().removeItem(R.id.navigation_chat);
        }

        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = getFragmentForMenuItem(item.getItemId());
            return loadFragment(selectedFragment);
        });
    }
    /**
     * Returns the appropriate Fragment based on the selected menu item.
     *
     * @param itemId the ID of the selected menu item
     * @return the Fragment to load
     */
    private Fragment getFragmentForMenuItem(int itemId) {
        if (itemId == R.id.navigation_profile) {
            return new ProfileFragment();
        } else if (itemId == R.id.navigation_schedules) {
            return new SchedulesFragment();
        } else if (itemId == R.id.navigation_appointment) {
            return new AppointmentFragment();
        } else if (itemId == R.id.navigation_chat) {
            return new ChatFragment();
        } else if (itemId == R.id.navigation_admin) {
            return new AdminFragment();
        }
        return null;
    }

    /**
     * Sets the default selected item in the bottom navigation view to Profile.
     */
    private void setDefaultFragment() {
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.navigation_profile);
    }
//    @Override
//    public void onResume(){
//        super.onResume();
//        setAppointmentFragment();
//
//    }

    private void setAppointmentFragment() {
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.navigation_appointment);
    }

    /**
     * Loads the specified fragment into the fragment container.
     *
     * @param fragment the Fragment to load
     * @return true if the fragment was loaded successfully, false otherwise
     */
    private boolean loadFragment(Fragment fragment) {
        if (fragment != null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit();
            return true;
        }
        return false;
    }

    /**
     * Starts the periodic check for keyboard visibility.
     */
    private void startKeyboardVisibilityCheck() {
        handler = new Handler();

        // Runnable to check keyboard visibility every 1 second
        keyboardVisibilityRunnable = new Runnable() {
            @Override
            public void run() {
                checkKeyboardVisibility();
                handler.postDelayed(this, 500); // Repeat every 1 second
            }
        };

        // Start the first check
        handler.post(keyboardVisibilityRunnable);
    }

    /**
     * Checks the keyboard visibility by comparing screen height and visible height.
     */
    private void checkKeyboardVisibility() {
        // Get screen height
        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int screenHeight = displayMetrics.heightPixels;

        // Get visible height of the root view
        View rootView = findViewById(android.R.id.content);
        int visibleHeight = rootView.getHeight();

        // Calculate keyboard height
        int keyboardHeight = screenHeight - visibleHeight;

        // Set threshold to detect keyboard visibility
        int threshold = 200; // You can adjust this value as needed

        // Show or hide bottom navigation based on keyboard visibility
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        if (keyboardHeight > threshold) {
            bottomNavigationView.setVisibility(View.GONE); // Keyboard is visible, hide BottomNavigationView
        } else {
            bottomNavigationView.setVisibility(View.VISIBLE); // Keyboard is not visible, show BottomNavigationView
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // Stop the periodic check when the activity is destroyed
        if (handler != null && keyboardVisibilityRunnable != null) {
            handler.removeCallbacks(keyboardVisibilityRunnable);
        }
    }
}
