package com.snhu.projecttwopaulbattista;


import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.database.Cursor;
import android.widget.Toast;

import java.lang.reflect.Array;
import java.util.ArrayList;

public class DataBase extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "WeightTracker.db";
    private static final int DATABASE_VERSION = 2;
    public DataBase(Context context){
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    //Columns for the user table to store username/password/goal weight
    private static final class UserTable{
        private static final String TABLE = "users";
        private static final String COL_ID = "_id";
        private static final String COL_USERNAME = "username";
        private static final String COL_PASSWORD = "password";
        private static final String COL_GOALWEIGHT = "goal_weight";
    }
    //columns for weight table to store date/weight and the user Id that logged it
    private static final class WeightTable{
        private static final String TABLE = "weights";
        private static final String COL_ID = "_id";
        private static final String COL_USER_ID = "user_id";
        private static final String COL_DATE = "date";
        private static final String COL_WEIGHT = "weight";
    }

    //create the tables
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "create table " + UserTable.TABLE + " (" +
                        UserTable.COL_ID + " integer primary key autoincrement, "+
                        UserTable.COL_USERNAME + " text unique, " +
                        UserTable.COL_PASSWORD + " text, " +
                        UserTable.COL_GOALWEIGHT + " float)"
        );

        db.execSQL(
                "create table " + WeightTable.TABLE + " (" +
                        WeightTable.COL_ID + " integer primary key autoincrement, " +
                        WeightTable.COL_USER_ID + " integer, " +
                        WeightTable.COL_DATE + " text, " +
                        WeightTable.COL_WEIGHT + " float)"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("drop table if exists " + UserTable.TABLE);
        db.execSQL("drop table if exists " + WeightTable.TABLE);
        onCreate(db);
    }



    //logs into a users account or creates a new account if username doesn't exist, returns int userId
    public int loginUser(String username, String password){
        SQLiteDatabase db = getWritableDatabase();

        //select all values from the database where username matches username arg
        String sql = "SELECT * FROM " + UserTable.TABLE + " WHERE " + UserTable.COL_USERNAME + " = ?";
        Cursor cursor = db.rawQuery(sql, new String[]{username});

        //if cursor finds a matching username get the stored password
        if (cursor.moveToFirst()){
            int userId = cursor.getInt(0);
            String StoredPassword = cursor.getString(2);

            cursor.close();

            //check if the given password matches the stored one, fail if it doesn't
            if (StoredPassword.equals(password)){
                return userId;
            }
            else {
            return -1;
            }
        }
        cursor.close();

        //if no matching username is found, creates a new account
        ContentValues values = new ContentValues();
        values.put(UserTable.COL_USERNAME, username);
        values.put(UserTable.COL_PASSWORD, password);

        long newUserId = db.insert(UserTable.TABLE, null, values);
        return (int) newUserId;



    }

    //add weight to database, returns true if successful
    public boolean addWeight(int userId, String date, float weight){
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(WeightTable.COL_USER_ID, userId);
        values.put(WeightTable.COL_DATE, date);
        values.put(WeightTable.COL_WEIGHT, weight);

        long result = db.insert(WeightTable.TABLE, null, values);


        return result != -1;
    }

    //returns arraylist of weight values for given userId, for the recyclerview
    public ArrayList<WeightEntry> getWeightsForUser(int userId){
        ArrayList<WeightEntry> weights = new ArrayList<>();

        //select weight table entries with matching user id and order by ID
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT * FROM " + WeightTable.TABLE + " WHERE " + WeightTable.COL_USER_ID + " = ?" + " ORDER BY " + WeightTable.COL_ID + " DESC";

        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(userId)});

        //move through the weightTableDB and get values that match userID
        if (cursor.moveToFirst()){
            do {
                int id = cursor.getInt(0);
                String date = cursor.getString(2);
                float weight = cursor.getFloat(3);

                //add values to a weight entry object and add it to the array
                WeightEntry entry = new WeightEntry(id, date, weight);
                weights.add(entry);
            } while (cursor.moveToNext());
        }
        cursor.close();

        //return the arraylist
        return weights;
    }

    //update date and/or weight, returns true if something was updated successfully
    public boolean updateWeight(int weightId, String date, float weight){
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(WeightTable.COL_DATE, date);
        values.put(WeightTable.COL_WEIGHT, weight);

        int rowsUpdated = db.update(WeightTable.TABLE, values, WeightTable.COL_ID + " = ?",
                new String[]{String.valueOf(weightId)});

        return rowsUpdated > 0;

    }

    //Delete a weight entry given an Id, returns true if a row was deleted

    public boolean deleteWeight(int weightId){
        SQLiteDatabase db = getWritableDatabase();

        int rowsDeleted = db.delete(WeightTable.TABLE, WeightTable.COL_ID + " = ?",
                new String[]{String.valueOf(weightId)});
        return rowsDeleted > 0;
    }

    //updates the user's goal weight, returns true if an update occured
    public boolean updateGoalWeight(int userId, float goalWeight){
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(UserTable.COL_GOALWEIGHT, goalWeight);

        int rowsUpdated = db.update(UserTable.TABLE, values, UserTable.COL_ID + " = ?",
                new String[]{String.valueOf(userId)}
        );
        return rowsUpdated > 0;
    }

    //returns the user's goal weight or -1 if not entered yet
    public float getGoalWeight(int userId){
        SQLiteDatabase db = getReadableDatabase();

        //get that user's goal weight from database
        String sql = "SELECT " + UserTable.COL_GOALWEIGHT + " FROM " + UserTable.TABLE + " WHERE " + UserTable.COL_ID + " = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(userId)});

        float goalWeight = -1;

        if (cursor.moveToFirst()) {
            goalWeight = cursor.getFloat(0);
        }
            cursor.close();

            return goalWeight;
        }

        //resets the user's goal weight
        public boolean resetGoalWeight(int userId){

        SQLiteDatabase db = getWritableDatabase();

        //sets goal weight to -1
        ContentValues values = new ContentValues();
        values.put(UserTable.COL_GOALWEIGHT, -1);

        int rowsUpdated = db.update(UserTable.TABLE, values, UserTable.COL_ID + " = ?",
                new String[]{String.valueOf(userId)}
        );
        return rowsUpdated > 0;
        }

}
