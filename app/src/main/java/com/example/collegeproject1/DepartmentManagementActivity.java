package com.example.collegeproject1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Arrays;

public class DepartmentManagementActivity extends AppCompatActivity {

    ListView lvDepts;
    String[] departments = {"Science", "Commerce", "Arts", "Engineering", "Medical", "Law"};
    ArrayList<String> selectedDepts = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_department_management);

        lvDepts = findViewById(R.id.lvDepts);
        Button btnApply = findViewById(R.id.btnApply);

        String currentDepts = getIntent().getStringExtra("selectedDepts");
        if (currentDepts != null && !currentDepts.isEmpty()) {
            selectedDepts.addAll(Arrays.asList(currentDepts.split(", ")));
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_multiple_choice, departments);
        lvDepts.setAdapter(adapter);
        lvDepts.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);

        for (int i = 0; i < departments.length; i++) {
            if (selectedDepts.contains(departments[i])) {
                lvDepts.setItemChecked(i, true);
            }
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        btnApply.setOnClickListener(v -> {
            selectedDepts.clear();
            for (int i = 0; i < lvDepts.getCount(); i++) {
                if (lvDepts.isItemChecked(i)) {
                    selectedDepts.add(departments[i]);
                }
            }
            Intent data = new Intent();
            data.putExtra("selectedDepts", String.join(", ", selectedDepts));
            setResult(RESULT_OK, data);
            finish();
        });
    }
}