package com.example.btlv1;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class ChapterDetailActivity extends AppCompatActivity {

    private TextView tvContent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chapter_detail);

        String title = getIntent().getStringExtra("chapterTitle");
        String content = getIntent().getStringExtra("chapterContent");

        Toolbar toolbar = findViewById(R.id.toolbarChapter);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(title);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        tvContent = findViewById(R.id.tvChapterContent);
        tvContent.setText(content);
    }
}
