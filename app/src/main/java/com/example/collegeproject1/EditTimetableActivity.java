package com.example.collegeproject1;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EditTimetableActivity extends AppCompatActivity {

    Spinner spinDay;
    EditText etSub1, etTime1, etTeach1, etRoom1;
    EditText etSub2, etTime2, etTeach2, etRoom2;
    EditText etSub3, etTime3, etTeach3, etRoom3;
    Button btnUpdate;
    ImageView btnBack;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_timetable);

        dbHelper = new DatabaseHelper(this);
        
        spinDay = findViewById(R.id.spinEditDay);
        etSub1 = findViewById(R.id.etSubject1);
        etTime1 = findViewById(R.id.etTime1);
        etTeach1 = findViewById(R.id.etTeacher1);
        etRoom1 = findViewById(R.id.etRoom1);
        
        etSub2 = findViewById(R.id.etSubject2);
        etTime2 = findViewById(R.id.etTime2);
        etTeach2 = findViewById(R.id.etTeacher2);
        etRoom2 = findViewById(R.id.etRoom2);
        
        etSub3 = findViewById(R.id.etSubject3);
        etTime3 = findViewById(R.id.etTime3);
        etTeach3 = findViewById(R.id.etTeacher3);
        etRoom3 = findViewById(R.id.etRoom3);
        
        btnUpdate = findViewById(R.id.btnUpdateDB);
        btnBack = findViewById(R.id.btnBack);

        setupSpinner();
        btnBack.setOnClickListener(v -> finish());

        btnUpdate.setOnClickListener(v -> {
            saveToDB();
        });
    }

    private void setupSpinner() {
        String[] days = {"MON", "TUE", "WED", "THU", "FRI"};
        spinDay.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, days));
    }

    private void saveToDB() {
        String day = spinDay.getSelectedItem().toString();
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        
        // Clear old entries for this day
        db.delete("timetable", "day=?", new String[]{day});
        
        // Insert Entry 1
        insertEntry(db, day, etTime1.getText().toString(), etSub1.getText().toString(), etTeach1.getText().toString(), etRoom1.getText().toString(), "#1A0DAB", R.drawable.ic_student);
        // Insert Entry 2
        insertEntry(db, day, etTime2.getText().toString(), etSub2.getText().toString(), etTeach2.getText().toString(), etRoom2.getText().toString(), "#1A0DAB", R.drawable.ic_fest_1);
        // Insert Entry 3
        insertEntry(db, day, etTime3.getText().toString(), etSub3.getText().toString(), etTeach3.getText().toString(), etRoom3.getText().toString(), "#FF7043", R.drawable.ic_clipboard);

        Toast.makeText(this, "Timetable Updated for " + day, Toast.LENGTH_SHORT).show();
        finish();
    }

    private void insertEntry(SQLiteDatabase db, String day, String time, String sub, String teach, String room, String color, int icon) {
        if (!sub.isEmpty()) {
            db.execSQL("INSERT INTO timetable(day, time, subject, teacher, room, color, icon_res) VALUES(?,?,?,?,?,?,?)",
                    new Object[]{day, time, sub, teach, room, color, icon});
        }
    }
}