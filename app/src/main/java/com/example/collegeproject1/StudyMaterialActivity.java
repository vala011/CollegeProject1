package com.example.collegeproject1;

import android.app.AlertDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.NotificationCompat;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class StudyMaterialActivity extends AppCompatActivity {

    RecyclerView rvStudyMaterial;
    ImageView btnBack, btnUpload;
    private static final String CHANNEL_ID = "study_download_channel";
    DatabaseHelper dbHelper;
    List<StudyCategory> categoryList = new ArrayList<>();
    CategoryAdapter adapter;

    private final ActivityResultLauncher<String> pickPdfLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    showUploadDialog(uri);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_study_material);

        dbHelper = new DatabaseHelper(this);
        rvStudyMaterial = findViewById(R.id.rvStudyMaterial);
        btnBack = findViewById(R.id.btnBack);
        btnUpload = findViewById(R.id.btnUpload);

        btnBack.setOnClickListener(v -> finish());
        btnUpload.setOnClickListener(v -> pickPdfLauncher.launch("application/pdf"));

        createNotificationChannel();
        
        adapter = new CategoryAdapter(categoryList);
        rvStudyMaterial.setLayoutManager(new LinearLayoutManager(this));
        rvStudyMaterial.setAdapter(adapter);

        refreshData();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Study Downloads", NotificationManager.IMPORTANCE_HIGH);
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }

    private void refreshData() {
        categoryList.clear();

        // 1. Setup Categories with Hardcoded Data (Existing ones)
        StudyCategory math = new StudyCategory("Mathematics", "#1E88E5", R.drawable.ic_calendar, new ArrayList<>());
        math.files.add(new StudyFile("Algebra Notes", "432 KB", "pdf", "TOPICS:\n- Linear Equations\n- Quadratic Equations\n- Polynomials\n- Complex Numbers", null));
        math.files.add(new StudyFile("Calculus Notes", "512 KB", "pdf", "TOPICS:\n- Limits and Continuity\n- Derivatives\n- Integration", null));

        StudyCategory physics = new StudyCategory("Physics", "#FFB300", R.drawable.ic_book, new ArrayList<>());
        physics.files.add(new StudyFile("Physics Notes", "674 KB", "pdf", "TOPICS:\n- Thermodynamics\n- Kinematics\n- Electrostatics", null));

        StudyCategory chemistry = new StudyCategory("Chemistry", "#F4511E", R.drawable.ic_fest_1, new ArrayList<>());
        chemistry.files.add(new StudyFile("Organic Chemistry Notes", "512 KB", "pdf", "TOPICS:\n- Hydrocarbons\n- Alcohols & Phenols", null));

        StudyCategory cs = new StudyCategory("Computer Science", "#43A047", R.drawable.ic_clipboard, new ArrayList<>());
        cs.files.add(new StudyFile("Data Structures PDF", "12 MB", "pdf", "TOPICS:\n- Arrays & Linked Lists\n- Stacks & Queues", null));
        cs.files.add(new StudyFile("DBMS Presentation", "562 KB", "pdf", "TOPICS:\n- SQL Queries\n- Normalization", null));

        categoryList.add(math);
        categoryList.add(physics);
        categoryList.add(chemistry);
        categoryList.add(cs);

        // 2. Load Uploaded Files from Database
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM study_material", null);
        if (cursor.moveToFirst()) {
            do {
                String catName = cursor.getString(cursor.getColumnIndexOrThrow("category"));
                String fileName = cursor.getString(cursor.getColumnIndexOrThrow("file_name"));
                String localPath = cursor.getString(cursor.getColumnIndexOrThrow("content")); // We store path in 'content' for uploaded files
                
                StudyFile uploadedFile = new StudyFile(fileName, "User PDF", "pdf", null, localPath);
                for (StudyCategory sc : categoryList) {
                    if (sc.name.equalsIgnoreCase(catName)) {
                        sc.files.add(uploadedFile);
                        break;
                    }
                }
            } while (cursor.moveToNext());
        }
        cursor.close();

        adapter.notifyDataSetChanged();
    }

    private void showUploadDialog(Uri uri) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_upload_study, null);
        EditText etTitle = dialogView.findViewById(R.id.etFileTitle);
        Spinner spCategory = dialogView.findViewById(R.id.spCategory);

        String[] categories = {"Mathematics", "Physics", "Chemistry", "Computer Science"};
        spCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories));

        new AlertDialog.Builder(this)
                .setTitle("Upload Your PDF")
                .setView(dialogView)
                .setPositiveButton("Upload", (dialog, which) -> {
                    String title = etTitle.getText().toString().trim();
                    String category = spCategory.getSelectedItem().toString();
                    if (!title.isEmpty()) {
                        handleFileUpload(uri, title, category);
                    } else {
                        Toast.makeText(this, "Title is required", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void handleFileUpload(Uri uri, String title, String category) {
        try {
            // Save actual PDF to internal storage
            File storageDir = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
            String localFileName = "uploaded_" + System.currentTimeMillis() + ".pdf";
            File localFile = new File(storageDir, localFileName);

            InputStream is = getContentResolver().openInputStream(uri);
            OutputStream os = new FileOutputStream(localFile);
            byte[] buffer = new byte[1024];
            int length;
            while ((length = is.read(buffer)) > 0) {
                os.write(buffer, 0, length);
            }
            os.close();
            is.close();

            // Save info to Database
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("category", category);
            values.put("file_name", title);
            values.put("file_size", "Uploaded");
            values.put("file_type", "pdf");
            values.put("content", localFile.getAbsolutePath()); // Path saved here
            db.insert("study_material", null, values);

            Toast.makeText(this, "PDF Uploaded Successfully!", Toast.LENGTH_SHORT).show();
            refreshData();

        } catch (Exception e) {
            Toast.makeText(this, "Upload failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void openUploadedPDF(File file) {
        Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".provider", file);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, "application/pdf");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "No PDF viewer app found", Toast.LENGTH_SHORT).show();
        }
    }

    private void generateStaticPDF(String fileName, String content) {
        PdfDocument document = new PdfDocument();
        Paint paint = new Paint();
        for (int i = 1; i <= 5; i++) {
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(400, 600, i).create();
            PdfDocument.Page page = document.startPage(pageInfo);
            Canvas canvas = page.getCanvas();
            paint.setColor(Color.parseColor("#2E7D32"));
            canvas.drawRect(0, 0, 400, 50, paint);
            paint.setColor(Color.WHITE);
            paint.setTextSize(18);
            paint.setFakeBoldText(true);
            canvas.drawText("STUDY NOTES - PAGE " + i, 110, 32, paint);
            paint.setColor(Color.BLACK);
            paint.setTextSize(14);
            canvas.drawText("Subject: " + fileName, 20, 80, paint);
            paint.setTextSize(12);
            paint.setFakeBoldText(false);
            if (i == 1) {
                int y = 120;
                String[] lines = content.split("\n");
                for (String line : lines) {
                    canvas.drawText(line, 30, y, paint);
                    y += 20;
                }
            } else {
                canvas.drawText("Extra detailed info on page " + i, 30, 150, paint);
            }
            paint.setColor(Color.GRAY);
            paint.setTextSize(10);
            canvas.drawText("Page " + i + " of 5 | College System", 100, 580, paint);
            document.finishPage(page);
        }

        File file = new File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), fileName.replace(" ", "_") + ".pdf");
        try {
            document.writeTo(new FileOutputStream(file));
            document.close();
            showNotification(fileName, file);
            openUploadedPDF(file); // Reuse open logic
        } catch (Exception e) {
            Toast.makeText(this, "Error generating PDF", Toast.LENGTH_SHORT).show();
        }
    }

    private void showNotification(String fileName, File file) {
        Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".provider", file);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, "application/pdf");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pi = PendingIntent.getActivity(this, (int)System.currentTimeMillis(), intent, flags);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_sys_download_done)
                .setContentTitle("Download Finished")
                .setContentText(fileName + " (5 Pages) is ready.")
                .setContentIntent(pi)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH);
        getSystemService(NotificationManager.class).notify((int)System.currentTimeMillis(), builder.build());
    }

    static class StudyCategory {
        String name, color; int iconRes; List<StudyFile> files;
        public StudyCategory(String name, String color, int iconRes, List<StudyFile> files) {
            this.name = name; this.color = color; this.iconRes = iconRes; this.files = files;
        }
    }

    static class StudyFile {
        String name, size, type, staticContent, localPath;
        public StudyFile(String name, String size, String type, String staticContent, String localPath) {
            this.name = name; this.size = size; this.type = type; this.staticContent = staticContent; this.localPath = localPath;
        }
    }

    class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {
        List<StudyCategory> list;
        CategoryAdapter(List<StudyCategory> list) { this.list = list; }
        @NonNull @Override public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_study_category, parent, false));
        }
        @Override public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            StudyCategory cat = list.get(position);
            holder.tvName.setText(cat.name);
            holder.card.setCardBackgroundColor(Color.parseColor(cat.color));
            holder.ivIcon.setImageResource(cat.iconRes);
            holder.rvFiles.setLayoutManager(new LinearLayoutManager(holder.itemView.getContext()));
            holder.rvFiles.setAdapter(new FileAdapter(cat.files));
        }
        @Override public int getItemCount() { return list.size(); }
        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName; CardView card; ImageView ivIcon; RecyclerView rvFiles;
            ViewHolder(View v) { super(v);
                tvName = v.findViewById(R.id.tvCategoryName); card = v.findViewById(R.id.cardCategory);
                ivIcon = v.findViewById(R.id.ivCategoryIcon); rvFiles = v.findViewById(R.id.rvFiles);
            }
        }
    }

    class FileAdapter extends RecyclerView.Adapter<FileAdapter.ViewHolder> {
        List<StudyFile> files;
        FileAdapter(List<StudyFile> files) { this.files = files; }
        @NonNull @Override public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_study_file, parent, false));
        }
        @Override public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            StudyFile file = files.get(position);
            holder.tvName.setText(file.name);
            holder.tvSize.setText(file.size);
            holder.ivIcon.setImageResource(R.drawable.ic_pdf);
            holder.ivIcon.setColorFilter(Color.parseColor("#FF5722"));
            holder.itemView.setOnClickListener(v -> {
                if (file.localPath != null) {
                    openUploadedPDF(new File(file.localPath));
                } else {
                    generateStaticPDF(file.name, file.staticContent);
                }
            });
        }
        @Override public int getItemCount() { return files.size(); }
        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvSize; ImageView ivIcon;
            ViewHolder(View v) { super(v);
                tvName = v.findViewById(R.id.tvFileName); tvSize = v.findViewById(R.id.tvFileSize);
                ivIcon = v.findViewById(R.id.ivFileIcon);
            }
        }
    }
}