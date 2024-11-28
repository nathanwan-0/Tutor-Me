package com.example.tutorme.schedule;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tutorme.R;
import com.example.tutorme.adapter.AppointmentAdapter;
import com.example.tutorme.database.AppointmentManager;
import com.example.tutorme.database.ScheduleManager;
import com.example.tutorme.database.UserManager;
import com.example.tutorme.profile.ProfileViewModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Fragment to display user appointments, loading data based on user role.
 */
public class AppointmentFragment extends Fragment {

    private List<Map<String, String>> studentAppointments, tutorAppointments;
    private Button getOtherProfile;
    private RadioGroup radioGroup;
    private RadioButton radioTutor;
    private String persona = "student";
    String email;




    @SuppressLint("NotifyDataSetChanged")
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_appointment, container, false);

        initializeDatabaseHandler();

        radioGroup = view.findViewById(R.id.radioProfile);
        radioTutor = view.findViewById(R.id.radioTutor);
        loadAppointments();
        setupRecyclerView(view);
        setupRadioGroupListener(view);


        return view;
    }

    /**
     * Initializes the database handler for fetching data.
     */
    private void initializeDatabaseHandler() {
        studentAppointments = new ArrayList<>();
        tutorAppointments = new ArrayList<>();

    }

    /**
     * Sets up the RecyclerView to display appointments.
     *
     * @param view the root view of the fragment.
     */
    @SuppressLint("NotifyDataSetChanged")
    private void setupRecyclerView(View view) {
        RecyclerView recyclerViewAppointments = view.findViewById(R.id.recyclerViewAppointments);
        AppointmentAdapter adapter = new AppointmentAdapter(getContext(), studentAppointments, email);
        if (Objects.equals(persona, "tutor")) {
            adapter = new AppointmentAdapter(getContext(), tutorAppointments, email);
        }

        adapter.notifyDataSetChanged();

        recyclerViewAppointments.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewAppointments.setAdapter(adapter);
    }

    /**
     * Loads appointments for the user based on their role and populates the appointment list.
     */
    private void loadAppointments() {
        ProfileViewModel profileViewModel = new ViewModelProvider(requireActivity()).get(ProfileViewModel.class);
        email = profileViewModel.getUserEmail();

        String[] userInfo = UserManager.getProfInfo(email);
        String userId = userInfo[0];

        // Hide radio group if user is a student
        if (Objects.equals(userInfo[3], "0")) {
            radioGroup.setVisibility(View.GONE);
        }

        List<Map<String, Object>> userAppointments = getAppointmentsByPersona(userId, "student");
        populateAppointmentList(userAppointments, "student");
        userAppointments = getAppointmentsByPersona(userId, "tutor");
        populateAppointmentList(userAppointments, "tutor");
    }

    /**
     * Retrieves the appointments for the user based on their role.
     *
     * @param userId   the user ID of the current user.
     * @return a list of user appointments.
     */
    private List<Map<String, Object>> getAppointmentsByPersona(String userId, String persona) {
        if ("student".equals(persona)) {
            return AppointmentManager.getAppointments(userId, "student");
        } else {
            return AppointmentManager.getAppointments(userId, "tutor");
        }
    }

    /**
     * Populates the appointment list with details fetched from the database.
     *
     * @param userAppointments a list of appointments retrieved based on the user’s role.
     */
    private void populateAppointmentList(List<Map<String, Object>> userAppointments, String persona) {
        if (!userAppointments.isEmpty()) {
            for (Map<String, Object> appointment : userAppointments) {
                Map<String, String> appointmentDetails = fetchAppointmentDetails(appointment);
                if (Objects.equals(persona, "student")){
                    appointmentDetails.put("otherId", appointmentDetails.get("tutorId"));
                    appointmentDetails.remove("studentId");
                    appointmentDetails.remove("tutorId");

                    studentAppointments.add(appointmentDetails);
                }
                else{
                    appointmentDetails.put("otherId", appointmentDetails.get("studentId"));
                    appointmentDetails.remove("studentId");
                    appointmentDetails.remove("tutorId");

                    tutorAppointments.add(appointmentDetails);
                }
            }
        } else {
            handleEmptyAppointments();
        }
    }

    private void setupRadioGroupListener(View view) {
        radioGroup.setOnCheckedChangeListener((radioGroup, i) -> {
            configurePersona();
            setupRecyclerView(view);
        });
    }

    /**
     * Configures which persona appointments are showing
     */
    private void configurePersona() {
        persona = radioTutor.isChecked() ? "tutor" : "student";
        Toast.makeText(getContext(), "Showing " + persona + " appointments", Toast.LENGTH_SHORT).show();
    }

    /**
     * Fetches detailed appointment information for a given appointment.
     *
     * @param appointment the appointment record from the database.
     * @return a map of appointment details or null if details are unavailable.
     */
    private Map<String, String> fetchAppointmentDetails(Map<String, Object> appointment) {
        String studentSessionId = (String) appointment.get("studentSession");
        assert studentSessionId != null;
        Log.d("AppointmentId", studentSessionId);
        String[] sessionInfo = ScheduleManager.getSessionInfo(Long.parseLong(studentSessionId), "studentSchedules");

        Map<String, String> appointmentDetails = new HashMap<>();
        appointmentDetails.put("date", sessionInfo[1]);
        appointmentDetails.put("startTime", sessionInfo[2]);
        appointmentDetails.put("endTime", sessionInfo[3]);
        appointmentDetails.put("gradeLevel", sessionInfo[4]);
        appointmentDetails.put("subject", sessionInfo[5]);
        appointmentDetails.put("appointmentId", Objects.requireNonNull(appointment.get("appointmentId")).toString());
        appointmentDetails.put("studentId", Objects.requireNonNull(appointment.get("studentId")).toString());
        appointmentDetails.put("tutorId", Objects.requireNonNull(appointment.get("tutorId")).toString());

        return appointmentDetails;
    }

    /**
     * Handles the case where no appointments are found, potentially by displaying a message.
     */
    private void handleEmptyAppointments() {
        // Placeholder for he32wsdx4andling empty appointments; add UI feedback as needed.
    }
}
