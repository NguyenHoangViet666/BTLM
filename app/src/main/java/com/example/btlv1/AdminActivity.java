package com.example.btlv1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.btlv1.database.DatabaseHelper;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.switchmaterial.SwitchMaterial;
import java.util.ArrayList;
import java.util.List;

public class AdminActivity extends AppCompatActivity {

    private EditText etTitle, etAuthor, etDesc;
    private Spinner spnType, spnStatus;
    private Button btnSave, btnDelete;
    private SwitchMaterial swFeatured;
    private ImageView ivCoverPreview;
    private MaterialCardView cardCover;
    private DatabaseHelper dbHelper;
    private String novelId = null;
    private String selectedCoverUri = null;
    private CheckBox[] cbGenres;

    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        try {
                            getContentResolver().takePersistableUriPermission(uri, 
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            selectedCoverUri = uri.toString();
                            ivCoverPreview.setImageURI(uri);
                        } catch (Exception e) {
                            selectedCoverUri = uri.toString();
                            ivCoverPreview.setImageURI(uri);
                        }
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        dbHelper = new DatabaseHelper(this);

        initViews();
        setupSpinners();
        checkEditMode();

        cardCover.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            galleryLauncher.launch(intent);
        });

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String author = etAuthor.getText().toString().trim();
            String desc = etDesc.getText().toString().trim();
            String type = spnType.getSelectedItem().toString();
            String status = spnStatus.getSelectedItem().toString();
            boolean isFeatured = swFeatured.isChecked();

            if (title.isEmpty() || author.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập Tên truyện và Tác giả", Toast.LENGTH_SHORT).show();
                return;
            }

            List<String> selectedGenres = new ArrayList<>();
            for (CheckBox cb : cbGenres) {
                if (cb.isChecked()) selectedGenres.add(cb.getText().toString());
            }

            if (novelId == null) {
                SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                String uploaderId = prefs.getString("userId", "system_admin");
                String newId = dbHelper.addNovel(title, author, desc, type, status, uploaderId, isFeatured, selectedCoverUri);
                if (newId != null) {
                    dbHelper.setNovelGenres(newId, selectedGenres);
                    Toast.makeText(this, "Thêm truyện thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                }
            } else {
                if (dbHelper.updateNovel(novelId, title, author, desc, type, status, isFeatured, selectedCoverUri)) {
                    dbHelper.setNovelGenres(novelId, selectedGenres);
                    Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
        });

        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Xóa truyện và tất cả chương?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    if (dbHelper.deleteNovel(novelId)) {
                        finish();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
        });
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbarAdmin);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        etTitle = findViewById(R.id.etAdminTitle);
        etAuthor = findViewById(R.id.etAdminAuthor);
        etDesc = findViewById(R.id.etAdminDesc);
        spnType = findViewById(R.id.spnType);
        spnStatus = findViewById(R.id.spnStatus);
        swFeatured = findViewById(R.id.swFeatured);
        ivCoverPreview = findViewById(R.id.ivAdminCoverPreview);
        cardCover = findViewById(R.id.cardAdminCover);
        btnSave = findViewById(R.id.btnAdminAdd);
        btnDelete = findViewById(R.id.btnAdminDelete);

        cbGenres = new CheckBox[]{
                findViewById(R.id.cbAction), findViewById(R.id.cbFantasy),
                findViewById(R.id.cbHarem), findViewById(R.id.cbIsekai),
                findViewById(R.id.cbRomance), findViewById(R.id.cbSliceOfLife),
                findViewById(R.id.cbComedy)
        };
    }

    private void setupSpinners() {
        String[] types = {"Series", "Oneshot"};
        String[] statuses = {"Đang tiến hành", "Đã hoàn thành", "Tạm ngưng"};
        spnType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, types));
        spnStatus.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, statuses));
    }

    private void checkEditMode() {
        novelId = getIntent().getStringExtra("novelId");
        if (novelId != null) {
            getSupportActionBar().setTitle("Sửa thông tin truyện");
            btnSave.setText("Cập nhật truyện");
            btnDelete.setVisibility(View.VISIBLE);
            
            etTitle.setText(getIntent().getStringExtra("title"));
            etAuthor.setText(getIntent().getStringExtra("author"));
            etDesc.setText(getIntent().getStringExtra("desc"));
            
            boolean isFeatured = getIntent().getBooleanExtra("isFeatured", false);
            swFeatured.setChecked(isFeatured);

            // Load existing cover
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor cursor = db.rawQuery("SELECT cover_url FROM novels WHERE id = ?", new String[]{novelId});
            if (cursor.moveToFirst()) {
                selectedCoverUri = cursor.getString(0);
                if (selectedCoverUri != null && !selectedCoverUri.isEmpty()) {
                    ivCoverPreview.setImageURI(Uri.parse(selectedCoverUri));
                }
            }
            cursor.close();

            List<String> currentGenres = dbHelper.getNovelGenres(novelId);
            for (CheckBox cb : cbGenres) {
                if (currentGenres.contains(cb.getText().toString())) cb.setChecked(true);
            }
        }
    }
}
