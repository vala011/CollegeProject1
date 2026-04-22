package com.example.collegeproject1;

import android.content.res.ColorStateList;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ResultReportActivity extends AppCompatActivity {

    private static final String TAG = "ResultReportActivity";
    private RecyclerView rvResults;
    private EditText etSearch;
    private LinearLayout emptyState;
    private SwipeRefreshLayout swipeRefresh;
    private Spinner spinnerDept, spinnerSem;
    
    private DatabaseHelper dbHelper;
    private final List<StudentResult> fullList = new ArrayList<>();
    private final List<StudentResult> filteredList = new ArrayList<>();
    private ResultAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result_report);

        dbHelper = new DatabaseHelper(this);
        initViews();
        setupFilters();

        rvResults.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ResultAdapter(filteredList);
        rvResults.setAdapter(adapter);

        loadData();

        swipeRefresh.setOnRefreshListener(() -> {
            loadData();
            swipeRefresh.setRefreshing(false);
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void initViews() {
        rvResults = findViewById(R.id.rvResults);
        etSearch = findViewById(R.id.etSearchReport);
        emptyState = findViewById(R.id.emptyState);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        spinnerDept = findViewById(R.id.spinnerDeptReport);
        spinnerSem = findViewById(R.id.spinnerYearReport);
    }

    private void setupFilters() {
        String[] depts = {"All Dept", "IT", "CSE", "ME", "EE", "EC"};
        String[] sems = {"All Year", "First", "Second", "Third", "Final"};

        spinnerDept.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, depts));
        spinnerSem.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, sems));

        AdapterView.OnItemSelectedListener filterListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                applyFilters();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };

        spinnerDept.setOnItemSelectedListener(filterListener);
        spinnerSem.setOnItemSelectedListener(filterListener);
    }

    private void loadData() {
        fullList.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        try (Cursor c = db.rawQuery("SELECT * FROM student ORDER BY id DESC", null)) {
            if (c.moveToFirst()) {
                do {
                    StudentResult r = new StudentResult();
                    r.id = c.getInt(c.getColumnIndexOrThrow("id"));
                    r.rollNo = c.getString(c.getColumnIndexOrThrow("roll_no"));
                    r.name = c.getString(c.getColumnIndexOrThrow("name"));
                    r.subject = c.getString(c.getColumnIndexOrThrow("subject"));
                    r.marks = c.getInt(c.getColumnIndexOrThrow("marks"));
                    r.dept = c.getString(c.getColumnIndexOrThrow("code"));
                    r.grade = calculateGrade(r.marks);
                    r.isPass = r.marks >= 40;
                    fullList.add(r);
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading data", e);
        }
        applyFilters();
    }

    private void applyFilters() {
        String query = etSearch.getText().toString().toLowerCase();
        String selDept = spinnerDept.getSelectedItem().toString();

        filteredList.clear();
        for (StudentResult r : fullList) {
            boolean matchesSearch = r.name.toLowerCase().contains(query) || r.rollNo.contains(query);
            boolean matchesDept = selDept.equals("All Dept") || (r.dept != null && r.dept.equals(selDept));

            if (matchesSearch && matchesDept) {
                filteredList.add(r);
            }
        }
        updateUI();
    }

    private void updateUI() {
        if (filteredList.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            rvResults.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            rvResults.setVisibility(View.VISIBLE);
        }
        adapter.notifyDataSetChanged();
    }

    private String calculateGrade(int marks) {
        if (marks >= 90) return "A+";
        if (marks >= 80) return "A";
        if (marks >= 70) return "B";
        if (marks >= 60) return "C";
        if (marks >= 40) return "D";
        return "F";
    }

    static class StudentResult {
        int id, marks;
        String rollNo, name, subject, grade, dept;
        boolean isPass = false;
    }

    static class ResultAdapter extends RecyclerView.Adapter<ResultAdapter.ViewHolder> {
        private final List<StudentResult> dataList;
        public ResultAdapter(List<StudentResult> list) { this.dataList = list; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student_marks, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            StudentResult r = dataList.get(position);
            holder.tvName.setText(r.name);
            holder.tvId.setText(String.format(Locale.getDefault(), "ID: %s", r.rollNo));
            holder.tvMarks.setText(String.format(Locale.getDefault(), "%d/100", r.marks));
            holder.tvGrade.setText(String.format(Locale.getDefault(), "Grade: %s", r.grade));

            if (r.isPass) {
                holder.tvStatus.setText("PASS");
                holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E8F5E9")));
                holder.tvStatus.setTextColor(Color.parseColor("#4CAF50"));
            } else {
                holder.tvStatus.setText("FAIL");
                holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFEBEE")));
                holder.tvStatus.setTextColor(Color.parseColor("#D32F2F"));
            }
        }

        @Override
        public int getItemCount() { return dataList.size(); }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvId, tvMarks, tvGrade, tvStatus;
            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvStudentName);
                tvId = itemView.findViewById(R.id.tvStudentId);
                tvMarks = itemView.findViewById(R.id.tvMarks);
                tvGrade = itemView.findViewById(R.id.tvGrade);
                tvStatus = itemView.findViewById(R.id.tvStatus);
            }
        }
    }
}
