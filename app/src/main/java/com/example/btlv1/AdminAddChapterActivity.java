package com.example.btlv1;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.btlv1.database.DatabaseHelper;

public class AdminAddChapterActivity extends AppCompatActivity {

    private TextView tvNovelTitle;
    private EditText etChapterTitle, etChapterContent;
    private Button btnSave;
    private DatabaseHelper dbHelper;
    private String novelId, novelTitle, chapterId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_add_chapter);

        dbHelper = new DatabaseHelper(this);

        // Nhận dữ liệu từ Intent
        novelId = getIntent().getStringExtra("novelId");
        novelTitle = getIntent().getStringExtra("novelTitle");
        chapterId = getIntent().getStringExtra("chapterId"); // Sẽ có nếu là chế độ sửa

        Toolbar toolbar = findViewById(R.id.toolbarAddChapter);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        tvNovelTitle = findViewById(R.id.tvTargetNovel);
        etChapterTitle = findViewById(R.id.etChapterTitle);
        etChapterContent = findViewById(R.id.etChapterContent);
        btnSave = findViewById(R.id.btnSaveChapter);

        tvNovelTitle.setText("Truyện: " + novelTitle);

        if (chapterId != null) {
            // Chế độ sửa
            getSupportActionBar().setTitle("Sửa chương");
            etChapterTitle.setText(getIntent().getStringExtra("chapterTitle"));
            etChapterContent.setText(getIntent().getStringExtra("chapterContent"));
            btnSave.setText("Cập nhật chương");
        }

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String title = etChapterTitle.getText().toString().trim();
                String content = etChapterContent.getText().toString().trim();

                if (title.isEmpty() || content.isEmpty()) {
                    Toast.makeText(AdminAddChapterActivity.this, "Vui lòng nhập đầy đủ tiêu đề và nội dung", Toast.LENGTH_SHORT).show();
                } else {
                    boolean success;
                    if (chapterId == null) {
                        success = dbHelper.addChapter(novelId, title, content);
                    } else {
                        success = dbHelper.updateChapter(chapterId, title, content);
                    }

                    if (success) {
                        Toast.makeText(AdminAddChapterActivity.this, chapterId == null ? "Thêm chương thành công!" : "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(AdminAddChapterActivity.this, "Lỗi thao tác", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }
}
