package com.snhu.projecttwopaulbattista;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DataBase extends SQLiteOpenHelper {

    //---Database Configuration---//
    private static final String DATABASE_NAME = "WeightTracker.db";
    private static final int DATABASE_VERSION = 5;

    //---Password Hashing---//
    private final PasswordHasher passwordHasher = new PasswordHasher();

    public DataBase(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    //---Constructor for Testing---//
    DataBase(Context context, String databaseName) {
        super(context, databaseName, null, DATABASE_VERSION);
    }

    //---Enable Foreign Keys---//
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    //---User Table Columns---//
    private static final class UserTable {
        private static final String TABLE = "users";
        private static final String COL_ID = "_id";
        private static final String COL_USERNAME = "username";
        private static final String COL_PASSWORD_HASH = "password_hash";
        private static final String COL_GOALWEIGHT = "goal_weight";
    }

    //---Weight Table Columns---//
    private static final class WeightTable {
        private static final String TABLE = "weights";
        private static final String COL_ID = "_id";
        private static final String COL_USER_ID = "user_id";
        private static final String COL_DATE = "date";
        private static final String COL_WEIGHT = "weight";
    }

    //---Create Current Tables---//
    @Override
    public void onCreate(SQLiteDatabase db) {
        createUserTable(db);
        createWeightTable(db);
    }

    private void createUserTable(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE " + UserTable.TABLE + " (" +
                        UserTable.COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        UserTable.COL_USERNAME + " TEXT NOT NULL UNIQUE, " +
                        UserTable.COL_PASSWORD_HASH + " TEXT NOT NULL, " +
                        UserTable.COL_GOALWEIGHT + " REAL)"
        );
    }

    private void createWeightTable(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE " + WeightTable.TABLE + " (" +
                        WeightTable.COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        WeightTable.COL_USER_ID + " INTEGER NOT NULL, " +
                        WeightTable.COL_DATE + " TEXT NOT NULL, " +
                        WeightTable.COL_WEIGHT + " REAL NOT NULL CHECK(" +
                        WeightTable.COL_WEIGHT + " > 0), " +
                        "FOREIGN KEY(" + WeightTable.COL_USER_ID + ") " +
                        "REFERENCES " + UserTable.TABLE + "(" +
                        UserTable.COL_ID + "))"
        );
    }

    //---Database Version Migrations---//
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        //---Version 2 to Version 3---//
        if (oldVersion < 3) {
            db.execSQL(
                    "ALTER TABLE users ADD COLUMN password_hash TEXT"
            );
        }

        //---Version 3 to Version 4---//
        if (oldVersion < 4) {
            String validationSql =
                    "SELECT COUNT(*) FROM weights w " +
                            "LEFT JOIN users u ON w.user_id = u._id " +
                            "WHERE w.user_id IS NULL " +
                            "OR u._id IS NULL " +
                            "OR w.date IS NULL " +
                            "OR w.weight IS NULL " +
                            "OR typeof(w.weight) NOT IN ('integer', 'real') " +
                            "OR w.weight <= 0";

            try (Cursor cursor = db.rawQuery(validationSql, null)) {
                if (cursor.moveToFirst() && cursor.getInt(0) > 0) {
                    throw new IllegalStateException(
                            "Database contains invalid weight records"
                    );
                }
            }

            db.execSQL(
                    "CREATE TABLE weights_new (" +
                            "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "user_id INTEGER NOT NULL, " +
                            "date TEXT NOT NULL, " +
                            "weight REAL NOT NULL CHECK(weight > 0), " +
                            "FOREIGN KEY(user_id) REFERENCES users(_id))"
            );

            db.execSQL(
                    "INSERT INTO weights_new (_id, user_id, date, weight) " +
                            "SELECT _id, user_id, date, weight FROM weights"
            );

            db.execSQL("DROP TABLE weights");
            db.execSQL("ALTER TABLE weights_new RENAME TO weights");
            checkForeignKeys(db);
        }

        //---Version 4 to Version 5---//
        if (oldVersion < 5) {
            // All accounts must have hashes before the legacy column is removed.
            try (Cursor cursor = db.rawQuery(
                    "SELECT COUNT(*) FROM users " +
                            "WHERE username IS NULL OR trim(username) = '' " +
                            "OR password_hash IS NULL OR password_hash = ''", null)) {
                if (cursor.moveToFirst() && cursor.getInt(0) > 0) {
                    throw new IllegalStateException(
                            "Cannot upgrade: some accounts lack usernames or password hashes"
                    );
                }
            }

            // Preserve both tables before rebuilding the referenced parent table.
            // SQLiteOpenHelper runs this migration within a transaction.
            db.execSQL(
                    "CREATE TEMP TABLE users_backup_v5 AS " +
                            "SELECT _id, username, password_hash, goal_weight FROM users"
            );
            db.execSQL(
                    "CREATE TEMP TABLE weights_backup_v5 AS " +
                            "SELECT _id, user_id, date, weight FROM weights"
            );

            // Drop the child table before its referenced parent table.
            db.execSQL("DROP TABLE weights");
            db.execSQL("DROP TABLE users");

            // Recreate both tables using the current schema.
            createUserTable(db);
            createWeightTable(db);

            // Restore original IDs to preserve account/weight associations.
            db.execSQL(
                    "INSERT INTO users (_id, username, password_hash, goal_weight) " +
                            "SELECT _id, username, password_hash, goal_weight " +
                            "FROM users_backup_v5"
            );
            db.execSQL(
                    "INSERT INTO weights (_id, user_id, date, weight) " +
                            "SELECT _id, user_id, date, weight " +
                            "FROM weights_backup_v5"
            );

            // Verify record counts before removing temporary backups.
            if (getRowCount(db, "users") != getRowCount(db, "users_backup_v5") ||
                    getRowCount(db, "weights") != getRowCount(db, "weights_backup_v5")) {
                throw new IllegalStateException("Migration changed the number of records");
            }

            checkForeignKeys(db);
            db.execSQL("DROP TABLE temp.users_backup_v5");
            db.execSQL("DROP TABLE temp.weights_backup_v5");
        }
    }

    private int getRowCount(SQLiteDatabase db, String table) {
        try (Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + table, null)) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        throw new IllegalStateException("Unable to count records in " + table);
    }

    private void checkForeignKeys(SQLiteDatabase db) {
        try (Cursor cursor = db.rawQuery("PRAGMA foreign_key_check", null)) {
            if (cursor.moveToFirst()) {
                throw new IllegalStateException("Foreign key validation failed");
            }
        }
    }

    //---Login and Account Creation---//
    public int loginUser(String username, String password) {
        if (username == null || username.trim().isEmpty() ||
                password == null || password.isEmpty()) {
            return -1;
        }

        SQLiteDatabase db = getWritableDatabase();

        String sql = "SELECT " + UserTable.COL_ID + ", " +
                UserTable.COL_PASSWORD_HASH +
                " FROM " + UserTable.TABLE +
                " WHERE " + UserTable.COL_USERNAME + " = ?";

        try (Cursor cursor = db.rawQuery(sql, new String[]{username})) {
            if (cursor.moveToFirst()) {
                int userId = cursor.getInt(0);
                String storedHash = cursor.getString(1);
                return passwordHasher.verifyPassword(password, storedHash)
                        ? userId : -1;
            }
        }

        ContentValues values = new ContentValues();
        values.put(UserTable.COL_USERNAME, username);
        values.put(UserTable.COL_PASSWORD_HASH,
                passwordHasher.hashPassword(password));

        long newUserId = db.insert(UserTable.TABLE, null, values);
        return (int) newUserId;
    }

    //---Add Weight Entry---//
    public boolean addWeight(int userId, String date, float weight) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(WeightTable.COL_USER_ID, userId);
        values.put(WeightTable.COL_DATE, date);
        values.put(WeightTable.COL_WEIGHT, weight);

        long result = db.insert(WeightTable.TABLE, null, values);
        return result != -1;
    }

    //---Retrieve User's Weight Entries---//
    public ArrayList<WeightEntry> getWeightsForUser(int userId) {
        ArrayList<WeightEntry> weights = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        String sql = "SELECT * FROM " + WeightTable.TABLE +
                " WHERE " + WeightTable.COL_USER_ID + " = ?" +
                " ORDER BY " + WeightTable.COL_ID + " DESC";

        try (Cursor cursor = db.rawQuery(sql,
                new String[]{String.valueOf(userId)})) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(0);
                String date = cursor.getString(2);
                float weight = cursor.getFloat(3);
                weights.add(new WeightEntry(id, date, weight));
            }
        }
        return weights;
    }

    //---Update Weight Entry---//
    public boolean updateWeight(int userId, int weightId,
                                String date, float weight) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(WeightTable.COL_DATE, date);
        values.put(WeightTable.COL_WEIGHT, weight);

        int rowsUpdated = db.update(
                WeightTable.TABLE,
                values,
                WeightTable.COL_ID + " = ? AND " +
                        WeightTable.COL_USER_ID + " = ?",
                new String[]{String.valueOf(weightId), String.valueOf(userId)}
        );
        return rowsUpdated > 0;
    }

    //---Delete Weight Entry---//
    public boolean deleteWeight(int userId, int weightId) {
        SQLiteDatabase db = getWritableDatabase();

        int rowsDeleted = db.delete(
                WeightTable.TABLE,
                WeightTable.COL_ID + " = ? AND " +
                        WeightTable.COL_USER_ID + " = ?",
                new String[]{String.valueOf(weightId), String.valueOf(userId)}
        );
        return rowsDeleted > 0;
    }

    //---Update Goal Weight---//
    public boolean updateGoalWeight(int userId, float goalWeight) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(UserTable.COL_GOALWEIGHT, goalWeight);

        int rowsUpdated = db.update(
                UserTable.TABLE, values,
                UserTable.COL_ID + " = ?",
                new String[]{String.valueOf(userId)}
        );
        return rowsUpdated > 0;
    }

    //---Retrieve Goal Weight---//
    public float getGoalWeight(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        float goalWeight = -1;

        String sql = "SELECT " + UserTable.COL_GOALWEIGHT +
                " FROM " + UserTable.TABLE +
                " WHERE " + UserTable.COL_ID + " = ?";

        try (Cursor cursor = db.rawQuery(sql,
                new String[]{String.valueOf(userId)})) {
            if (cursor.moveToFirst()) {
                goalWeight = cursor.getFloat(0);
            }
        }
        return goalWeight;
    }

    //---Reset Goal Weight---//
    public boolean resetGoalWeight(int userId) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(UserTable.COL_GOALWEIGHT, -1);

        int rowsUpdated = db.update(
                UserTable.TABLE, values,
                UserTable.COL_ID + " = ?",
                new String[]{String.valueOf(userId)}
        );
        return rowsUpdated > 0;
    }
}
