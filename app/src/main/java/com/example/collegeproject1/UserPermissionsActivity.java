package com.example.collegeproject1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import java.util.ArrayList;

public class UserPermissionsActivity extends AppCompatActivity {

    LinearLayout container;
    String[] permissions = {"Edit Marks", "Add News", "Create User", "View Dept", "Upload Result", "View Logs", "Delete User", "Export Data"};
    boolean[] states;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_permissions);

        container = findViewById(R.id.containerPermissions);
        states = getIntent().getBooleanArrayExtra("permissions");
        if (states == null) states = new boolean[permissions.length];

        for (int i = 0; i < permissions.length; i++) {
            SwitchCompat sw = new SwitchCompat(this);
            sw.setText(permissions[i]);
            sw.setPadding(0, 20, 0, 20);
            sw.setChecked(states[i]);
            final int index = i;
            sw.setOnCheckedChangeListener((buttonView, isChecked) -> states[index] = isChecked);
            container.addView(sw);
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnApply).setOnClickListener(v -> {
            Intent data = new Intent();
            data.putExtra("permissions", states);
            setResult(RESULT_OK, data);
            finish();
        });
    }
}