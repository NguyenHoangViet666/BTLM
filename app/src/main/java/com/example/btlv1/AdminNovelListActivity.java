package com.example.btlv1;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.btlv1.adapters.NovelAdapter;
import com.example.btlv1.database.DatabaseHelper;
import com.example.btlv1.models.Novel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class AdminNovelListActivity extends AppCompatActivity {

    private RecyclerView rvAdminNovels;
    private NovelAdapter adapter;
    private List<Novel> novelList;
    private DatabaseHelper dbHelper;
    private FloatingActionButton fabAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_novel_list);

        dbHelper = new DatabaseHelper(this);
        rvAdminNovels = findViewById(R.id.rvAdminNovels);
        fabAdd = findViewById(R.id.fabAddNovel);

        Toolbar toolbar = findViewById(R.id.toolbarAdminList);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        rvAdminNovels.setLayoutManager(new LinearLayoutManager(this));

        fabAdd.setOnClickListener(v -> {
            startActivity(new Intent(this, AdminActivity.class));
        });

        loadNovels();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNovels();
    }

    private void loadNovels() {
        novelList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM novels", null);

        if (cursor.moveToFirst()) {
            do {
                int ratingCount = cursor.getInt(cursor.getColumnIndexOrThrow("rating_count"));
                int ratingSum = cursor.getInt(cursor.getColumnIndexOrThrow("rating_sum"));
                float avgRating = ratingCount > 0 ? (float) ratingSum / ratingCount : 0.0f;

                novelList.add(new Novel(
                        cursor.getString(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("title")),
                        cursor.getString(cursor.getColumnIndexOrThrow("author")),
                        cursor.getString(cursor.getColumnIndexOrThrow("description")),
                        cursor.getString(cursor.getColumnIndexOrThrow("cover_url")),
                        cursor.getString(cursor.getColumnIndexOrThrow("type")), // Thêm trường này vào
                        cursor.getString(cursor.getColumnIndexOrThrow("status")),
                        avgRating
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();

        adapter = new NovelAdapter(this, novelList);
        adapter.setAdminMode(true);
        rvAdminNovels.setAdapter(adapter);
    }
}
