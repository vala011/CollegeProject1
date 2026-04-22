package com.example.collegeproject1;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class FestDetailActivity extends AppCompatActivity {

    ImageView ivImage;
    TextView tvName, tvDate, tvLocation, tvDesc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fest_detail);

        ivImage = findViewById(R.id.ivDetailFestImage);
        tvName = findViewById(R.id.tvDetailFestName);
        tvDate = findViewById(R.id.tvDetailFestDate);
        tvLocation = findViewById(R.id.tvDetailFestLocation);
        tvDesc = findViewById(R.id.tvDetailFestDesc);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Get data from intent
        String name = getIntent().getStringExtra("name");
        String date = getIntent().getStringExtra("date");
        String location = getIntent().getStringExtra("location");
        String desc = getIntent().getStringExtra("desc");
        int imageIndex = getIntent().getIntExtra("imageIndex", 0);

        tvName.setText(": " + name);
        tvDate.setText(": " + date);
        tvLocation.setText(": " + location);
        tvDesc.setText(": " + desc);

        // Set image based on index
        if (imageIndex == 1) ivImage.setImageResource(R.drawable.ic_fest_1);
        else if (imageIndex == 2) ivImage.setImageResource(R.drawable.ic_fest_2);
        else if (imageIndex == 3) ivImage.setImageResource(R.drawable.ic_fest_3);
        else ivImage.setImageResource(R.drawable.ic_clipboard);
    }
}