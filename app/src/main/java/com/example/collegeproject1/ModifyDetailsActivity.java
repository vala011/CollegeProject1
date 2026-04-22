package com.example.collegeproject1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

public class ModifyDetailsActivity extends AppCompatActivity {

    EditText etName, etEmail, etEmployeeId;
    Button btnApply;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_modify_details);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etEmployeeId = findViewById(R.id.etEmployeeId);
        btnApply = findViewById(R.id.btnApply);

        etName.setText(getIntent().getStringExtra("name"));
        etEmail.setText(getIntent().getStringExtra("email"));
        etEmployeeId.setText(getIntent().getStringExtra("userId"));

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        btnApply.setOnClickListener(v -> {
            Intent intent = new Intent();
            intent.putExtra("name", etName.getText().toString());
            intent.putExtra("email", etEmail.getText().toString());
            setResult(RESULT_OK, intent);
            finish();
        });
    }
}