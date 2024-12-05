package com.example.tutorme.account;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.method.LinkMovementMethod;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.tutorme.R;
import com.example.tutorme.appactivities.MainPage;
import com.example.tutorme.database.ApplicationManager;
import com.example.tutorme.database.ManagerManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public class ApplicationActivity extends AppCompatActivity {

    private Button confirmApplication, backButton;
    private Spinner gradeSpinner;
    private Integer userId;
    private String Email, gradeChosen;
    private CheckBox scienceCheckBox, mathCheckBox, englishCheckBox, socialsCheckBox, chemCheckBox, physicsCheckBox, bioCheckBox, artCheckBox, confirmationCheckBox;
    private TextView onBoardingHyperLink;
    private List<String> selectedSubjects;

    /**
     * Called when the activity is first created.
     * Initializes the UI elements, database handler, and sets up necessary configurations.
     *
     * @param savedInstanceState If the activity is being re-initialized after previously being shut down, this Bundle contains the data it most recently supplied.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_apply);
        ManagerManager.initializeAll(this);

        // Configure window insets for edge-to-edge display
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views and buttons

        onBoardingHyperLink = findViewById(R.id.onBoardingHyperLink);
        onBoardingHyperLink.setMovementMethod(LinkMovementMethod.getInstance());
        onBoardingHyperLink.setLinkTextColor(Color.YELLOW);

        backButton = findViewById(R.id.backButton);
        confirmApplication = findViewById(R.id.confirmApplication);
        gradeSpinner = findViewById(R.id.gradeLevelSpinner);
        gradeSpinner.setSelection(0);

        // Set up check boxes for selecting qualifications
        mathCheckBox = findViewById(R.id.mathCheckBox);
        scienceCheckBox = findViewById(R.id.scienceCheckBox);
        englishCheckBox = findViewById(R.id.englishCheckBox);
        socialsCheckBox = findViewById(R.id.socialsCheckBox);
        chemCheckBox = findViewById(R.id.chemCheckBox);
        physicsCheckBox = findViewById(R.id.physicsCheckBox);
        bioCheckBox = findViewById(R.id.bioCheckBox);
        artCheckBox = findViewById(R.id.artCheckBox);
        confirmationCheckBox = findViewById(R.id.onBoardingCheckBox);

        // Get email from intent extras
        Email = getIntent().getStringExtra("Email");
        userId = getIntent().getIntExtra("userId", 0);

        // Set up handlers for various admin operations
        backToProfile();
        applicationHandler();
    }

    private void applicationHandler() {
        AtomicReference<List<String>> gradeList = new AtomicReference<>(Arrays.asList("Elementary", "Middle School", "High School"));
        setupGradeSpinner(gradeList);
        confirmApplication();
    }

    /**
     * Configures the back button to navigate back to the main profile page.
     */
    private void backToProfile(){
        backButton.setOnClickListener(view -> {
            Intent intent = new Intent(ApplicationActivity.this, MainPage.class);
            intent.putExtra("userEmail", Email);
            startActivity(intent);
        });
    }

    private void confirmApplication() {
        confirmApplication.setOnClickListener(view -> {
            selectedSubjects = getChecked();
            if (confirmationCheckBox.isChecked()) {
                ApplicationManager.addNewApplication(userId, selectedSubjects, gradeChosen);
                Toast.makeText(this, "Applied Successfully!", Toast.LENGTH_SHORT).show();
            }else{
                Toast.makeText(this, "Please check to confirm you've read the onboarding material", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public List<String> getChecked() {
        selectedSubjects = new ArrayList<>();
        if (mathCheckBox.isChecked()) {selectedSubjects.add("Math");}
        if (englishCheckBox.isChecked()) {selectedSubjects.add("English");}
        if (socialsCheckBox.isChecked()) {selectedSubjects.add("Socials");}
        if (scienceCheckBox.isChecked()) {selectedSubjects.add("Science");}
        if (chemCheckBox.isChecked()) {selectedSubjects.add("Chemistry");}
        if (physicsCheckBox.isChecked()) {selectedSubjects.add("Physics");}
        if (bioCheckBox.isChecked()) {selectedSubjects.add("Biology");}
        if (artCheckBox.isChecked()) {selectedSubjects.add("Art");}

        return selectedSubjects;
    }

    /**
     * Sets up the grade spinner with available grade levels.
     *
     * @param gradeList The list of grade levels to display.
     */
    private void setupGradeSpinner(AtomicReference<List<String>> gradeList) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(ApplicationActivity.this, android.R.layout.simple_spinner_dropdown_item, gradeList.get());
        gradeSpinner.setAdapter(adapter);

        gradeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                gradeChosen = gradeSpinner.getSelectedItem().toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });
    }

}
