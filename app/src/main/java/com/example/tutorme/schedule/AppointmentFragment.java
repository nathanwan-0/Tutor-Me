package com.example.tutorme.schedule;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TableLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.tutorme.R;
import com.example.tutorme.database.DBHandler;
import com.example.tutorme.profile.UserViewModel;

import java.util.List;
import java.util.Map;

public class AppointmentFragment extends Fragment {

    private TableLayout table;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_appointment, container, false);

        ViewCompat.setOnApplyWindowInsetsListener(view.findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        table = view.findViewById(R.id.table_appointment);
        String[] headers = {"date", "start time", "end time", "tutor", "student"};

        getAppointments();

        return view;
    }

    private void addRow(String date, String startTime, String endTime, String tutor, String student) {
    }

    private void getAppointments() {


        DBHandler dbHandler = new DBHandler(requireContext());

        UserViewModel userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        String Email = userViewModel.getUserEmail(); // Retrieve email from ViewModel
        Log.d("AppointmentFragment", "User Email: " + Email); // Log for debugging

        String[] userInfo = dbHandler.getProfInfo(Email);
        String cUserid = userInfo[0];
        String role = userInfo[3];

        List<Map<String, Object>> userAppointments;
//        userAppointments = dbHandler.getAppointments(cUserid, "student");

//        for (Map<String, Object> appointment : userAppointments) {
//            String date = Objects.requireNonNull(appointment.get("date")).toString();
//            String startTime = Objects.requireNonNull(appointment.get("startTime")).toString();
//            String endTime = Objects.requireNonNull(appointment.get("endTime")).toString();
//            Log.d("Appointmentsss:", "User Email: " + Email + " Date: " + date + " Start Time: " + startTime + " End Time: " + endTime); // Log for debugging
//
//        }


    }
}
