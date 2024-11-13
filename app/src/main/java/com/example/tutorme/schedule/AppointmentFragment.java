package com.example.tutorme.schedule;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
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
import com.example.tutorme.database.AppointmentManager;
import com.example.tutorme.database.DBHandler;
import com.example.tutorme.database.ScheduleManager;
import com.example.tutorme.database.UserManager;
import com.example.tutorme.profile.UserViewModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AppointmentFragment extends Fragment {

    DBHandler dbHandler;
    private AppointmentAdapter adapter;
    private List<Map<String, String>> appointmentList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_appointment, container, false);

        RecyclerView recyclerViewAppointments = view.findViewById(R.id.recyclerViewAppointments);

        dbHandler = new DBHandler(requireContext());
        appointmentList = new ArrayList<>();

        // Fetch appointments for the user
        loadAppointments();

        adapter = new AppointmentAdapter(getContext(), appointmentList);
        adapter.notifyDataSetChanged();

        recyclerViewAppointments.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewAppointments.setAdapter(adapter);

        return view;
    }

    @SuppressLint("NotifyDataSetChanged")
    private void loadAppointments() {

        UserViewModel userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        String Email = userViewModel.getUserEmail(); // Retrieve email from ViewModel
        Log.d("AppointmentFragment", "User Email: " + Email); // Log for debugging

        String[] userInfo = UserManager.getProfInfo(Email);
        String cUserid = userInfo[0];
        String userRole = userInfo[3];

        List<Map<String, Object>> userAppointments;

        // Determine role and fetch appointments accordingly
        if ("0".equals(userRole)) {
            userAppointments = AppointmentManager.getAppointments(cUserid, "student");
        } else {
            userAppointments = AppointmentManager.getAppointments(cUserid, "tutor");
        }

        // Check if the list of appointments is empty
        if (userAppointments.isEmpty()) {
            // Handle empty case, maybe show a message to the user
        } else {
            // Iterate through appointments and populate appointmentList
            for (Map<String, Object> appointment : userAppointments) {
                String[] sessionInfo = ScheduleManager.getSessionInfo(Long.parseLong((String) appointment.get("studentSession")), "studentSchedules");

                if (sessionInfo != null) {
                    Map<String, String> appointmentDetails = new HashMap<>();
                    appointmentDetails.put("date", sessionInfo[1]);
                    appointmentDetails.put("startTime", sessionInfo[2]);
                    appointmentDetails.put("endTime", sessionInfo[3]);
                    appointmentDetails.put("gradeLevel", sessionInfo[4]);
                    appointmentDetails.put("subject", sessionInfo[5]);
                    appointmentDetails.put("appointmentId", appointment.get("appointmentId").toString());

                    appointmentList.add(appointmentDetails);
                }
            }
        }
    }
}