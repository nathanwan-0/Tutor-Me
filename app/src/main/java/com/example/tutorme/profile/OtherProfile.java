package com.example.tutorme.profile;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.tutorme.R;
import com.example.tutorme.account.adminActivity;
import com.example.tutorme.appactivities.MainPage;
import com.example.tutorme.database.ManagerManager;
import com.example.tutorme.database.UserManager;
import com.example.tutorme.schedule.AppointmentFragment;

public class OtherProfile extends AppCompatActivity {
    /**
     * Initializes the activity, sets up the view, and configures UI elements for admin actions.
     *
     * @param savedInstanceState The saved instance state.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.fragment_tutor_profile);
        ManagerManager.initializeAll(this);

        // Configure window insets for edge-to-edge display
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView profImage = findViewById(R.id.profilePicture);
        TextView nameText = findViewById(R.id.nameText);
        TextView otherEmail = findViewById(R.id.userEmail);
        Button backButton = findViewById(R.id.backButton);
        String otherId = getIntent().getStringExtra("otherId");

        String[] userInfo = UserManager.getProfInfoFromId(otherId);
        otherEmail.setText(userInfo[0]);
        String otherName = userInfo[1] + " " + userInfo[2];
        nameText.setText(otherName);
        String profPath = userInfo[4];

        if (profPath != null){
            profImage.setImageURI(Uri.parse(profPath));
        }

        String email = getIntent().getStringExtra("userEmail");
        backButton.setOnClickListener(view -> {
            Intent intent = new Intent(OtherProfile.this, MainPage.class);
            intent.putExtra("userEmail", email);
            intent.putExtra("FROM_ACTIVITY", "A");
            startActivity(intent);
        });

    }
}
