package com.example.collegeproject1;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

public class AdminHomeActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    ImageView btnMenu;
    LinearLayout menuStaffHome, menuAdminHome, menuLogout;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_home);

        dbHelper = new DatabaseHelper(this);
        drawerLayout = findViewById(R.id.drawer_layout);
        btnMenu = findViewById(R.id.btnMenu);
        menuStaffHome = findViewById(R.id.menuStaffHome);
        menuAdminHome = findViewById(R.id.menuAdminHome);
        menuLogout = findViewById(R.id.menuLogout);

        btnMenu.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        menuStaffHome.setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.START);
            startActivity(new Intent(this, HomeActivity.class));
        });

        menuAdminHome.setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.START);
            Toast.makeText(this, "Already on Admin Home", Toast.LENGTH_SHORT).show();
        });

        menuLogout.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        // Create User
        findViewById(R.id.cardCreateUser).setOnClickListener(v -> 
            startActivity(new Intent(this, AddUserActivity.class)));

        // Update User
        findViewById(R.id.cardUpdateUser).setOnClickListener(v -> 
            startActivity(new Intent(this, UpdateUserActivity.class)));

        // Import Marks
        findViewById(R.id.cardImportMarks).setOnClickListener(v -> 
            startActivity(new Intent(this, ResultActivity.class)));

        // View Marks (Subject Wise)
        findViewById(R.id.cardViewMarks).setOnClickListener(v -> 
            startActivity(new Intent(this, ResultReportActivity.class)));

        // Fest Detail
        findViewById(R.id.cardFestDetail).setOnClickListener(v -> {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            try (Cursor cursor = db.rawQuery("SELECT * FROM fest ORDER BY id DESC LIMIT 1", null)) {
                if (cursor.moveToFirst()) {
                    Intent intent = new Intent(this, FestDetailActivity.class);
                    intent.putExtra("name", cursor.getString(cursor.getColumnIndexOrThrow("name")));
                    intent.putExtra("date", cursor.getString(cursor.getColumnIndexOrThrow("date")));
                    intent.putExtra("location", cursor.getString(cursor.getColumnIndexOrThrow("location")));
                    intent.putExtra("desc", cursor.getString(cursor.getColumnIndexOrThrow("description")));
                    intent.putExtra("imageIndex", cursor.getInt(cursor.getColumnIndexOrThrow("image_index")));
                    startActivity(intent);
                } else {
                    Toast.makeText(this, "No Fest details found.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        findViewById(R.id.cardFest).setOnClickListener(v ->
            startActivity(new Intent(this, FestListActivity.class)));

        findViewById(R.id.cardUpdateFest).setOnClickListener(v -> 
            startActivity(new Intent(this, UpdateFestActivity.class)));
    }
}