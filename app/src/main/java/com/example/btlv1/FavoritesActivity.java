package com.example.btlv1;

import android.content.SharedPreferences;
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
import java.util.ArrayList;
import java.util.List;

public class FavoritesActivity extends AppCompatActivity {

    private RecyclerView rvFavNovels;
    private NovelAdapter adapter;
    private List<Novel> favNovelList;
    private DatabaseHelper dbHelper;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        dbHelper = new DatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        userId = prefs.getString("userId", "");

        Toolbar toolbar = findViewById(R.id.toolbarFav);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        rvFavNovels = findViewById(R.id.rvFavNovels);
        rvFavNovels.setLayoutManager(new LinearLayoutManager(this));

        loadFavoriteNovels();
    }

    private void loadFavoriteNovels() {
        favNovelList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT n.* FROM novels n " +
                "JOIN user_liked_novels uln ON n.id = uln.novel_id " +
                "WHERE uln.user_id = ?";
        
        Cursor cursor = db.rawQuery(query, new String[]{userId});

        if (cursor.moveToFirst()) {
            do {
                int ratingCount = cursor.getInt(cursor.getColumnIndexOrThrow("rating_count"));
                int ratingSum = cursor.getInt(cursor.getColumnIndexOrThrow("rating_sum"));
                float avgRating = ratingCount > 0 ? (float) ratingSum / ratingCount : 0.0f;

                favNovelList.add(new Novel(
                        cursor.getString(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("title")),
                        cursor.getString(cursor.getColumnIndexOrThrow("author")),
                        cursor.getString(cursor.getColumnIndexOrThrow("description")),
                        cursor.getString(cursor.getColumnIndexOrThrow("cover_url")),
                        cursor.getString(cursor.getColumnIndexOrThrow("type")),
                        cursor.getString(cursor.getColumnIndexOrThrow("status")),
                        avgRating
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();

        adapter = new NovelAdapter(this, favNovelList);
        rvFavNovels.setAdapter(adapter);
    }
}
