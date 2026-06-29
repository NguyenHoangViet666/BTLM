package com.example.btlv1;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.btlv1.adapters.ChapterAdapter;
import com.example.btlv1.adapters.CommentAdapter;
import com.example.btlv1.database.DatabaseHelper;
import com.example.btlv1.models.Chapter;
import com.example.btlv1.models.Comment;
import com.example.btlv1.models.Novel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class NovelDetailActivity extends AppCompatActivity {

    private ImageView ivCover;
    private TextView tvTitle, tvAuthor, tvStatus, tvRating, tvDesc;
    private RecyclerView rvChapters, rvComments;
    private FloatingActionButton fabFavorite;
    private RatingBar rbUserRating;
    private EditText etComment;
    private Button btnSendComment;
    
    private ChapterAdapter chapterAdapter;
    private CommentAdapter commentAdapter;
    private List<Chapter> chapterList;
    private List<Comment> commentList;
    private DatabaseHelper dbHelper;
    private String novelId, userId;
    private boolean isLiked = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_novel_detail);

        dbHelper = new DatabaseHelper(this);
        novelId = getIntent().getStringExtra("novelId");
        
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        userId = prefs.getString("userId", "");

        initViews();
        loadNovelDetail();
        loadChapters();
        loadComments();
        checkUserStatus();
        setupListeners();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbarDetail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        ivCover = findViewById(R.id.ivDetailCover);
        tvTitle = findViewById(R.id.tvDetailTitle);
        tvAuthor = findViewById(R.id.tvDetailAuthor);
        tvStatus = findViewById(R.id.tvDetailStatus);
        tvRating = findViewById(R.id.tvDetailRating);
        tvDesc = findViewById(R.id.tvDetailDesc);
        
        rvChapters = findViewById(R.id.rvChapters);
        rvComments = findViewById(R.id.rvComments);
        fabFavorite = findViewById(R.id.fabFavorite);
        rbUserRating = findViewById(R.id.rbUserRating);
        etComment = findViewById(R.id.etComment);
        btnSendComment = findViewById(R.id.btnSendComment);
        
        rvChapters.setLayoutManager(new LinearLayoutManager(this));
        rvComments.setLayoutManager(new LinearLayoutManager(this));
    }

    private void loadNovelDetail() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM novels WHERE id = ?", new String[]{novelId});
        if (cursor.moveToFirst()) {
            String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
            String author = cursor.getString(cursor.getColumnIndexOrThrow("author"));
            String status = cursor.getString(cursor.getColumnIndexOrThrow("status"));
            String type = cursor.getString(cursor.getColumnIndexOrThrow("type"));
            String desc = cursor.getString(cursor.getColumnIndexOrThrow("description"));
            String coverUrl = cursor.getString(cursor.getColumnIndexOrThrow("cover_url"));
            
            tvTitle.setText(title);
            tvAuthor.setText(author);
            tvStatus.setText(status);
            
            // HIỂN THỊ ẢNH BÌA THẬT TRONG TRANG CHI TIẾT
            if (coverUrl != null && !coverUrl.isEmpty()) {
                try {
                    ivCover.setImageURI(Uri.parse(coverUrl));
                } catch (Exception e) {
                    ivCover.setImageResource(R.mipmap.ic_launcher);
                }
            } else {
                ivCover.setImageResource(R.mipmap.ic_launcher);
            }

            List<String> genres = dbHelper.getNovelGenres(novelId);
            String genreStr = String.join(", ", genres);
            tvDesc.setText("Loại: " + type + "\nThể loại: " + (genreStr.isEmpty() ? "Đang cập nhật" : genreStr) + "\n\n" + desc);

            int count = cursor.getInt(cursor.getColumnIndexOrThrow("rating_count"));
            int sum = cursor.getInt(cursor.getColumnIndexOrThrow("rating_sum"));
            float avg = count > 0 ? (float) sum / count : 0.0f;
            tvRating.setText(String.format("★ %.1f", avg));
        }
        cursor.close();
    }

    private void setupListeners() {
        fabFavorite.setOnClickListener(v -> {
            if (userId.isEmpty()) return;
            isLiked = dbHelper.toggleLikeNovel(userId, novelId);
            updateFabIcon();
        });

        rbUserRating.setOnRatingBarChangeListener((ratingBar, rating, fromUser) -> {
            if (fromUser && !userId.isEmpty()) {
                dbHelper.upsertRating(userId, novelId, (int) rating);
                loadNovelDetail();
            }
        });

        btnSendComment.setOnClickListener(v -> {
            String content = etComment.getText().toString().trim();
            if (!userId.isEmpty() && !content.isEmpty()) {
                if (dbHelper.addComment(userId, novelId, content)) {
                    etComment.setText("");
                    loadComments();
                }
            }
        });
    }

    private void checkUserStatus() {
        if (!userId.isEmpty()) {
            isLiked = dbHelper.isNovelLiked(userId, novelId);
            updateFabIcon();
            rbUserRating.setRating(dbHelper.getUserRating(userId, novelId));
        }
    }

    private void updateFabIcon() {
        fabFavorite.setImageResource(isLiked ? android.R.drawable.btn_star_big_on : android.R.drawable.btn_star_big_off);
    }

    private void loadChapters() {
        chapterList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM chapters WHERE novel_id = ? ORDER BY created_at ASC", new String[]{novelId});
        if (cursor.moveToFirst()) {
            do {
                chapterList.add(new Chapter(
                        cursor.getString(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("novel_id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("title")),
                        cursor.getString(cursor.getColumnIndexOrThrow("content")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("word_count"))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        chapterAdapter = new ChapterAdapter(this, chapterList);
        rvChapters.setAdapter(chapterAdapter);
    }

    private void loadComments() {
        commentList = new ArrayList<>();
        Cursor cursor = dbHelper.getCommentsByNovel(novelId);
        if (cursor.moveToFirst()) {
            do {
                commentList.add(new Comment(
                        cursor.getString(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("username")),
                        cursor.getString(cursor.getColumnIndexOrThrow("content")),
                        cursor.getString(cursor.getColumnIndexOrThrow("created_at"))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        commentAdapter = new CommentAdapter(this, commentList);
        rvComments.setAdapter(commentAdapter);
    }
}
