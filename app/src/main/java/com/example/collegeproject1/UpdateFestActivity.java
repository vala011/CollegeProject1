package com.example.collegeproject1;

import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Random;

public class UpdateFestActivity extends AppCompatActivity {

    EditText etFestName, etFestDate, etFestLocation, etFestDescription;
    Button btnUpdate;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_fest);

        etFestName = findViewById(R.id.etFestName);
        etFestDate = findViewById(R.id.etFestDate);
        etFestLocation = findViewById(R.id.etFestLocation);
        etFestDescription = findViewById(R.id.etFestDescription);
        btnUpdate = findViewById(R.id.btnUpdateFestSave);

        dbHelper = new DatabaseHelper(this);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        etFestDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            int year = cal.get(Calendar.YEAR);
            int month = cal.get(Calendar.MONTH);
            int day = cal.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePicker = new DatePickerDialog(this, (view, year1, month1, dayOfMonth) -> {
                String date = dayOfMonth + "/" + (month1 + 1) + "/" + year1;
                etFestDate.setText(date);
            }, year, month, day);
            datePicker.show();
        });

        btnUpdate.setOnClickListener(v -> {
            String name = etFestName.getText().toString().trim();
            String date = etFestDate.getText().toString().trim();
            String location = etFestLocation.getText().toString().trim();
            String desc = etFestDescription.getText().toString().trim();

            if (name.isEmpty() || date.isEmpty() || location.isEmpty() || desc.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("name", name);
            values.put("date", date);
            values.put("location", location);
            values.put("description", desc);
            
            // Logic to change image index randomly every time we update/insert
            values.put("image_index", new Random().nextInt(3) + 1);

            long result = db.insert("fest", null, values);
            if (result != -1) {
                Toast.makeText(this, "FEST Updated Successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error updating FEST", Toast.LENGTH_SHORT).show();
            }
        });
    }
}