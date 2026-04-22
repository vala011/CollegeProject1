package com.example.collegeproject1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

public class HomeActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    ImageView btnMenu;
    LinearLayout menuHome, menuAdminHome, menuLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        drawerLayout = findViewById(R.id.drawer_layout);
        btnMenu = findViewById(R.id.btnMenu);
        menuHome = findViewById(R.id.menuHome);
        menuAdminHome = findViewById(R.id.menuAdminHome);
        menuLogout = findViewById(R.id.menuLogout);

        // Open Drawer
        btnMenu.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        // Drawer Menu Items
        menuHome.setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.START);
            Toast.makeText(this, "You are on Staff Home", Toast.LENGTH_SHORT).show();
        });

        menuAdminHome.setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.START);
            startActivity(new Intent(this, AdminHomeActivity.class));
        });

        menuLogout.setOnClickListener(v -> {
            Toast.makeText(this, "Logged Out", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        // Main Home Cards (Staff Home Actions)
        
        // Update Attendance
        findViewById(R.id.cardAttendance).setOnClickListener(v -> 
            startActivity(new Intent(this, AttendanceActivity.class)));

        // Attendance Report (Reverted from View Marks)
        findViewById(R.id.cardAttendanceReport).setOnClickListener(v -> 
            startActivity(new Intent(this, AttendanceReportActivity.class)));

        // Add Student
        findViewById(R.id.cardAddStudent).setOnClickListener(v -> 
            startActivity(new Intent(this, AddStudentActivity.class)));

        // Timetable
        findViewById(R.id.cardTimetable).setOnClickListener(v ->
            startActivity(new Intent(this, TimetableActivity.class)));

        // Notices
        findViewById(R.id.cardNotices).setOnClickListener(v -> 
            startActivity(new Intent(this, NoticeActivity.class)));

        // Study Material
        findViewById(R.id.cardStudyMaterial).setOnClickListener(v -> 
            startActivity(new Intent(this, StudyMaterialActivity.class)));
    }
}
