package com.example.collegeproject1;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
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

public class UpdateUserActivity extends AppCompatActivity {

    ListView lvUsers;
    EditText etSearchUser;
    DatabaseHelper dbHelper;
    SQLiteDatabase db;
    List<UserData> fullList = new ArrayList<>();
    List<UserData> filteredList = new ArrayList<>();
    UserAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_user);

        lvUsers = findViewById(R.id.lvUsers);
        etSearchUser = findViewById(R.id.etSearchUser);
        dbHelper = new DatabaseHelper(this);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        loadUsers();

        etSearchUser.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        lvUsers.setOnItemClickListener((parent, view, position, id) -> {
            UserData user = filteredList.get(position);
            Intent intent = new Intent(this, EditUserActivity.class);
            intent.putExtra("userId", user.id);
            intent.putExtra("userPass", user.password);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUsers(); 
    }

    private void loadUsers() {
        fullList.clear();
        db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id, password, profile_image FROM user", null);
        if (c.moveToFirst()) {
            do {
                UserData user = new UserData();
                user.id = c.getString(0);
                user.password = c.getString(1);
                user.imageUri = c.getString(2);
                fullList.add(user);
            } while (c.moveToNext());
        }
        c.close();
        filteredList.clear();
        filteredList.addAll(fullList);
        if (adapter == null) {
            adapter = new UserAdapter();
            lvUsers.setAdapter(adapter);
        } else {
            adapter.notifyDataSetChanged();
        }
    }

    private void filter(String text) {
        filteredList.clear();
        if (text.isEmpty()) {
            filteredList.addAll(fullList);
        } else {
            for (UserData user : fullList) {
                if (user.id.toLowerCase().contains(text.toLowerCase())) {
                    filteredList.add(user);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    static class UserData {
        String id, password, imageUri;
    }

    class UserAdapter extends BaseAdapter {
        @Override
        public int getCount() { return filteredList.size(); }
        @Override
        public Object getItem(int position) { return filteredList.get(position); }
        @Override
        public long getItemId(int position) { return position; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(UpdateUserActivity.this).inflate(R.layout.user_row, parent, false);
            }
            UserData user = filteredList.get(position);
            
            ((TextView) convertView.findViewById(R.id.tvUserId)).setText(user.id);
            ((TextView) convertView.findViewById(R.id.tvUserPass)).setText("Password: " + user.password);
            
            ImageView ivProfile = convertView.findViewById(R.id.ivUserProfile);
            if (ivProfile == null) {
                // If ID is different in user_row.xml, use the first ImageView
                View v = ((ViewGroup) convertView).getChildAt(0);
                if (v instanceof ImageView) ivProfile = (ImageView) v;
            }

            if (user.imageUri != null && !user.imageUri.isEmpty()) {
                ivProfile.setImageURI(Uri.parse(user.imageUri));
            } else {
                ivProfile.setImageResource(R.drawable.ic_user);
            }
            
            return convertView;
        }
    }
}