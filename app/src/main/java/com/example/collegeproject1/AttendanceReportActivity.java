package com.example.collegeproject1;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class AttendanceReportActivity extends AppCompatActivity {

    ListView lvAttendance;
    EditText etSearchReport;
    ImageView btnBack;
    TextView tvReportBranchInfo;
    DatabaseHelper dbHelper;
    SQLiteDatabase db;
    List<AttendanceRecord> fullList = new ArrayList<>();
    List<AttendanceRecord> filteredList = new ArrayList<>();
    AttendanceAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_report);

        lvAttendance = findViewById(R.id.lvAttendance);
        etSearchReport = findViewById(R.id.etSearchReport);
        btnBack = findViewById(R.id.btnBack);
        tvReportBranchInfo = findViewById(R.id.tvReportBranchInfo);
        
        dbHelper = new DatabaseHelper(this);
        
        loadData();

        btnBack.setOnClickListener(v -> finish());

        etSearchReport.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadData() {
        fullList.clear();
        db = dbHelper.getReadableDatabase();
        // Sorting strictly by Roll Number Ascending (101, 102, 103... 140)
        Cursor c = db.rawQuery("SELECT * FROM attendance ORDER BY CAST(roll_no AS INTEGER) ASC", null);
        
        if (c.moveToFirst()) {
            do {
                AttendanceRecord record = new AttendanceRecord();
                record.date = c.getString(c.getColumnIndexOrThrow("date"));
                record.rollNo = c.getString(c.getColumnIndexOrThrow("roll_no"));
                record.studentId = c.getString(c.getColumnIndexOrThrow("student_id"));
                record.status = c.getString(c.getColumnIndexOrThrow("status"));
                record.year = c.getString(c.getColumnIndexOrThrow("year"));
                record.dept = c.getString(c.getColumnIndexOrThrow("dept"));
                record.subject = c.getString(c.getColumnIndexOrThrow("subject"));
                record.session = c.getString(c.getColumnIndexOrThrow("session"));
                fullList.add(record);
            } while (c.moveToNext());
        }
        c.close();
        
        filteredList.clear();
        filteredList.addAll(fullList);
        
        tvReportBranchInfo.setText("All Departments (" + fullList.size() + " Records)");
        
        adapter = new AttendanceAdapter();
        lvAttendance.setAdapter(adapter);
    }

    private void filter(String text) {
        filteredList.clear();
        if (text.isEmpty()) {
            filteredList.addAll(fullList);
            tvReportBranchInfo.setText("All Departments (" + fullList.size() + " Records)");
        } else {
            String query = text.toLowerCase();
            String foundDept = "";
            for (AttendanceRecord item : fullList) {
                if (item.rollNo.toLowerCase().contains(query) || 
                    item.studentId.toLowerCase().contains(query) || 
                    item.dept.toLowerCase().contains(query)) {
                    filteredList.add(item);
                    foundDept = item.dept; // Keep track of department
                }
            }
            
            if (filteredList.size() > 0) {
                // If filtering by a specific dept, show it in header
                if (query.equals("it") || query.equals("cse") || query.equals("me") || query.equals("ee") || query.equals("ec")) {
                    tvReportBranchInfo.setText("Department: " + query.toUpperCase() + " (" + filteredList.size() + " Records)");
                } else {
                    tvReportBranchInfo.setText("Showing Search Results (" + filteredList.size() + ")");
                }
            } else {
                tvReportBranchInfo.setText("No Records Found");
            }
        }
        adapter.notifyDataSetChanged();
    }

    static class AttendanceRecord {
        String date, rollNo, studentId, status, year, dept, subject, session;
    }

    class AttendanceAdapter extends BaseAdapter {
        @Override
        public int getCount() { return filteredList.size(); }
        @Override
        public Object getItem(int position) { return filteredList.get(position); }
        @Override
        public long getItemId(int position) { return position; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(AttendanceReportActivity.this).inflate(R.layout.attendance_row, parent, false);
            }
            AttendanceRecord record = filteredList.get(position);
            
            ((TextView) convertView.findViewById(R.id.tvDate)).setText(record.date);
            ((TextView) convertView.findViewById(R.id.tvRollNo)).setText(record.rollNo);
            ((TextView) convertView.findViewById(R.id.tvId)).setText(record.studentId);
            ((TextView) convertView.findViewById(R.id.tvStatus)).setText(record.status);
            ((TextView) convertView.findViewById(R.id.tvYear)).setText(record.year);
            ((TextView) convertView.findViewById(R.id.tvDept)).setText(record.dept);
            ((TextView) convertView.findViewById(R.id.tvSubject)).setText(record.subject);
            ((TextView) convertView.findViewById(R.id.tvSession)).setText(record.session);
            
            return convertView;
        }
    }
}