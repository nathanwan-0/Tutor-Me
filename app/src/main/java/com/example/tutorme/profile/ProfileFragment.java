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
import android.widget.Toast;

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
import com.example.tutorme.account.LoginActivity;
import com.example.tutorme.account.adminActivity;
import com.example.tutorme.database.DBHandler;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class ProfileFragment extends Fragment {

    public static final int PICK_IMAGE = -1;
    private TextView textViewRole, textViewName, textViewEmail;
    public String Email;
    private DBHandler dbHandler;
    private Button applyButton, logoutButton, adminButton;
    private ActivityResultLauncher<Intent> pickImageLauncher;
    private ImageView profileImageView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_user_profile, container, false);

        ViewCompat.setOnApplyWindowInsetsListener(view.findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //UserViewModel userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        if (Email == null) {
            UserViewModel userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
            Log.d("ProfileFragment", "OKI");
            Email = userViewModel.getUserEmail(); // Retrieve email from ViewModel
        }
        Log.d("ProfileFragment", "User Email: " + Email); // Log for debugging

        // Link the TextViews to their corresponding IDs
        textViewRole = view.findViewById(R.id.textView_Role);
        textViewName = view.findViewById(R.id.textView_show_full_name);
        textViewEmail = view.findViewById(R.id.textView_show_email);

        logoutButton = view.findViewById(R.id.logoutButton);
        adminButton = view.findViewById(R.id.view_admin);

        applyButton = view.findViewById(R.id.applyButton);

        dbHandler = new DBHandler(getContext());
        profileImageView = view.findViewById(R.id.imageView_profile_dp);


        showUserProfile();
        logoutButton();
        adminActivity();
        loadProfPic();

        return view;
    }

    private void loadProfPic() {
        String profPic = dbHandler.getProfInfo(Email)[4];

        if (profPic != null){
            profileImageView.setImageURI(Uri.parse(profPic));
        }

        pickImageLauncher = registerForActivityResult(

            new ActivityResultContracts.StartActivityForResult(),

            result -> {
                Log.d("ProfileFragment", "Result Code: "+result.getResultCode() );
                if (result.getResultCode() == PICK_IMAGE && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    Log.d("ProfileFragment", "Selected Image URI: " + imageUri);

                    if (imageUri != null) {
                        profileImageView.setImageURI(imageUri);
                        profileImageView.setBackground(null);
                        try {
                            Uri newUri = copyToAppStorage(imageUri, requireContext());
                            String uriString = newUri.toString();
                            dbHandler.setProfPic(Email, uriString);

                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    }
                }
            }
        );

        onProfilePictureClick();
    }

    public void onProfilePictureClick() {
        profileImageView.setOnClickListener(v -> {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.setAction(Intent.ACTION_GET_CONTENT);

            pickImageLauncher.launch(Intent.createChooser(intent, "Select Picture"));
        });
    }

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

    private void showUserProfile() {
        String[] userInfo = dbHandler.getProfInfo(Email);
        int userid = Integer.parseInt(userInfo[0]);
        String name = userInfo[1] + " " + userInfo[2];
        String role = userInfo[3];
        int numRole = Integer.parseInt(role);

        if (name.trim().isEmpty()) {
            name = "No Name Found";
        }

        switch (role) {
            case "0":
                role = "Student";
                break;
            case "1":
                role = "Tutor";
                break;
            case "2":
                role = "Admin";
                break;
            default:
                role = "No Role Assigned";
                break;
        }

        if (numRole == 0) {
            applyButton.setVisibility(View.VISIBLE);
            adminButton.setVisibility(View.GONE);

            applyButton.setOnClickListener(view ->{
                dbHandler.addNewApplication(userid);
                Toast.makeText(getContext(), "Applied Successfully", Toast.LENGTH_SHORT).show();
            });
        } else if (numRole == 2) {

        }
        else {
            adminButton.setVisibility(View.GONE);
            applyButton.setVisibility(View.GONE);

        }


        textViewRole.setText(role);
        textViewName.setText(name);
        textViewEmail.setText(Email);
    }


    private void logoutButton(){
        logoutButton.setOnClickListener(view ->{
            Intent intent = new Intent(getContext(), LoginActivity.class );
            startActivity(intent);
        });

    }

    private void adminActivity(){
        adminButton.setOnClickListener(view -> {
            Intent intent = new Intent(getContext(), adminActivity.class);
            intent.putExtra("Email", Email);
            startActivity(intent);
        });

    }

}
