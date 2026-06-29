package com.example.btlv1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;
import com.example.btlv1.adapters.BannerAdapter;
import com.example.btlv1.adapters.NovelAdapter;
import com.example.btlv1.adapters.RankingAdapter;
import com.example.btlv1.database.DatabaseHelper;
import com.example.btlv1.models.Novel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvNovels, rvRankings;
    private ViewPager2 vpBanner;
    private NovelAdapter adapter;
    private DatabaseHelper dbHelper;
    private ChipGroup cgMainType, cgGenres;
    private LinearLayout llGenreCards;
    private MaterialCardView cardContinue;
    private TextView tvContinueTitle, tvWelcome;
    private Button btnContinue;
    private ImageButton btnRandom;
    private String currentSearch = "";
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setTitle("");

        dbHelper = new DatabaseHelper(this);
        
        initViews();
        setupWelcomeMessage();
        initChipFilters();
        initBottomNav();
        setupRandomButton();
        
        refreshAllData();
    }

    private void initViews() {
        vpBanner = findViewById(R.id.vpBanner);
        rvNovels = findViewById(R.id.rvNovels);
        rvRankings = findViewById(R.id.rvRankings);
        cgMainType = findViewById(R.id.cgMainType);
        cgGenres = findViewById(R.id.cgGenres);
        llGenreCards = findViewById(R.id.llGenreCards);
        cardContinue = findViewById(R.id.cardContinueReading);
        tvContinueTitle = findViewById(R.id.tvContinueNovelTitle);
        btnContinue = findViewById(R.id.btnContinueReading);
        tvWelcome = findViewById(R.id.tvWelcomeMessage);
        btnRandom = findViewById(R.id.btnRandom);
        
        rvNovels.setLayoutManager(new LinearLayoutManager(this));
        rvRankings.setLayoutManager(new LinearLayoutManager(this));
        rvRankings.setNestedScrollingEnabled(false);
        rvNovels.setNestedScrollingEnabled(false);
    }

    private void setupRandomButton() {
        if (btnRandom != null) {
            btnRandom.setOnClickListener(v -> {
                SQLiteDatabase db = dbHelper.getReadableDatabase();
                Cursor cursor = db.rawQuery("SELECT id FROM novels ORDER BY RANDOM() LIMIT 1", null);
                if (cursor.moveToFirst()) {
                    String randomId = cursor.getString(0);
                    Intent intent = new Intent(this, NovelDetailActivity.class);
                    intent.putExtra("novelId", randomId);
                    startActivity(intent);
                } else {
                    Toast.makeText(this, "Kho truyện đang trống bro ơi!", Toast.LENGTH_SHORT).show();
                }
                cursor.close();
            });
        }
    }

    private void refreshAllData() {
        loadGenreCards();
        loadFeaturedBanner();
        loadRankings();
        loadNovels();
        updateContinueReading();
    }

    private void setupWelcomeMessage() {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String username = prefs.getString("username", "bạn");
        if (tvWelcome != null) {
            tvWelcome.setText("Chào " + username + ", hôm nay đọc gì?");
        }
    }

    private void updateContinueReading() {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String lastNovelId = prefs.getString("lastNovelId", "");
        String lastNovelTitle = prefs.getString("lastNovelTitle", "");

        if (!lastNovelId.isEmpty()) {
            cardContinue.setVisibility(View.VISIBLE);
            tvContinueTitle.setText(lastNovelTitle);
            btnContinue.setOnClickListener(v -> {
                Intent intent = new Intent(this, NovelDetailActivity.class);
                intent.putExtra("novelId", lastNovelId);
                startActivity(intent);
            });
        } else {
            cardContinue.setVisibility(View.GONE);
        }
    }

    private void loadGenreCards() {
        if (llGenreCards == null) return;
        llGenreCards.removeAllViews();
        String[] genres = {"Action", "Fantasy", "Romance", "Isekai", "Comedy"};
        String[] emojis = {"⚔️", "🪄", "💖", "🌀", "😂"};
        String[] colors = {"#FFEBEE", "#E3F2FD", "#FCE4EC", "#E8F5E9", "#FFF3E0"};

        for (int i = 0; i < genres.length; i++) {
            View card = LayoutInflater.from(this).inflate(R.layout.item_genre_card, llGenreCards, false);
            TextView tvEmoji = card.findViewById(R.id.tvGenreEmoji);
            TextView tvName = card.findViewById(R.id.tvGenreName);
            LinearLayout bg = card.findViewById(R.id.llGenreBg);

            tvEmoji.setText(emojis[i]);
            tvName.setText(genres[i]);
            bg.setBackgroundColor(Color.parseColor(colors[i]));

            final String genreName = genres[i];
            card.setOnClickListener(v -> {
                for (int j = 0; j < cgGenres.getChildCount(); j++) {
                    Chip chip = (Chip) cgGenres.getChildAt(j);
                    if (chip.getText().toString().equals(genreName)) {
                        chip.setChecked(true);
                        break;
                    }
                }
            });
            llGenreCards.addView(card);
        }
    }

    private void loadFeaturedBanner() {
        List<Novel> featuredList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM novels WHERE is_featured = 1", null);
        if (cursor.moveToFirst()) {
            do { featuredList.add(getNovelFromCursor(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();

        if (!featuredList.isEmpty()) {
            vpBanner.setVisibility(View.VISIBLE);
            vpBanner.setAdapter(new BannerAdapter(this, featuredList));
        } else {
            vpBanner.setVisibility(View.GONE);
        }
    }

    private void loadRankings() {
        List<Novel> rankingList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT * FROM novels ORDER BY (rating_sum * 1.0 / CASE WHEN rating_count = 0 THEN 1 ELSE rating_count END) DESC LIMIT 3";
        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do { rankingList.add(getNovelFromCursor(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        rvRankings.setAdapter(new RankingAdapter(this, rankingList));
    }

    private void initChipFilters() {
        cgMainType.setOnCheckedStateChangeListener((group, checkedIds) -> loadNovels());
        cgGenres.setOnCheckedStateChangeListener((group, checkedIds) -> loadNovels());
    }

    private void initBottomNav() {
        bottomNav = findViewById(R.id.bottomNavigation);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_home);
            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_home) return true;
                else if (id == R.id.nav_library) {
                    startActivity(new Intent(this, FavoritesActivity.class));
                    return true;
                } else if (id == R.id.nav_profile) {
                    startActivity(new Intent(this, ProfileActivity.class));
                    return true;
                }
                return false;
            });
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        MenuItem searchItem = menu.findItem(R.id.action_search);
        if (menu.findItem(R.id.action_profile) != null) menu.findItem(R.id.action_profile).setVisible(false);

        SearchView searchView = (SearchView) searchItem.getActionView();
        if (searchView != null) {
            searchView.setQueryHint("Tìm tên hoặc tác giả...");
            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    currentSearch = query; loadNovels(); return true;
                }
                @Override
                public boolean onQueryTextChange(String newText) {
                    currentSearch = newText; loadNovels(); return true;
                }
            });
        }
        return true;
    }

    private void loadNovels() {
        List<Novel> novelList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String selectedType = "Tất cả";
        int typeId = cgMainType.getCheckedChipId();
        if (typeId == R.id.chipSeries) selectedType = "Series";
        else if (typeId == R.id.chipOneshot) selectedType = "Oneshot";

        String selectedGenre = "Tất cả thể loại";
        int genreId = cgGenres.getCheckedChipId();
        if (genreId != View.NO_ID && genreId != R.id.chipGenreAll) {
            Chip chip = findViewById(genreId);
            if (chip != null) selectedGenre = chip.getText().toString();
        }

        StringBuilder query = new StringBuilder("SELECT DISTINCT n.* FROM novels n ");
        List<String> args = new ArrayList<>();
        if (!selectedGenre.equals("Tất cả thể loại")) query.append("JOIN novel_genres ng ON n.id = ng.novel_id ");
        query.append("WHERE 1=1 ");
        if (!currentSearch.isEmpty()) {
            query.append("AND (n.title LIKE ? OR n.author LIKE ?) ");
            args.add("%" + currentSearch + "%"); args.add("%" + currentSearch + "%");
        }
        if (!selectedType.equals("Tất cả")) { query.append("AND n.type = ? "); args.add(selectedType); }
        if (!selectedGenre.equals("Tất cả thể loại")) { query.append("AND ng.genre = ? "); args.add(selectedGenre); }

        Cursor cursor = db.rawQuery(query.toString(), args.toArray(new String[0]));
        if (cursor.moveToFirst()) {
            do { novelList.add(getNovelFromCursor(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();

        if (novelList.isEmpty() && currentSearch.isEmpty() && selectedType.equals("Tất cả")) {
            addSampleData(); refreshAllData(); return;
        }

        if (adapter == null) {
            adapter = new NovelAdapter(this, novelList);
            rvNovels.setAdapter(adapter);
        } else {
            adapter.updateList(novelList);
        }
    }

    private Novel getNovelFromCursor(Cursor cursor) {
        int ratingCount = cursor.getInt(cursor.getColumnIndexOrThrow("rating_count"));
        int ratingSum = cursor.getInt(cursor.getColumnIndexOrThrow("rating_sum"));
        float avgRating = ratingCount > 0 ? (float) ratingSum / ratingCount : 0.0f;
        int featuredIdx = cursor.getColumnIndex("is_featured");
        boolean featured = featuredIdx != -1 && cursor.getInt(featuredIdx) == 1;
        Novel n = new Novel(cursor.getString(cursor.getColumnIndexOrThrow("id")), cursor.getString(cursor.getColumnIndexOrThrow("title")), cursor.getString(cursor.getColumnIndexOrThrow("author")), cursor.getString(cursor.getColumnIndexOrThrow("description")), cursor.getString(cursor.getColumnIndexOrThrow("cover_url")), cursor.getString(cursor.getColumnIndexOrThrow("type")), cursor.getString(cursor.getColumnIndexOrThrow("status")), avgRating);
        n.setFeatured(featured);
        return n;
    }

    private void addSampleData() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String adminId = "system_admin";
        db.execSQL("INSERT INTO novels (id, title, author, description, status, type, uploader_id, rating_count, rating_sum, is_featured) VALUES " +
                "('1', 'Overlord', 'Kugane Maruyama', 'Game thủ kẹt trong thế giới ảo...', 'Đang tiến hành', 'Series', '"+adminId+"', 10, 50, 1)," +
                "('2', 'Your Name', 'Makoto Shinkai', 'Tráo đổi cơ thể...', 'Đã hoàn thành', 'Oneshot', '"+adminId+"', 20, 100, 1)," +
                "('3', 'Số Đỏ', 'Vũ Trọng Phụng', 'Xuân Tóc Đỏ...', 'Đã hoàn thành', 'Series', '"+adminId+"', 15, 75, 1)");
        db.execSQL("INSERT INTO novel_genres (novel_id, genre) VALUES ('1', 'Fantasy'), ('1', 'Action'), ('2', 'Romance'), ('3', 'Comedy')");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bottomNav != null) bottomNav.setSelectedItemId(R.id.nav_home);
        setupWelcomeMessage();
        refreshAllData();
    }
}
