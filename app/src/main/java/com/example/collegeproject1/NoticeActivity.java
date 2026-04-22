package com.example.collegeproject1;

import android.Manifest;
import android.app.AlertDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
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
import android.provider.OpenableColumns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NoticeActivity extends AppCompatActivity {

    RecyclerView rvNotices;
    ImageView btnBack;
    Button btnAddNotice;
    private static final String CHANNEL_ID = "download_channel";
    private static final int PERMISSION_REQUEST_CODE = 101;
    DatabaseHelper dbHelper;
    List<NoticeItem> noticeList = new ArrayList<>();
    NoticeAdapter adapter;

    private Uri selectedPdfUri = null;
    private String selectedPdfName = null;
    private TextView tvSelectedPdfDisplay = null;

    private final ActivityResultLauncher<String> pickPdfLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    selectedPdfUri = uri;
                    selectedPdfName = getFileName(uri);
                    if (tvSelectedPdfDisplay != null) {
                        tvSelectedPdfDisplay.setText(selectedPdfName);
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notice);

        dbHelper = new DatabaseHelper(this);
        rvNotices = findViewById(R.id.rvNotices);
        btnBack = findViewById(R.id.btnBack);
        btnAddNotice = findViewById(R.id.btnAddNotice);

        btnBack.setOnClickListener(v -> finish());
        btnAddNotice.setOnClickListener(v -> showAddNoticeDialog());

        createNotificationChannel();
        requestNotificationPermission();
        
        adapter = new NoticeAdapter(noticeList);
        rvNotices.setLayoutManager(new LinearLayoutManager(this));
        rvNotices.setAdapter(adapter);

        refreshNotices();
    }

    private void showAddNoticeDialog() {
        selectedPdfUri = null;
        selectedPdfName = null;

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_notice, null);
        EditText etTitle = dialogView.findViewById(R.id.etNoticeTitle);
        EditText etDesc = dialogView.findViewById(R.id.etNoticeDesc);
        Button btnSelectPdf = dialogView.findViewById(R.id.btnSelectPdf);
        tvSelectedPdfDisplay = dialogView.findViewById(R.id.tvSelectedPdfName);

        btnSelectPdf.setOnClickListener(v -> pickPdfLauncher.launch("application/pdf"));

        new AlertDialog.Builder(this)
                .setTitle("Add New Notice")
                .setView(dialogView)
                .setPositiveButton("Publish", (dialog, which) -> {
                    String title = etTitle.getText().toString().trim();
                    String desc = etDesc.getText().toString().trim();
                    if (!title.isEmpty() && !desc.isEmpty()) {
                        saveNoticeToDb(title, desc, selectedPdfUri);
                    } else {
                        Toast.makeText(this, "Title and Description are required", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveNoticeToDb(String title, String desc, Uri pdfUri) {
        String date = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());
        String localPdfPath = null;
        String pdfName = title.replace(" ", "_") + ".pdf";

        if (pdfUri != null) {
            localPdfPath = copyFileToInternal(pdfUri);
            pdfName = selectedPdfName;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("date", date);
        values.put("desc", desc);
        values.put("pdf_name", pdfName);
        values.put("pdf_path", localPdfPath);

        db.insert("notice", null, values);
        Toast.makeText(this, "Notice Published Successfully!", Toast.LENGTH_SHORT).show();
        refreshNotices();
    }

    private String copyFileToInternal(Uri uri) {
        try {
            File storageDir = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
            String fileName = "notice_pdf_" + System.currentTimeMillis() + ".pdf";
            File localFile = new File(storageDir, fileName);

            InputStream is = getContentResolver().openInputStream(uri);
            OutputStream os = new FileOutputStream(localFile);
            byte[] buffer = new byte[1024];
            int length;
            while ((length = is.read(buffer)) > 0) {
                os.write(buffer, 0, length);
            }
            os.close();
            is.close();
            return localFile.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            Cursor cursor = getContentResolver().query(uri, null, null, null, null);
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    result = cursor.getString(cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME));
                }
            } finally {
                if (cursor != null) cursor.close();
            }
        }
        if (result == null) {
            result = uri.getPath();
            int cut = result.lastIndexOf('/');
            if (cut != -1) result = result.substring(cut + 1);
        }
        return result;
    }

    private void refreshNotices() {
        noticeList.clear();

        // 1. Add Default Hardcoded Notices (As per Screenshot)
        noticeList.add(new NoticeItem("Exam Notice", "24 Apr 2024", "Midterm exams will be held from May 15th to May 25th. Please find the detailed schedule in the attached PDF.", "Exam_Schedule_May2024.pdf", true, "2024-04-24", null));
        noticeList.add(new NoticeItem("Holiday Announcement", "20 Apr 2024", "The college will remain closed on April 25th on account of a public holiday.", "Exam_Schedule_May2024.pdf", true, "2024-04-20", null));
        noticeList.add(new NoticeItem("Guest Lecture on AI", "18 Apr 2024", "A guest lecture on Artificial Intelligence will be held on April 21st in the auditorium at 2:00 PM.", null, false, "2023-05-13", null));

        // 2. Load User-Added Notices from Database
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM notice ORDER BY id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                noticeList.add(new NoticeItem(
                        cursor.getString(cursor.getColumnIndexOrThrow("title")),
                        cursor.getString(cursor.getColumnIndexOrThrow("date")),
                        cursor.getString(cursor.getColumnIndexOrThrow("desc")),
                        cursor.getString(cursor.getColumnIndexOrThrow("pdf_name")),
                        true,
                        cursor.getString(cursor.getColumnIndexOrThrow("date")),
                        cursor.getString(cursor.getColumnIndexOrThrow("pdf_path"))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();

        adapter.notifyDataSetChanged();
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, PERMISSION_REQUEST_CODE);
            }
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Downloads", NotificationManager.IMPORTANCE_HIGH);
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }

    private void generateAndSavePDF(String title, String content, String fileName) {
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(400, 600, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);

        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();
        
        paint.setColor(Color.parseColor("#1A237E"));
        paint.setTextSize(18);
        paint.setFakeBoldText(true);
        canvas.drawText("COLLEGE OFFICIAL NOTICE", 80, 40, paint);
        
        paint.setColor(Color.BLACK);
        paint.setTextSize(14);
        canvas.drawText("Subject: " + title, 20, 100, paint);
        
        paint.setTextSize(11);
        paint.setFakeBoldText(false);
        int y = 140;
        String[] lines = content.split("\n");
        for (String line : lines) {
            canvas.drawText(line, 25, y, paint);
            y += 20;
        }

        document.finishPage(page);
        File file = new File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), fileName);

        try {
            document.writeTo(new FileOutputStream(file));
            document.close();
            showDownloadNotification(fileName, file);
            openPDF(file);
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            document.close();
        }
    }

    private void openPDF(File file) {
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

    private void showDownloadNotification(String fileName, File file) {
        Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".provider", file);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, "application/pdf");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        
        PendingIntent pi = PendingIntent.getActivity(this, (int)System.currentTimeMillis(), intent, flags);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_sys_download_done)
                .setContentTitle("Notice Downloaded")
                .setContentText(fileName + " is ready.")
                .setContentIntent(pi)
                .setAutoCancel(true);

        getSystemService(NotificationManager.class).notify((int)System.currentTimeMillis(), builder.build());
    }

    static class NoticeItem {
        String title, date, desc, pdfName, bottomInfo, localPdfPath;
        boolean isNew;
        public NoticeItem(String title, String date, String desc, String pdfName, boolean isNew, String bottomInfo, String localPdfPath) {
            this.title = title; this.date = date; this.desc = desc; this.pdfName = pdfName; this.isNew = isNew; this.bottomInfo = bottomInfo; this.localPdfPath = localPdfPath;
        }
    }

    class NoticeAdapter extends RecyclerView.Adapter<NoticeAdapter.ViewHolder> {
        List<NoticeItem> list;
        NoticeAdapter(List<NoticeItem> list) { this.list = list; }
        @NonNull @Override public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notice, parent, false));
        }
        @Override public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            NoticeItem item = list.get(position);
            holder.tvTitle.setText(item.title);
            holder.tvDate.setText(item.date);
            holder.tvDesc.setText(item.desc);
            holder.tvBottomDate.setText("Date: " + item.bottomInfo);
            holder.tvNewBadge.setVisibility(item.isNew ? View.VISIBLE : View.GONE);
            if (item.pdfName != null || item.localPdfPath != null) {
                holder.layoutPdf.setVisibility(View.VISIBLE);
                holder.tvPdfName.setText(item.pdfName);
                holder.layoutPdf.setOnClickListener(v -> {
                    if (item.localPdfPath != null) {
                        openPDF(new File(item.localPdfPath));
                    } else {
                        generateAndSavePDF(item.title, item.desc, item.pdfName);
                    }
                });
            } else {
                holder.layoutPdf.setVisibility(View.GONE);
            }
        }
        @Override public int getItemCount() { return list.size(); }
        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvDate, tvDesc, tvPdfName, tvNewBadge, tvBottomDate; View layoutPdf;
            ViewHolder(View v) { super(v);
                tvTitle = v.findViewById(R.id.tvNoticeTitle); tvDate = v.findViewById(R.id.tvNoticeDate);
                tvDesc = v.findViewById(R.id.tvNoticeDesc); tvPdfName = v.findViewById(R.id.tvPdfName);
                tvNewBadge = v.findViewById(R.id.tvNewBadge); layoutPdf = v.findViewById(R.id.layoutPdf);
                tvBottomDate = v.findViewById(R.id.tvBottomDate);
            }
        }
    }
}