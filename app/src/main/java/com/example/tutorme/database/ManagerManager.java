package com.example.tutorme.database;

import android.app.Application;
import android.content.Context;

public class ManagerManager {

    public static void initializeAll(Context context) {
        ApplicationManager.initialize(context);
        AppointmentManager.initialize(context);
        ChatManager.initialize(context);
        ScheduleManager.initialize(context);
        UserManager.initialize(context);
    }
}
