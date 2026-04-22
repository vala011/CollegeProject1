package com.example.collegeproject1;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AttendanceActivity extends AppCompatActivity {

    Spinner spinDepartment, spinSemester, spinBatch, spinSection;
    Button btnSearch, btnSaveAttendance;
    EditText etAttendanceDate;
    TextView tvTotalCount, tvPresentCount, tvAbsentCount;
    RecyclerView rvStudents;
    ImageView btnBack;
    
    DatabaseHelper dbHelper;
    SQLiteDatabase db;
    ExecutorService executor = Executors.newSingleThreadExecutor();
    Handler handler = new Handler(Looper.getMainLooper());
    
    List<StudentAttendanceAdapter.StudentAttendance> studentList = new ArrayList<>();
    StudentAttendanceAdapter adapter;
    Calendar calendar = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance);

        spinDepartment = findViewById(R.id.spinBranch);
        spinSemester = findViewById(R.id.spinSemester);
        spinBatch = findViewById(R.id.spinBatch);
        spinSection = findViewById(R.id.spinSection);
        btnSearch = findViewById(R.id.btnSearch);
        btnSaveAttendance = findViewById(R.id.btnSaveAttendance);
        etAttendanceDate = findViewById(R.id.etAttendanceDate);
        btnBack = findViewById(R.id.btnBack);
        
        tvTotalCount = findViewById(R.id.tvTotalCount);
        tvPresentCount = findViewById(R.id.tvPresentCount);
        tvAbsentCount = findViewById(R.id.tvAbsentCount);
        rvStudents = findViewById(R.id.rvStudents);

        dbHelper = new DatabaseHelper(this);
        setupSpinners();
        setupRecyclerView();

        btnBack.setOnClickListener(v -> finish());

        updateLabel();
        etAttendanceDate.setOnClickListener(v -> {
            new DatePickerDialog(AttendanceActivity.this, (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                updateLabel();
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnSearch.setOnClickListener(v -> {
            String dept = spinDepartment.getSelectedItem().toString();
            if (dept.equals("Select Department")) {
                Toast.makeText(this, "Please select Department", Toast.LENGTH_SHORT).show();
                return;
            }
            loadStudentsFromDB(dept);
        });

        btnSaveAttendance.setOnClickListener(v -> {
            if (studentList.isEmpty()) {
                Toast.makeText(this, "No students to save.", Toast.LENGTH_SHORT).show();
                return;
            }
            saveAttendance();
        });
    }

    private void setupRecyclerView() {
        rvStudents.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StudentAttendanceAdapter(studentList, this::updateSummary);
        rvStudents.setAdapter(adapter);
    }

    private void loadStudentsFromDB(String dept) {
        executor.execute(() -> {
            db = dbHelper.getReadableDatabase();
            // Checking how many students exist for this department
            Cursor countCursor = db.rawQuery("SELECT COUNT(*) FROM student_master WHERE dept=?", new String[]{dept});
            countCursor.moveToFirst();
            int count = countCursor.getInt(0);
            countCursor.close();

            // If less than 40, pre-populate to reach 40 records
            if (count < 40) {
                prePopulateDepartment(dept, count);
            }

            Cursor cursor = db.rawQuery("SELECT * FROM student_master WHERE dept=? ORDER BY CAST(roll_no AS INTEGER) ASC", new String[]{dept});
            
            List<StudentAttendanceAdapter.StudentAttendance> tempBoard = new ArrayList<>();
            if (cursor.moveToFirst()) {
                int i = 1;
                do {
                    String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                    String roll = cursor.getString(cursor.getColumnIndexOrThrow("roll_no"));
                    tempBoard.add(new StudentAttendanceAdapter.StudentAttendance(i + ". " + name, roll));
                    i++;
                } while (cursor.moveToNext());
            }
            cursor.close();

            handler.post(() -> {
                studentList.clear();
                studentList.addAll(tempBoard);
                adapter.notifyDataSetChanged();
                updateSummary();
            });
        });
    }

    private void prePopulateDepartment(String dept, int currentCount) {
        db = dbHelper.getWritableDatabase();
        int startRoll;
        switch (dept) {
            case "IT": startRoll = 101; break;
            case "CSE": startRoll = 201; break;
            case "ME": startRoll = 301; break;
            case "EE": startRoll = 401; break;
            case "EC": startRoll = 501; break;
            default: startRoll = 601; break;
        }

        String[] firstNames = {"Amit", "Rahul", "Priya", "Sneha", "Vikram", "Anjali", "Rohan", "Suresh", "Manoj", "Deepa", 
                              "Karan", "Pooja", "Arjun", "Neha", "Sunil", "Asha", "Vijay", "Rani", "Sanjay", "Kavita"};
        String[] lastNames = {"Sharma", "Verma", "Patel", "Mehta", "Singh", "Gupta", "Kumar", "Joshi", "Mishra", "Yadav"};

        db.beginTransaction();
        try {
            // Add students until we have 40
            for (int i = currentCount; i < 40; i++) {
                String name = firstNames[i % firstNames.length] + " " + lastNames[i % lastNames.length];
                // If it's the second cycle of names, append a number to keep it unique-ish
                if (i >= firstNames.length) {
                    name += " " + (i / firstNames.length + 1);
                }
                String roll = String.valueOf(startRoll + i);
                db.execSQL("INSERT INTO student_master(name, roll_no, dept, year) VALUES(?,?,?,?)",
                        new Object[]{name, roll, dept, "First"});
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private void updateSummary() {
        int total = studentList.size();
        int present = 0;
        for (StudentAttendanceAdapter.StudentAttendance s : studentList) {
            if (s.isPresent()) present++;
        }
        tvTotalCount.setText(String.valueOf(total));
        tvPresentCount.setText(String.valueOf(present));
        tvAbsentCount.setText(String.valueOf(total - present));
    }

    private void saveAttendance() {
        String date = etAttendanceDate.getText().toString();
        String dept = spinDepartment.getSelectedItem().toString();
        String sem = spinSemester.getSelectedItem().toString();
        String section = spinSection.getSelectedItem().toString();

        executor.execute(() -> {
            db = dbHelper.getWritableDatabase();
            db.beginTransaction();
            try {
                db.delete("attendance", "date=? AND dept=? AND session=?", new String[]{date, dept, section});
                for (StudentAttendanceAdapter.StudentAttendance student : studentList) {
                    String status = student.isPresent() ? "Present" : "Absent";
                    db.execSQL("INSERT INTO attendance(name, date, status, roll_no, student_id, year, dept, subject, session) VALUES(?,?,?,?,?,?,?,?,?)",
                            new Object[]{student.getName(), date, status, student.getRollNo(), "STU" + student.getRollNo(), sem, dept, "17CST54", section});
                }
                db.setTransactionSuccessful();
                handler.post(() -> {
                    Toast.makeText(this, "Attendance Saved Successfully!", Toast.LENGTH_LONG).show();
                    // Open Report automatically after saving
                    startActivity(new Intent(AttendanceActivity.this, AttendanceReportActivity.class));
                    finish();
                });
            } catch (Exception e) {
                handler.post(() -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            } finally {
                db.endTransaction();
            }
        });
    }

    private void updateLabel() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        etAttendanceDate.setText(sdf.format(calendar.getTime()));
    }

    private void setupSpinners() {
        String[] departments = {"Select Department", "IT", "CSE", "ME", "EE", "EC"};
        String[] semesters = {"Select Semester", "First", "Second", "Third", "Final"};
        String[] batches = {"Select Batch", "2021-25", "2022-26", "2023-27", "2024-28"};
        String[] sections = {"Select Section", "1", "2", "3", "4"};

        spinDepartment.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, departments));
        spinSemester.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, semesters));
        spinBatch.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, batches));
        spinSection.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, sections));
    }
}
