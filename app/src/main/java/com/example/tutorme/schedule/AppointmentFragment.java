package com.example.tutorme.schedule;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tutorme.R;
import com.example.tutorme.adapter.AppointmentAdapter;
import com.example.tutorme.database.DBHandler;
import com.example.tutorme.profile.UserViewModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Fragment to display user appointments, loading data based on user role.
 */
public class AppointmentFragment extends Fragment {

    private DBHandler dbHandler;
    private List<Map<String, String>> appointmentList;

    @SuppressLint("NotifyDataSetChanged")
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_appointment, container, false);

        initializeDatabaseHandler();
        setupRecyclerView(view);
        loadAppointments();

        return view;
    }

    /**
     * Initializes the database handler for fetching data.
     */
    private void initializeDatabaseHandler() {
        dbHandler = new DBHandler(requireContext());
        appointmentList = new ArrayList<>();
    }

    /**
     * Sets up the RecyclerView to display appointments.
     *
     * @param view the root view of the fragment.
     */
    @SuppressLint("NotifyDataSetChanged")
    private void setupRecyclerView(View view) {
        RecyclerView recyclerViewAppointments = view.findViewById(R.id.recyclerViewAppointments);
        AppointmentAdapter adapter = new AppointmentAdapter(getContext(), appointmentList);
        adapter.notifyDataSetChanged();

        recyclerViewAppointments.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewAppointments.setAdapter(adapter);
    }

    /**
     * Loads appointments for the user based on their role and populates the appointment list.
     */
    private void loadAppointments() {
        UserViewModel userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        String email = userViewModel.getUserEmail();

        String[] userInfo = dbHandler.getProfInfo(email);
        String userId = userInfo[0];
        String userRole = userInfo[3];

        List<Map<String, Object>> userAppointments = getAppointmentsByRole(userId, userRole);
        populateAppointmentList(userAppointments);
    }

    /**
     * Retrieves the appointments for the user based on their role.
     *
     * @param userId   the user ID of the current user.
     * @param userRole the role of the user (student or tutor).
     * @return a list of user appointments.
     */
    private List<Map<String, Object>> getAppointmentsByRole(String userId, String userRole) {
        if ("0".equals(userRole)) {
            return dbHandler.getAppointments(userId, "student");
        } else {
            return dbHandler.getAppointments(userId, "tutor");
        }
    }

    /**
     * Populates the appointment list with details fetched from the database.
     *
     * @param userAppointments a list of appointments retrieved based on the user’s role.
     */
    private void populateAppointmentList(List<Map<String, Object>> userAppointments) {
        if (!userAppointments.isEmpty()) {
            for (Map<String, Object> appointment : userAppointments) {
                Map<String, String> appointmentDetails = fetchAppointmentDetails(appointment);
                if (appointmentDetails != null) {
                    appointmentList.add(appointmentDetails);
                }
            }
        } else {
            handleEmptyAppointments();
        }
    }

    /**
     * Fetches detailed appointment information for a given appointment.
     *
     * @param appointment the appointment record from the database.
     * @return a map of appointment details or null if details are unavailable.
     */
    private Map<String, String> fetchAppointmentDetails(Map<String, Object> appointment) {
        String studentSessionId = (String) appointment.get("studentSession");
        String[] sessionInfo = dbHandler.getSessionInfo(Long.parseLong(studentSessionId), "studentSchedules");

        if (sessionInfo != null) {
            Map<String, String> appointmentDetails = new HashMap<>();
            appointmentDetails.put("date", sessionInfo[1]);
            appointmentDetails.put("startTime", sessionInfo[2]);
            appointmentDetails.put("endTime", sessionInfo[3]);
            appointmentDetails.put("gradeLevel", sessionInfo[4]);
            appointmentDetails.put("subject", sessionInfo[5]);
            appointmentDetails.put("appointmentId", Objects.requireNonNull(appointment.get("appointmentId")).toString());
            return appointmentDetails;
        }
        return null;
    }

    /**
     * Handles the case where no appointments are found, potentially by displaying a message.
     */
    private void handleEmptyAppointments() {
        // Placeholder for handling empty appointments; add UI feedback as needed.
    }
}
