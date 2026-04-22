package com.example.collegeproject1;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class FestListActivity extends AppCompatActivity {

    ListView lvFests;
    DatabaseHelper dbHelper;
    List<FestData> festList = new ArrayList<>();
    FestAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fest_list);

        lvFests = findViewById(R.id.lvFests);
        dbHelper = new DatabaseHelper(this);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        
        findViewById(R.id.btnAddFest).setOnClickListener(v -> {
            startActivity(new Intent(this, UpdateFestActivity.class));
        });

        loadFests();

        // Click on item to see details
        lvFests.setOnItemClickListener((parent, view, position, id) -> {
            FestData selected = festList.get(position);
            Intent intent = new Intent(this, FestDetailActivity.class);
            intent.putExtra("name", selected.name);
            intent.putExtra("date", selected.date);
            intent.putExtra("location", selected.location);
            intent.putExtra("desc", selected.desc);
            intent.putExtra("imageIndex", selected.imageIndex);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFests(); // Refresh list when coming back from Update FEST
    }

    private void loadFests() {
        festList.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM fest ORDER BY id DESC", null);
        
        if (c.moveToFirst()) {
            do {
                FestData fest = new FestData();
                fest.name = c.getString(c.getColumnIndexOrThrow("name"));
                fest.date = c.getString(c.getColumnIndexOrThrow("date"));
                fest.location = c.getString(c.getColumnIndexOrThrow("location"));
                fest.desc = c.getString(c.getColumnIndexOrThrow("description"));
                fest.imageIndex = c.getInt(c.getColumnIndexOrThrow("image_index"));
                festList.add(fest);
            } while (c.moveToNext());
        }
        c.close();

        adapter = new FestAdapter();
        lvFests.setAdapter(adapter);
    }

    static class FestData {
        String name, date, location, desc;
        int imageIndex;
    }

    class FestAdapter extends BaseAdapter {
        @Override
        public int getCount() { return festList.size(); }
        @Override
        public Object getItem(int position) { return festList.get(position); }
        @Override
        public long getItemId(int position) { return position; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(FestListActivity.this).inflate(R.layout.fest_item, parent, false);
            }
            FestData fest = festList.get(position);
            
            ((TextView) convertView.findViewById(R.id.tvFestName)).setText(fest.name);
            ((TextView) convertView.findViewById(R.id.tvFestDate)).setText(fest.date);
            ((TextView) convertView.findViewById(R.id.tvFestLocation)).setText(fest.location);
            ((TextView) convertView.findViewById(R.id.tvFestDesc)).setText(fest.desc);
            
            ImageView iv = convertView.findViewById(R.id.ivFestImage);
            if (fest.imageIndex == 1) iv.setImageResource(R.drawable.ic_fest_1);
            else if (fest.imageIndex == 2) iv.setImageResource(R.drawable.ic_fest_2);
            else if (fest.imageIndex == 3) iv.setImageResource(R.drawable.ic_fest_3);
            else iv.setImageResource(R.drawable.ic_clipboard);
            
            return convertView;
        }
    }
}