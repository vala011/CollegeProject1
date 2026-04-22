package com.example.collegeproject1;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.materialswitch.MaterialSwitch;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class ResultActivity extends AppCompatActivity {

    AutoCompleteTextView spinnerDept, spinnerSemester, spinnerSubject, spinnerExamType;
    Button btnChooseFile, btnUploadMarks, btnPreview, btnClear, btnAddRow;
    TextView tvFileName;
    MaterialSwitch switchManualEntry;
    View cardManualEntry;
    TableLayout tableMarks;
    ProgressBar progressBar;
    DatabaseHelper dbHelper;
    Uri selectedFileUri;

    private final ActivityResultLauncher<Intent> filePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    selectedFileUri = result.getData().getData();
                    if (selectedFileUri != null) {
                        tvFileName.setText(getFileName(selectedFileUri));
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        dbHelper = new DatabaseHelper(this);
        initViews();
        setupSpinners();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        btnChooseFile.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("*/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            filePickerLauncher.launch(Intent.createChooser(intent, "Select Marks File (CSV/Text)"));
        });

        switchManualEntry.setOnCheckedChangeListener((buttonView, isChecked) -> {
            cardManualEntry.setVisibility(isChecked ? View.VISIBLE : View.GONE);
        });

        btnAddRow.setOnClickListener(v -> addManualRow());
        btnUploadMarks.setOnClickListener(v -> uploadData());
        btnClear.setOnClickListener(v -> clearAll());
    }

    private void initViews() {
        spinnerDept = findViewById(R.id.spinnerDept);
        spinnerSemester = findViewById(R.id.spinnerSemester);
        spinnerSubject = findViewById(R.id.spinnerSubject);
        spinnerExamType = findViewById(R.id.spinnerExamType);
        btnChooseFile = findViewById(R.id.btnChooseFile);
        btnUploadMarks = findViewById(R.id.btnUploadMarks);
        btnPreview = findViewById(R.id.btnPreview);
        btnClear = findViewById(R.id.btnClear);
        btnAddRow = findViewById(R.id.btnAddRow);
        tvFileName = findViewById(R.id.tvFileName);
        switchManualEntry = findViewById(R.id.switchManualEntry);
        cardManualEntry = findViewById(R.id.cardManualEntry);
        tableMarks = findViewById(R.id.tableMarks);
        progressBar = findViewById(R.id.uploadProgress);
    }

    private void uploadData() {
        String dept = spinnerDept.getText().toString();
        String subject = spinnerSubject.getText().toString();

        if (dept.isEmpty() || subject.isEmpty()) {
            Toast.makeText(this, "Please select Department and Subject", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnUploadMarks.setEnabled(false);

        new android.os.Handler().postDelayed(() -> {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            String currentDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Calendar.getInstance().getTime());

            if (switchManualEntry.isChecked()) {
                saveManualData(db, currentDate, subject, dept);
            } else if (selectedFileUri != null) {
                parseAndSaveFileData(selectedFileUri, db, currentDate, subject, dept);
            } else {
                Toast.makeText(this, "Please add data or select a file", Toast.LENGTH_SHORT).show();
                progressBar.setVisibility(View.GONE);
                btnUploadMarks.setEnabled(true);
                return;
            }

            progressBar.setVisibility(View.GONE);
            btnUploadMarks.setEnabled(true);
            finish();
        }, 1000);
    }

    private void parseAndSaveFileData(Uri uri, SQLiteDatabase db, String date, String subject, String dept) {
        int count = 0;
        try (InputStream is = getContentResolver().openInputStream(uri);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                
                // Splitting by comma OR tab OR semicolon to handle different file types
                String[] data = line.split("[,;\\t]"); 
                if (data.length >= 3) {
                    try {
                        ContentValues values = new ContentValues();
                        values.put("date", date);
                        values.put("roll_no", data[0].trim());
                        values.put("name", data[1].trim());
                        values.put("subject", subject);
                        values.put("marks", Integer.parseInt(data[2].trim().replaceAll("[^0-9]", "")));
                        values.put("code", dept);
                        db.insert("student", null, values);
                        count++;
                    } catch (NumberFormatException e) {
                        // Skip lines with invalid marks
                    }
                }
            }
            if (count > 0) {
                Toast.makeText(this, count + " Students imported successfully", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "No valid data found in file. Format: Roll,Name,Marks", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error: Make sure file is a Text or CSV file.", Toast.LENGTH_LONG).show();
        }
    }

    private void saveManualData(SQLiteDatabase db, String date, String subject, String dept) {
        int rowCount = tableMarks.getChildCount();
        int saved = 0;
        for (int i = 1; i < rowCount; i++) {
            TableRow row = (TableRow) tableMarks.getChildAt(i);
            String roll = ((EditText) row.getChildAt(0)).getText().toString();
            String name = ((EditText) row.getChildAt(1)).getText().toString();
            String marks = ((EditText) row.getChildAt(2)).getText().toString();

            if (!roll.isEmpty() && !name.isEmpty() && !marks.isEmpty()) {
                ContentValues values = new ContentValues();
                values.put("date", date);
                values.put("roll_no", roll);
                values.put("name", name);
                values.put("subject", subject);
                values.put("marks", Integer.parseInt(marks));
                values.put("code", dept);
                db.insert("student", null, values);
                saved++;
            }
        }
        Toast.makeText(this, saved + " Manual records saved", Toast.LENGTH_SHORT).show();
    }

    private String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (idx != -1) result = cursor.getString(idx);
                }
            }
        }
        if (result == null) {
            result = uri.getPath();
            int cut = result.lastIndexOf('/');
            if (cut != -1) result = result.substring(cut + 1);
        }
        return result;
    }

    private void setupSpinners() {
        String[] depts = {"CSE", "IT", "ECE", "ME"};
        String[] sems = {"Semester 1", "Semester 2", "Semester 3", "Semester 4", "Semester 5", "Semester 6"};
        String[] subjects = {"Mathematics", "Java", "DBMS", "OS"};
        String[] exams = {"Midterm", "Final Exam", "Unit Test"};
        
        setupAdapter(spinnerDept, depts);
        setupAdapter(spinnerSemester, sems);
        setupAdapter(spinnerSubject, subjects);
        setupAdapter(spinnerExamType, exams);
    }

    private void setupAdapter(AutoCompleteTextView tv, String[] items) {
        tv.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, items));
    }

    private void addManualRow() {
        TableRow row = new TableRow(this);
        for (String hint : new String[]{"ID", "Name", "Marks"}) {
            EditText et = new EditText(this);
            et.setHint(hint);
            et.setPadding(12, 12, 12, 12);
            if (hint.equals("Marks")) et.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
            row.addView(et);
        }
        tableMarks.addView(row);
    }

    private void clearAll() {
        tvFileName.setText("No file selected");
        selectedFileUri = null;
        int count = tableMarks.getChildCount();
        for (int i = count - 1; i > 0; i--) tableMarks.removeViewAt(i);
    }
}