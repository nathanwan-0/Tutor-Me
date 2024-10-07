package com.example.tutorme;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHandler extends SQLiteOpenHelper {

    // creating a constant variables for our database.
    // below variable is for our database name.
    private static final String DB_NAME = "tutormedb";

    // below int is our database version
    private static final int DB_VERSION = 1;

    // below variable is for our table name.
    private static final String TABLE_NAME = "users";

    // below variable is for our id column.
    private static final String ID_COL = "userid";

    // below variable for our email column.
    private static final String EMAIL_COL = "email";

    // below variable for our password column.
    private static final String PASS_COL = "pass";

    // below variable is for our first name column
    private static final String F_NAME_COL = "fname";

    // below variable id for our last name column.
    private static final String L_NAME_COL = "lname";

    // below variable is for our role column.
    private static final String ROLE_COL = "role";

    // below variable is for our verified column.
    private static final String VERIFIED_COL = "verified";

    // creating a constructor for our database handler.
    public DBHandler(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // below method is for creating a database by running a sqlite query
    @Override
    public void onCreate(SQLiteDatabase db) {
        // on below line we are creating
        // an sqlite query and we are
        // setting our column names
        // along with their data types.
        String query = "CREATE TABLE " + TABLE_NAME + " ("
                + ID_COL + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + EMAIL_COL + " TEXT,"
                + PASS_COL + " TEXT,"
                + F_NAME_COL + " TEXT,"
                + L_NAME_COL + " TEXT,"
                + ROLE_COL + " INTEGER,"
                + VERIFIED_COL + " BOOLEAN)";


        // at last we are calling a exec sql
        // method to execute above sql query
        db.execSQL(query);
    }

    // this method is use to add new user to our sqlite database.
    public void addNewUser(String userEmail, String userPass, String userFName, String userLName) {

        // on below line we are creating a variable for
        // our sqlite database and calling writable method
        // as we are writing data in our database.
        SQLiteDatabase db = this.getWritableDatabase();

        // on below line we are creating a
        // variable for content values.
        ContentValues values = new ContentValues();

        // on below line we are passing all values
        // along with its key and value pair.
        values.put(EMAIL_COL, userEmail);
        values.put(PASS_COL, userPass);
        values.put(F_NAME_COL, userFName);
        values.put(L_NAME_COL, userLName);
        values.put(ROLE_COL, 1);
        values.put(VERIFIED_COL, false);

        // after adding all values we are passing
        // content values to our table.
        db.insert(TABLE_NAME, null, values);

        // at last we are closing our
        // database after adding database.
        db.close();
    }

    public boolean checkUser(String email, String password){
        // checks the provided email and pass against the database
        // if there is a match, true
        SQLiteDatabase db=this.getReadableDatabase();
        String whereclause = "email=? and pass=?"; // ?'s will be replaced according to whereargs on a 1 by 1 basis
        String[] whereargs = new String[]{email, password};
        // iterates line-by-line through database, looking for a match in provided email and pass
        Cursor cursor = db.query(
                "users",
                new String[]{"email","pass"},
                whereclause,
                whereargs,
                null,null,null
        );
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // this method is called to check if the table exists already.
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }
}

