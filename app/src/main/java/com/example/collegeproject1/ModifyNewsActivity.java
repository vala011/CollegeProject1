package com.example.collegeproject1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

public class ModifyNewsActivity extends AppCompatActivity {

    EditText etNewsContent;
    Button btnApply;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_modify_news);

        etNewsContent = findViewById(R.id.etNewsContent);
        btnApply = findViewById(R.id.btnApply);

        etNewsContent.setText(getIntent().getStringExtra("news"));

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        btnApply.setOnClickListener(v -> {
            Intent data = new Intent();
            data.putExtra("news", etNewsContent.getText().toString());
            setResult(RESULT_OK, data);
            finish();
        });
    }
}