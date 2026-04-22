package com.example.collegeproject1;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddUserActivity extends AppCompatActivity {

    EditText etId, etPass;
    Spinner spRole;
    Button btnSave;
    ImageView ivProfile;
    View layoutProfilePic;
    DatabaseHelper dbHelper;
    Uri selectedImageUri;

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    if (selectedImageUri != null) {
                        getContentResolver().takePersistableUriPermission(selectedImageUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        ivProfile.setImageURI(selectedImageUri);
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_user);

        etId = findViewById(R.id.etNewUserId);
        etPass = findViewById(R.id.etNewUserPass);
        spRole = findViewById(R.id.spUserRole);
        btnSave = findViewById(R.id.btnSaveUser);
        ivProfile = findViewById(R.id.ivNewUserProfile);
        layoutProfilePic = findViewById(R.id.layoutProfilePic);
        dbHelper = new DatabaseHelper(this);

        layoutProfilePic.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            imagePickerLauncher.launch(intent);
        });

        String[] roles = {"Assign Role", "Admin", "Staff", "HOD", "Principal"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, roles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spRole.setAdapter(adapter);

        btnSave.setOnClickListener(v -> saveUser());
    }

    private void saveUser() {
        String id = etId.getText().toString().trim();
        String pass = etPass.getText().toString().trim();
        String role = spRole.getSelectedItem().toString();

        if (id.isEmpty() || pass.isEmpty() || role.equals("Assign Role")) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("id", id);
        values.put("password", pass);
        if (selectedImageUri != null) {
            values.put("profile_image", selectedImageUri.toString());
        }

        long result = db.insert("user", null, values);
        if (result != -1) {
            Toast.makeText(this, "User Created Successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error creating user (ID may already exist)", Toast.LENGTH_SHORT).show();
        }
    }
}
