package com.example.tutorme.adapter;

import static androidx.core.content.ContentProviderCompat.requireContext;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tutorme.R;
import com.example.tutorme.database.DBHandler;

import java.util.List;
import java.util.Map;

public class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.AppointmentViewHolder> {

    private final Context context;
    DBHandler dbHandler;
    private final List<Map<String, String>> appointments;
    private final OnCancelClickListener cancelClickListener;

    public interface OnCancelClickListener {
        void onCancelClick(int position);
    }

    public AppointmentAdapter(Context context, List<Map<String, String>> appointments, OnCancelClickListener cancelClickListener) {
        this.context = context;
        this.appointments = appointments;
        this.cancelClickListener = cancelClickListener;
        dbHandler = new DBHandler(context);

    }

    @NonNull
    @Override
    public AppointmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_appointment, parent, false);
        return new AppointmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AppointmentViewHolder holder, int position) {
        Map<String, String> appointment = appointments.get(position);

        holder.tvDate.setText(appointment.get("date"));
        holder.tvStartTime.setText("Start Time: " + appointment.get("startTime"));
        holder.tvEndTime.setText("End Time: " + appointment.get("endTime"));
        holder.tvGradeLevel.setText("Grade Level: " + appointment.get("gradeLevel"));
        holder.tvSubject.setText("Subject: " + appointment.get("subject"));


        holder.btnCancel.setOnClickListener(v -> {
            // Get appointment ID for deletion
            String appointmentIdStr = appointment.get("appointmentId");
            int appointmentId = Integer.parseInt(appointmentIdStr);

            // Delete appointment from the database
            if (dbHandler.deleteAppointment(appointmentId)) {
                // Remove item from the list if deletion is successful
                appointments.remove(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, appointments.size());

                if (cancelClickListener != null) {
                    cancelClickListener.onCancelClick(position);
                }
            } else {
                // Handle error if deletion fails (optional)
                Toast.makeText(context, "Failed to delete appointment.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return appointments.size();
    }

    public static class AppointmentViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvStartTime, tvEndTime, tvGradeLevel, tvSubject;
        Button btnCancel;

        public AppointmentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvStartTime = itemView.findViewById(R.id.tvStartTime);
            tvEndTime = itemView.findViewById(R.id.tvEndTime);
            tvGradeLevel = itemView.findViewById(R.id.tvGradeLevel);
            tvSubject = itemView.findViewById(R.id.tvSubject);
            btnCancel = itemView.findViewById(R.id.btnCancel);
        }
    }
}
