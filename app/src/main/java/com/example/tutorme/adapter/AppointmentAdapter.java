package com.example.tutorme.adapter;

import android.annotation.SuppressLint;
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

/**
 * Adapter class to bind appointment data to RecyclerView for display.
 */
public class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.AppointmentViewHolder> {

    private final Context context;
    private final DBHandler dbHandler;
    private final List<Map<String, String>> appointments;

    /**
     * Constructor for initializing AppointmentAdapter.
     *
     * @param context The context where the adapter is used.
     * @param appointments List of appointments, where each appointment is represented as a map with keys such as "date", "startTime", "endTime", etc.
     */
    public AppointmentAdapter(Context context, List<Map<String, String>> appointments) {
        this.context = context;
        this.appointments = appointments;
        dbHandler = new DBHandler(context);
    }

    /**
     * Creates a new ViewHolder for displaying an appointment item.
     *
     * @param parent The parent view group.
     * @param viewType The type of view to create.
     * @return A new instance of AppointmentViewHolder.
     */
    @NonNull
    @Override
    public AppointmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_appointment, parent, false);
        return new AppointmentViewHolder(view);
    }

    /**
     * Binds data from an appointment to the provided ViewHolder.
     *
     * @param holder The ViewHolder to bind data to.
     * @param position The position of the item in the list.
     */
    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull AppointmentViewHolder holder, int position) {
        Map<String, String> appointment = appointments.get(position);

        // Set data on the views
        holder.tvDate.setText(appointment.get("date"));
        holder.tvStartTime.setText("Start Time: " + appointment.get("startTime"));
        holder.tvEndTime.setText("End Time: " + appointment.get("endTime"));
        holder.tvGradeLevel.setText("Grade Level: " + appointment.get("gradeLevel"));
        holder.tvSubject.setText("Subject: " + appointment.get("subject"));

        // Handle cancel button click to delete the appointment
        holder.btnCancel.setOnClickListener(v -> {
            String appointmentIdStr = appointment.get("appointmentId");
            int appointmentId = Integer.parseInt(appointmentIdStr);

            // Attempt to delete the appointment from the database
            if (dbHandler.deleteAppointment(appointmentId)) {
                // Remove item from the list and notify adapter if deletion succeeds
                appointments.remove(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, appointments.size());
            } else {
                // Show error message if deletion fails
                Toast.makeText(context, "Failed to delete appointment.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Returns the total number of appointments in the list.
     *
     * @return The size of the appointments list.
     */
    @Override
    public int getItemCount() {
        return appointments.size();
    }

    /**
     * ViewHolder class for holding appointment item views.
     */
    public static class AppointmentViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvStartTime, tvEndTime, tvGradeLevel, tvSubject;
        Button btnCancel;

        /**
         * Constructor for initializing AppointmentViewHolder with view references.
         *
         * @param itemView The root view of the item layout.
         */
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
