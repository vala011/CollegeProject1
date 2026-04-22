package com.example.collegeproject1;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "college.db";
    public static final int DB_VERSION = 22; 

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS student(id INTEGER PRIMARY KEY AUTOINCREMENT, date TEXT, roll_no TEXT, name TEXT, code TEXT, subject TEXT, marks INTEGER)");
        db.execSQL("CREATE TABLE IF NOT EXISTS attendance(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, date TEXT, status TEXT, roll_no TEXT, student_id TEXT, year TEXT, dept TEXT, subject TEXT, session TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS user(id TEXT PRIMARY KEY, password TEXT, profile_image TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS student_master(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, roll_no TEXT, dept TEXT, year TEXT, batch TEXT, session TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS timetable(id INTEGER PRIMARY KEY AUTOINCREMENT, day TEXT, time TEXT, subject TEXT, teacher TEXT, room TEXT, color TEXT, icon_res INTEGER)");
        db.execSQL("CREATE TABLE IF NOT EXISTS study_material(id INTEGER PRIMARY KEY AUTOINCREMENT, category TEXT, file_name TEXT, file_size TEXT, file_type TEXT, content TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS notice(id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, date TEXT, desc TEXT, pdf_name TEXT, pdf_path TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS fest(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "date TEXT, " +
                "location TEXT, " +
                "description TEXT, " +
                "image_index INTEGER DEFAULT 0)");

        db.execSQL("INSERT OR IGNORE INTO user(id, password) VALUES('admin','1234')");
        db.execSQL("INSERT OR IGNORE INTO user(id, password) VALUES('John Doe','staff123')");
        db.execSQL("INSERT OR IGNORE INTO user(id, password) VALUES('Jane Smith','staff456')");
        db.execSQL("INSERT OR IGNORE INTO user(id, password) VALUES('Staff_01','pass123')");

        db.execSQL("INSERT INTO fest(name, date, location, description, image_index) VALUES('Tech Fest 2026', '15/03/2026', 'College Ground', 'A technical and cultural fest.', 0)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 22) {
            // Ensure attendance table has all columns
            try { db.execSQL("ALTER TABLE attendance ADD COLUMN year TEXT"); } catch (Exception e) {}
            try { db.execSQL("ALTER TABLE attendance ADD COLUMN dept TEXT"); } catch (Exception e) {}
            try { db.execSQL("ALTER TABLE attendance ADD COLUMN subject TEXT"); } catch (Exception e) {}
            try { db.execSQL("ALTER TABLE attendance ADD COLUMN session TEXT"); } catch (Exception e) {}
            
            // Ensure student table has all columns
            try { db.execSQL("ALTER TABLE student ADD COLUMN subject TEXT"); } catch (Exception e) {}
            try { db.execSQL("ALTER TABLE student ADD COLUMN marks INTEGER DEFAULT 0"); } catch (Exception e) {}
            
            // Fix user profile
            try { db.execSQL("ALTER TABLE user ADD COLUMN profile_image TEXT"); } catch (Exception e) {}
        }
    }
}
