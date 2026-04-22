package com.example.collegeproject1;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ResetPassUserActivity extends AppCompatActivity {

    EditText etNew, etConfirm;
    Button btnApply;
    String userId;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_pass_user);

        dbHelper = new DatabaseHelper(this);
        userId = getIntent().getStringExtra("userId");

        etNew = findViewById(R.id.etNewPassword);
        etConfirm = findViewById(R.id.etConfirmPassword);
        btnApply = findViewById(R.id.btnApply);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        btnApply.setOnClickListener(v -> {
            String p1 = etNew.getText().toString().trim();
            String p2 = etConfirm.getText().toString().trim();

            if (p1.isEmpty()) {
                Toast.makeText(this, "Please enter a new password", Toast.LENGTH_SHORT).show();
                return;
            }

            if (p1.equals(p2)) {
                // Update password directly in database
                SQLiteDatabase db = dbHelper.getWritableDatabase();
                ContentValues values = new ContentValues();
                values.put("password", p1);

                int rows = db.update("user", values, "id = ?", new String[]{userId});
                if (rows > 0) {
                    Toast.makeText(this, "Password updated successfully for " + userId, Toast.LENGTH_SHORT).show();
                    
                    // Return result to EditUserActivity so it knows the pass changed
                    Intent data = new Intent();
                    data.putExtra("password", p1);
                    setResult(RESULT_OK, data);
                    finish();
                } else {
                    Toast.makeText(this, "Error: User not found", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Passwords do not match!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}