package com.example.collegeproject1;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class AccessLogsActivity extends AppCompatActivity {

    ListView lvLogs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_access_logs);

        lvLogs = findViewById(R.id.lvLogs);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        List<String> logs = new ArrayList<>();
        logs.add("User logged in - 2024-05-20 10:00 AM");
        logs.add("Edited Marks for Student ID 101 - 2024-05-20 10:30 AM");
        logs.add("Created User: Staff_05 - 2024-05-20 11:00 AM");
        logs.add("Updated Profile Photo - 2024-05-19 04:15 PM");
        logs.add("Changed Password - 2024-05-18 09:30 AM");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, logs);
        lvLogs.setAdapter(adapter);
    }
}