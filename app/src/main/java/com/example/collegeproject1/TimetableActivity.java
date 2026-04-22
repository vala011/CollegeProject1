package com.example.collegeproject1;

import android.content.ContentValues;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.imageview.ShapeableImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class TimetableActivity extends AppCompatActivity {

    RecyclerView rvTimetable, rvTimetableSecondary;
    ImageView btnBack, btnDownloadPdf;
    TextView tvTodayLabel;
    Button btnMon, btnTue, btnWed, btnThu, btnFri;
    TextView tabMon, tabTue, tabWed, tabThu, tabFri;
    
    List<ScheduleItem> currentList = new ArrayList<>();
    TimetableAdapter adapter;
    TimetableAdapter secondaryAdapter;
    DatabaseHelper dbHelper;
    String selectedDay = "MON";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_timetable);

        dbHelper = new DatabaseHelper(this);
        
        rvTimetable = findViewById(R.id.rvTimetable);
        rvTimetableSecondary = findViewById(R.id.rvTimetableSecondary);
        btnBack = findViewById(R.id.btnBack);
        btnDownloadPdf = findViewById(R.id.btnDownloadPdf);
        tvTodayLabel = findViewById(R.id.tvTodayTimetableLabel);
        
        btnMon = findViewById(R.id.btnMon);
        btnTue = findViewById(R.id.btnTue);
        btnWed = findViewById(R.id.btnWed);
        btnThu = findViewById(R.id.btnThu);
        btnFri = findViewById(R.id.btnFri);

        tabMon = findViewById(R.id.tabMon);
        tabTue = findViewById(R.id.tabTue);
        tabWed = findViewById(R.id.tabWed);
        tabThu = findViewById(R.id.tabThu);
        tabFri = findViewById(R.id.tabFri);

        btnBack.setOnClickListener(v -> finish());
        
        btnDownloadPdf.setOnClickListener(v -> generateFullTimetablePDF());

        adapter = new TimetableAdapter(currentList);
        rvTimetable.setLayoutManager(new LinearLayoutManager(this));
        rvTimetable.setAdapter(adapter);

        secondaryAdapter = new TimetableAdapter(currentList);
        rvTimetableSecondary.setLayoutManager(new LinearLayoutManager(this));
        rvTimetableSecondary.setAdapter(secondaryAdapter);

        loadDayData(selectedDay);

        setupDayButtons();
        setupTabs();

        findViewById(R.id.btnEditTimetable).setOnClickListener(v -> {
            Intent intent = new Intent(TimetableActivity.this, EditTimetableActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDayData(selectedDay); 
    }

    private void setupDayButtons() {
        View.OnClickListener listener = v -> {
            Button b = (Button) v;
            selectedDay = b.getText().toString();
            loadDayData(selectedDay);
            updateButtonColors(b);
        };
        btnMon.setOnClickListener(listener);
        btnTue.setOnClickListener(listener);
        btnWed.setOnClickListener(listener);
        btnThu.setOnClickListener(listener);
        btnFri.setOnClickListener(listener);
    }

    private void setupTabs() {
        View.OnClickListener listener = v -> {
            TextView t = (TextView) v;
            selectedDay = t.getText().toString();
            loadDayData(selectedDay);
            updateTabColors(t);
        };
        tabMon.setOnClickListener(listener);
        tabTue.setOnClickListener(listener);
        tabWed.setOnClickListener(listener);
        tabThu.setOnClickListener(listener);
        tabFri.setOnClickListener(listener);
    }

    private void updateButtonColors(Button activeBtn) {
        Button[] buttons = {btnMon, btnTue, btnWed, btnThu, btnFri};
        for (Button b : buttons) {
            if (b == activeBtn) {
                b.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#1A0DAB")));
                b.setTextColor(Color.WHITE);
            } else {
                b.setBackgroundTintList(ColorStateList.valueOf(Color.WHITE));
                b.setTextColor(Color.parseColor("#1A0DAB"));
            }
        }
    }

    private void updateTabColors(TextView activeTab) {
        TextView[] tabs = {tabMon, tabTue, tabWed, tabThu, tabFri};
        for (TextView t : tabs) {
            if (t == activeTab) {
                t.setTextColor(Color.parseColor("#1A0DAB"));
                t.setTypeface(null, android.graphics.Typeface.BOLD);
            } else {
                t.setTextColor(Color.BLACK);
                t.setTypeface(null, android.graphics.Typeface.NORMAL);
            }
        }
    }

    private void loadDayData(String day) {
        currentList.clear();
        tvTodayLabel.setText(day + "'s Timetable");

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM timetable WHERE day=?", new String[]{day});

        if (cursor.getCount() > 0) {
            if (cursor.moveToFirst()) {
                do {
                    currentList.add(new ScheduleItem(
                            cursor.getString(cursor.getColumnIndexOrThrow("time")),
                            cursor.getString(cursor.getColumnIndexOrThrow("subject")),
                            cursor.getString(cursor.getColumnIndexOrThrow("teacher")),
                            cursor.getString(cursor.getColumnIndexOrThrow("room")),
                            cursor.getString(cursor.getColumnIndexOrThrow("color")),
                            cursor.getString(cursor.getColumnIndexOrThrow("color")), 
                            cursor.getInt(cursor.getColumnIndexOrThrow("icon_res"))
                    ));
                } while (cursor.moveToNext());
            }
        } else {
            // Default Hardcoded Timetable if no data in DB
            if (day.equals("MON")) {
                currentList.add(new ScheduleItem("9:00 AM - 10:00 AM", "Mathematics", "Mr. Sharma", "101", "#1A0DAB", "#FFB74D", R.drawable.ic_student));
                currentList.add(new ScheduleItem("10:00 AM - 11:00 AM", "Physics", "Mrs. Verma", "202", "#1A0DAB", "#81C784", R.drawable.ic_fest_1));
                currentList.add(new ScheduleItem("11:00 AM - 12:00 PM", "English", "Mr. Roy", "105", "#FF7043", "#FF7043", R.drawable.ic_clipboard));
            } else if (day.equals("TUE")) {
                currentList.add(new ScheduleItem("9:30 AM - 10:30 AM", "Chemistry", "Dr. Gupta", "305", "#1A0DAB", "#64B5F6", R.drawable.ic_book));
                currentList.add(new ScheduleItem("10:30 AM - 11:30 AM", "Biology", "Ms. Reddy", "Lab 1", "#1A0DAB", "#E57373", R.drawable.ic_user));
            } else if (day.equals("WED")) {
                currentList.add(new ScheduleItem("9:00 AM - 10:00 AM", "Computer Science", "Mr. Jain", "Lab 2", "#1A0DAB", "#4FC3F7", R.drawable.ic_clipboard));
                currentList.add(new ScheduleItem("10:00 AM - 11:30 AM", "History", "Ms. Singh", "204", "#1A0DAB", "#AED581", R.drawable.ic_book));
            } else if (day.equals("THU")) {
                currentList.add(new ScheduleItem("10:00 AM - 11:00 AM", "Geography", "Mr. Khan", "108", "#1A0DAB", "#DCE775", R.drawable.ic_calendar));
                currentList.add(new ScheduleItem("11:00 AM - 12:30 PM", "Economics", "Dr. Das", "301", "#1A0DAB", "#F06292", R.drawable.ic_marks));
            } else if (day.equals("FRI")) {
                currentList.add(new ScheduleItem("9:30 AM - 10:30 AM", "Civics", "Mrs. Patil", "206", "#1A0DAB", "#9575CD", R.drawable.ic_notice));
                currentList.add(new ScheduleItem("10:30 AM - 12:00 PM", "Art & Craft", "Mr. Bose", "Studio", "#1A0DAB", "#4DB6AC", R.drawable.ic_fest_2));
            }
        }
        cursor.close();

        adapter.notifyDataSetChanged();
        secondaryAdapter.notifyDataSetChanged();
    }

    private void generateFullTimetablePDF() {
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);

        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();
        
        paint.setColor(Color.parseColor("#1A0DAB"));
        paint.setTextSize(24);
        paint.setFakeBoldText(true);
        canvas.drawText("COLLEGE EXAM TIMETABLE", 150, 60, paint);
        
        paint.setColor(Color.GRAY);
        paint.setStrokeWidth(2);
        canvas.drawLine(50, 80, 545, 80, paint);

        String[] days = {"MON", "TUE", "WED", "THU", "FRI"};
        int y = 120;
        
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        for (String day : days) {
            paint.setColor(Color.BLACK);
            paint.setTextSize(18);
            paint.setFakeBoldText(true);
            canvas.drawText(day + " Schedule", 50, y, paint);
            y += 10;
            canvas.drawLine(50, y, 150, y, paint);
            y += 30;

            Cursor cursor = db.rawQuery("SELECT * FROM timetable WHERE day=?", new String[]{day});
            
            paint.setFakeBoldText(false);
            paint.setTextSize(14);
            
            if (cursor.getCount() > 0) {
                while (cursor.moveToNext()) {
                    String time = cursor.getString(cursor.getColumnIndexOrThrow("time"));
                    String subject = cursor.getString(cursor.getColumnIndexOrThrow("subject"));
                    String teacher = cursor.getString(cursor.getColumnIndexOrThrow("teacher"));
                    String room = cursor.getString(cursor.getColumnIndexOrThrow("room"));

                    paint.setColor(Color.parseColor("#1A0DAB"));
                    canvas.drawText(time, 50, y, paint);
                    
                    paint.setColor(Color.BLACK);
                    paint.setFakeBoldText(true);
                    canvas.drawText(subject, 220, y, paint);
                    
                    paint.setFakeBoldText(false);
                    paint.setColor(Color.DKGRAY);
                    canvas.drawText(teacher + " (Room: " + room + ")", 380, y, paint);
                    
                    y += 25;
                    
                    if (y > 780) {
                        document.finishPage(page);
                        page = document.startPage(pageInfo);
                        canvas = page.getCanvas();
                        y = 50;
                    }
                }
            } else {
                paint.setColor(Color.LTGRAY);
                canvas.drawText("No exams scheduled", 70, y, paint);
                y += 25;
            }
            cursor.close();
            y += 20; 
        }

        document.finishPage(page);

        String fileName = "Full_Exam_Timetable.pdf";
        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        File file = new File(downloadsDir, fileName);

        try {
            document.writeTo(new FileOutputStream(file));
            document.close();
            
            Toast.makeText(this, "PDF Downloaded & Opening...", Toast.LENGTH_LONG).show();
            
            // Open the PDF automatically
            Intent intent = new Intent(Intent.ACTION_VIEW);
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".provider", file);
            intent.setDataAndType(uri, "application/pdf");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(intent);

        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            document.close();
        }
    }

    static class ScheduleItem {
        String time, subject, teacher, room, timeColor, iconBgColor;
        int iconRes;

        public ScheduleItem(String time, String subject, String teacher, String room, String timeColor, String iconBgColor, int iconRes) {
            this.time = time;
            this.subject = subject;
            this.teacher = teacher;
            this.room = room;
            this.timeColor = timeColor;
            this.iconBgColor = iconBgColor;
            this.iconRes = iconRes;
        }
    }

    class TimetableAdapter extends RecyclerView.Adapter<TimetableAdapter.ViewHolder> {
        List<ScheduleItem> list;

        TimetableAdapter(List<ScheduleItem> list) { this.list = list; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_timetable, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            ScheduleItem item = list.get(position);
            holder.tvTime.setText(item.time);
            holder.tvSubject.setText(item.subject);
            holder.tvDetail.setText(item.teacher + " • Room " + item.room);
            holder.ivSubject.setImageResource(item.iconRes);
            try {
                holder.ivTime.setColorFilter(Color.parseColor(item.timeColor));
                holder.ivSubject.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(item.iconBgColor)));
            } catch (Exception e) {
                holder.ivTime.setColorFilter(Color.BLUE);
            }
        }

        @Override
        public int getItemCount() { return list.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTime, tvSubject, tvDetail;
            ShapeableImageView ivTime, ivSubject;
            ViewHolder(View v) {
                super(v);
                tvTime = v.findViewById(R.id.tvClassTime);
                tvSubject = v.findViewById(R.id.tvSubjectName);
                tvDetail = v.findViewById(R.id.tvTeacherRoom);
                ivTime = v.findViewById(R.id.ivTimeIcon);
                ivSubject = v.findViewById(R.id.ivSubjectIcon);
            }
        }
    }
}