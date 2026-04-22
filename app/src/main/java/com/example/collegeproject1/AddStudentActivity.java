package com.example.collegeproject1;

import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddStudentActivity extends AppCompatActivity {

    EditText etName, etRoll;
    Spinner spinDept, spinSem, spinBatch, spinSection;
    Button btnSave;
    ImageView btnBack;
    DatabaseHelper dbHelper;
    ExecutorService executor = Executors.newSingleThreadExecutor();
    Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_student);

        etName = findViewById(R.id.etStudentName);
        etRoll = findViewById(R.id.etRollNo);
        spinDept = findViewById(R.id.spinDept);
        spinSem = findViewById(R.id.spinSem);
        spinBatch = findViewById(R.id.spinBatch);
        spinSection = findViewById(R.id.spinSection);
        btnSave = findViewById(R.id.btnSaveStudent);
        btnBack = findViewById(R.id.btnBack);

        dbHelper = new DatabaseHelper(this);
        setupSpinners();

        btnBack.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String roll = etRoll.getText().toString().trim();
            String dept = spinDept.getSelectedItem().toString();
            String sem = spinSem.getSelectedItem().toString();
            String batch = spinBatch.getSelectedItem().toString();
            String section = spinSection.getSelectedItem().toString();
            
            if (name.isEmpty() || roll.isEmpty() || 
                dept.startsWith("Select") || sem.startsWith("Select") || 
                batch.startsWith("Select") || section.startsWith("Select")) {
                Toast.makeText(this, "Please fill all details and select all options", Toast.LENGTH_SHORT).show();
            } else {
                saveStudent(name, roll, dept, sem, batch, section);
            }
        });
    }

    private void saveStudent(String name, String roll, String dept, String sem, String batch, String section) {
        executor.execute(() -> {
            try {
                SQLiteDatabase db = dbHelper.getWritableDatabase();
                db.execSQL("INSERT INTO student_master(name, roll_no, dept, year, batch, session) VALUES(?,?,?,?,?,?)",
                        new Object[]{name, roll, dept, sem, batch, section});
                
                handler.post(() -> {
                    Toast.makeText(this, "Student " + name + " added to " + dept + " Database", Toast.LENGTH_LONG).show();
                    finish();
                });
            } catch (Exception e) {
                handler.post(() -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void setupSpinners() {
        String[] depts = {"Select Department", "IT", "CSE", "ME", "EE", "EC"};
        String[] sems = {"Select Semester", "1st", "2nd", "3rd", "4th", "5th", "6th"};
        String[] batches = {"Select Batch", "2023-27", "2024-28", "2025-29", "2026-30", "2027-31"};
        String[] sections = {"Select Section", "A", "B", "C", "D"};

        spinDept.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, depts));
        spinSem.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, sems));
        spinBatch.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, batches));
        spinSection.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, sections));
    }
}