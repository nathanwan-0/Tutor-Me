package com.example.tutorme.profile;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.tutorme.R;
import com.example.tutorme.account.ApplicationActivity;
import com.example.tutorme.account.LoginActivity;
import com.example.tutorme.account.adminActivity;
import com.example.tutorme.database.UserManager;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * ProfileFragment displays and manages user profile information including name, role, profile picture,
 * and provides options for logout, admin view, and applying for tutor roles.
 */
public class ProfileFragment extends Fragment {

    public static final int PICK_IMAGE = -1;
    private TextView textViewRole, textViewName, textViewEmail;
    private String userEmail;
    private Button applyButton, logoutButton, adminButton;
    private ActivityResultLauncher<Intent> pickImageLauncher;
    private ImageView profileImageView;
    private int userId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_user_profile, container, false);

        // Adjust view padding based on system insets
        ViewCompat.setOnApplyWindowInsetsListener(view.findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initializeUserEmail();
        initializeUIComponents(view);
        showUserProfile();
        setupLogoutButton();
        setupAdminActivityButton();
        loadProfilePicture();
        setupApplyButton();

        return view;
    }

    /**
     * Initializes user email by retrieving it from the ViewModel if not already set.
     */
    private void initializeUserEmail() {
        if (userEmail == null) {
            UserViewModel userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
            Log.d("ProfileFragment", "Initializing User Email");
            userEmail = userViewModel.getUserEmail();
        }
        Log.d("ProfileFragment", "User Email: " + userEmail);
    }

    /**
     * Links UI components to their corresponding IDs.
     *
     * @param view The root view of the fragment layout.
     */
    private void initializeUIComponents(View view) {
        textViewRole = view.findViewById(R.id.textView_Role);
        textViewName = view.findViewById(R.id.textView_show_full_name);
        textViewEmail = view.findViewById(R.id.textView_show_email);
        logoutButton = view.findViewById(R.id.logoutButton);
        adminButton = view.findViewById(R.id.view_admin);
        applyButton = view.findViewById(R.id.applyButton);
        profileImageView = view.findViewById(R.id.imageView_profile_dp);
    }

    /**
     * Loads the user's profile picture from the database or launches the image picker for a new selection.
     */
    private void loadProfilePicture() {
        String profilePicturePath = UserManager.getProfInfo(userEmail)[4];
        if (profilePicturePath != null) {
            profileImageView.setImageURI(Uri.parse(profilePicturePath));
        }

        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    Log.d("ProfileFragment", "Result Code: " + result.getResultCode());
                    if (result.getResultCode() == PICK_IMAGE && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (imageUri != null) {
                            updateProfilePicture(imageUri);
                        }
                    }
                }
        );

        onProfilePictureClick();
    }

    /**
     * Sets an OnClickListener on the profile picture to launch an image picker for selecting a new profile picture.
     */
    private void onProfilePictureClick() {
        profileImageView.setOnClickListener(v -> {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            pickImageLauncher.launch(Intent.createChooser(intent, "Select Picture"));
        });
    }

    /**
     * Copies the selected image URI to the app's storage directory.
     *
     * @param originalUri The URI of the selected image.
     * @param context The context of the app.
     * @return The URI of the copied file within the app storage.
     * @throws IOException If an error occurs during the copy process.
     */
    public Uri copyToAppStorage(Uri originalUri, Context context) throws IOException {
        InputStream inputStream = context.getContentResolver().openInputStream(originalUri);
        File destinationFile = new File(context.getFilesDir(), "profile_image_" + System.currentTimeMillis() + ".jpg");
        FileOutputStream outputStream = new FileOutputStream(destinationFile);

        byte[] buffer = new byte[1024];
        int length;
        while (true) {
            assert inputStream != null;
            if (!((length = inputStream.read(buffer)) > 0)) break;
            outputStream.write(buffer, 0, length);
        }

        inputStream.close();
        outputStream.close();

        return Uri.fromFile(destinationFile);
    }

    /**
     * Displays user profile information such as role, name, and email.
     */
    private void showUserProfile() {
        String[] userInfo = UserManager.getProfInfo(userEmail);
        userId = Integer.parseInt(userInfo[0]);
        String name = userInfo[1] + " " + userInfo[2];
        String role = resolveUserRole(userInfo[3]);
        int roleCode = Integer.parseInt(userInfo[3]);

        setupButtonsForRole(roleCode);

        textViewRole.setText(role);
        textViewName.setText(name);
        textViewEmail.setText(userEmail);
    }

    /**
     * Resolves the user role based on the role code.
     *
     * @param roleCode The role code from the database.
     * @return The user role as a string.
     */
    private String resolveUserRole(String roleCode) {
        switch (roleCode) {
            case "0":
                return "Student";
            case "1":
                return "Tutor";
            case "2":
                return "Admin";
            default:
                return "No Role Assigned";
        }
    }

    /**
     * Sets up visibility and actions of apply and admin buttons based on the user's role.
     *
     * @param roleCode The role code of the user.
     */
    private void setupButtonsForRole(int roleCode) {
        if (roleCode == 0) {
            applyButton.setVisibility(View.VISIBLE);
            adminButton.setVisibility(View.GONE);
        } else if (roleCode == 2) {
            adminButton.setVisibility(View.VISIBLE);
            applyButton.setVisibility(View.GONE);
        } else {
            adminButton.setVisibility(View.GONE);
            applyButton.setVisibility(View.GONE);
        }
    }

    /**
     * Sets up the logout button to navigate the user to the LoginActivity.
     */
    private void setupLogoutButton() {
        logoutButton.setOnClickListener(view -> {
            Intent intent = new Intent(getContext(), LoginActivity.class);
            startActivity(intent);
        });
    }

    /**
     * Sets up the apply activity button to navigate the user to the ApplyActivity if they are a student.
     */
    private void setupApplyButton() {
        applyButton.setOnClickListener(view -> {
            Intent intent = new Intent(getContext(), ApplicationActivity.class);
            intent.putExtra("userId", userId);
            intent.putExtra("Email", userEmail);
            startActivity(intent);
        });
    }

    /**
     * Sets up the admin activity button to navigate the user to the adminActivity if they are an admin.
     */
    private void setupAdminActivityButton() {
        adminButton.setOnClickListener(view -> {
            Intent intent = new Intent(getContext(), adminActivity.class);
            intent.putExtra("Email", userEmail);
            startActivity(intent);
        });
    }

    /**
     * Updates the profile picture by saving the selected image to app storage and setting it in the ImageView.
     *
     * @param imageUri The URI of the selected image.
     */
    private void updateProfilePicture(Uri imageUri) {
        profileImageView.setImageURI(imageUri);
        profileImageView.setBackground(null);
        try {
            Uri newUri = copyToAppStorage(imageUri, requireContext());
            UserManager.setProfPic(userEmail, newUri.toString());
        } catch (IOException e) {
            Log.e("ProfileFragment", "Error saving profile picture", e);
        }
    }
}
