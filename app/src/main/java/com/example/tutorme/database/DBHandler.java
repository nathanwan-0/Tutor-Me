package com.example.tutorme.database;

import android.content.Context;

import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;


public class DBHandler extends SQLiteOpenHelper {

    // database name
    private static final String DB_NAME = "tutormedb";

    // database version - to be incremented on table changes
    private static final int DB_VERSION = 12;

    // constructor for database handler
    public DBHandler(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {


        // users table to hold info on all students, tutors, and admin
        String query = "CREATE TABLE " + "users" + " ("
                + "userId" + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "email" + " TEXT UNIQUE,"
                + "pass" + " TEXT,"
                + "firstName" + " TEXT,"
                + "lastName" + " TEXT,"
                + "role" + " INTEGER,"
                + "verified" + " BOOLEAN,"
                + "profPic" + " TEXT)";

        db.execSQL(query);

        // tutorSchedules holds all published tutor availability
        query = "CREATE TABLE " + "tutorSchedules" + " ("
                + "sessionId" + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "tutorId" + " INTEGER,"
                + "date" + " DATETIME,"
                + "startTime" + " TIME,"
                + "endTime" + " TIME,"
                + "gradeLevel" + " TEXT,"
                + "subject" + " TEXT,"
                + "isAvail" + " BOOLEAN,"
                + "FOREIGN KEY(tutorId) REFERENCES users(userId));";

        db.execSQL(query);

        // studentSchedules holds all published student desired sessions
        query = "CREATE TABLE " + "studentSchedules" + " ("
                + "sessionId" + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "studentId" + " INTEGER,"
                + "date" + " DATETIME,"
                + "startTime" + " TIME,"
                + "endTime" + " TIME,"
                + "gradeLevel" + " TEXT,"
                + "subject" + " TEXT,"
                + "isAvail" + " BOOLEAN,"
                + "FOREIGN KEY(studentId) REFERENCES users(userId));";
        db.execSQL(query);

        // appointments hold all confirmed matches for student and tutor scheduling times
        query = "CREATE TABLE " + "appointments" + " ("
                + "appointmentId" + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "studentId" + " INTEGER,"
                + "tutorId" + " INTEGER,"
                + "studentSession" + " INTEGER,"
                + "tutorSession" + " INTEGER,"
                + "FOREIGN KEY(studentId) REFERENCES users(userId), "
                + "FOREIGN KEY(tutorId) REFERENCES users(userId), "
                + "FOREIGN KEY(studentSession) REFERENCES studentSchedules(sessionId), "
                + "FOREIGN KEY(tutorSession) REFERENCES tutorSchedules(sessionId));";

        db.execSQL(query);

        // tutorApplications holds the applications from student accounts to move to tutor accounts
        query = "CREATE TABLE " + "tutorApplications" + " ("
                + "userId" + " INTEGER PRIMARY KEY,"
                + "gradeLevel" + " TEXT, "
                + "subjects" + " TEXT, "
                + "FOREIGN KEY(userid) REFERENCES users(userid));";

        db.execSQL(query);

        query = "CREATE TABLE " + "tutorQualifications" + " ("
                + "userId" + " INTEGER PRIMARY KEY,"
                + "gradeLevel" + " TEXT, "
                + "subjects" + " TEXT, "
                + "FOREIGN KEY(userid) REFERENCES users(userid));";

        db.execSQL(query);

        // Chat messages
        query = "CREATE TABLE " + "chatMessages" + " ("
                + "messageId" + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "senderUserId" + " INTEGER, "
                + "receiverUserId" + " INTEGER, "
                + "messageText" + " TEXT, "
                + "timestamp" + " DATETIME DEFAULT CURRENT_TIMESTAMP)";

        db.execSQL(query);
    }

    public SQLiteDatabase getWritableDb() {
        return this.getWritableDatabase();
    }

    public SQLiteDatabase getReadableDb() {
        return this.getReadableDatabase();
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // this method is called to check if the table exists already.
        // if it does, that table is dropped to provide updates
        db.execSQL("DROP TABLE IF EXISTS " + "users");
        db.execSQL("DROP TABLE IF EXISTS " + "tutorApplications");
        db.execSQL("DROP TABLE IF EXISTS " + "tutorSchedules");
        db.execSQL("DROP TABLE IF EXISTS " + "studentSchedules");
        db.execSQL("DROP TABLE IF EXISTS " + "appointments");
        db.execSQL("DROP TABLE IF EXISTS " + "chatMessages");
        onCreate(db);
    }
}

