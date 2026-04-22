package com.example.collegeproject1;

import android.content.ContentValues;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

import java.util.Arrays;

public class EditUserActivity extends AppCompatActivity {

    TextView tvUserName, tvUserRole;
    Button btnSaveChanges, btnDeleteAccount;
    MaterialCardView cardSaveBtnContainer;
    
    String userId, originalPass, originalName, originalEmail, originalRole;
    String pendingPass, pendingName, pendingEmail, pendingRole;
    
    boolean[] pendingPermissions = new boolean[8];
    boolean[] originalPermissions = new boolean[8];
    String pendingDept = "";
    String originalDept = "";
    String pendingNews = "";
    String originalNews = "";

    DatabaseHelper dbHelper;

    private final ActivityResultLauncher<Intent> detailsLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    pendingName = result.getData().getStringExtra("name");
                    pendingEmail = result.getData().getStringExtra("email");
                    if (pendingName != null) tvUserName.setText(pendingName);
                    updateSaveButtonState();
                }
            });

    private final ActivityResultLauncher<Intent> passwordLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String newPass = result.getData().getStringExtra("password");
                    if (newPass != null) {
                        pendingPass = newPass;
                        updateSaveButtonState();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_user);

        dbHelper = new DatabaseHelper(this);
        tvUserName = findViewById(R.id.tvUserName);
        tvUserRole = findViewById(R.id.tvUserRole);
        btnSaveChanges = findViewById(R.id.btnSaveChanges);
        btnDeleteAccount = findViewById(R.id.btnDeleteAccount);
        cardSaveBtnContainer = findViewById(R.id.cardSaveBtnContainer);

        // Fetch User Data from Intent
        userId = getIntent().getStringExtra("userId");
        originalPass = getIntent().getStringExtra("userPass");
        if (originalPass == null) originalPass = "";
        
        originalName = userId != null ? userId : "User";
        originalEmail = "";
        originalRole = "Staff";
        originalDept = "";
        originalNews = "";
        Arrays.fill(originalPermissions, false);

        // Sync pending states
        pendingPass = originalPass;
        pendingName = originalName;
        pendingEmail = originalEmail;
        pendingRole = originalRole;
        pendingDept = originalDept;
        pendingNews = originalNews;
        pendingPermissions = originalPermissions.clone();

        tvUserName.setText(pendingName);
        tvUserRole.setText("ID: " + userId);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // 1. Modify Details (Name/Email)
        findViewById(R.id.cardModifyDetails).setOnClickListener(v -> {
            Intent intent = new Intent(this, ModifyDetailsActivity.class);
            intent.putExtra("name", pendingName);
            intent.putExtra("email", pendingEmail);
            intent.putExtra("userId", userId);
            detailsLauncher.launch(intent);
        });

        // 2. Reset Password
        findViewById(R.id.cardResetPassword).setOnClickListener(v -> {
            Intent intent = new Intent(this, ResetPassUserActivity.class);
            intent.putExtra("userId", userId); // Pass ID to show in reset screen
            passwordLauncher.launch(intent);
        });

        // Other cards (Permissions, Logs, etc.) can be added here later
        
        btnSaveChanges.setOnClickListener(v -> commitChanges());
        btnDeleteAccount.setOnClickListener(v -> showDeleteConfirmation());

        updateSaveButtonState();
    }

    private void updateSaveButtonState() {
        // Only enable save button if the password (or other fields) has actually changed
        boolean hasChanges = !pendingPass.equals(originalPass) 
                || !pendingName.equals(originalName);
        
        btnSaveChanges.setEnabled(hasChanges);
        if (hasChanges) {
            btnSaveChanges.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#1A0DAB")));
            cardSaveBtnContainer.setCardElevation(10f);
        } else {
            btnSaveChanges.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#CCCCCC")));
            cardSaveBtnContainer.setCardElevation(0f);
        }
    }

    private void commitChanges() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("password", pendingPass);

        // Update the password for the specific userId selected from the list
        int rows = db.update("user", values, "id = ?", new String[]{userId});
        if (rows > 0) {
            Toast.makeText(this, "User updated successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
            .setTitle("Confirm Delete")
            .setMessage("Delete user " + userId + "?")
            .setPositiveButton("Delete", (dialog, which) -> deleteUser())
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void deleteUser() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int deleted = db.delete("user", "id = ?", new String[]{userId});
        if (deleted > 0) {
            Toast.makeText(this, "User deleted", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
