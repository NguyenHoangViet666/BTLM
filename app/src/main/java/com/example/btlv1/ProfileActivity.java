package com.example.btlv1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.btlv1.database.DatabaseHelper;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvUsername, tvEmail;
    private Button btnLogout, btnFavorites, btnEdit;
    private ImageView ivAvatar;
    private DatabaseHelper dbHelper;
    private String userId;

    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri selectedImageUri = result.getData().getData();
                    if (selectedImageUri != null) {
                        try {
                            getContentResolver().takePersistableUriPermission(selectedImageUri, 
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            updateAvatar(selectedImageUri.toString());
                        } catch (SecurityException e) {
                            updateAvatar(selectedImageUri.toString());
                        }
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        dbHelper = new DatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        userId = prefs.getString("userId", "");

        Toolbar toolbar = findViewById(R.id.toolbarProfile);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        tvUsername = findViewById(R.id.tvProfileUsername);
        tvEmail = findViewById(R.id.tvProfileEmail);
        ivAvatar = findViewById(R.id.ivProfileAvatar);
        btnLogout = findViewById(R.id.btnLogout);
        btnFavorites = findViewById(R.id.btnFavorites);
        btnEdit = findViewById(R.id.btnEditProfile);

        ivAvatar.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            galleryLauncher.launch(intent);
        });

        refreshProfileData();

        btnFavorites.setOnClickListener(v -> {
            startActivity(new Intent(ProfileActivity.this, FavoritesActivity.class));
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences.Editor editor = getSharedPreferences("UserPrefs", MODE_PRIVATE).edit();
                editor.clear();
                editor.apply();
                Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
        });
    }

    private void updateAvatar(String uriString) {
        if (dbHelper.updateUserAvatar(userId, uriString)) {
            ivAvatar.setImageURI(Uri.parse(uriString));
            Toast.makeText(this, "Đã cập nhật ảnh đại diện", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Lỗi khi lưu ảnh", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshProfileData();
    }

    private void refreshProfileData() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM users WHERE id = ?", new String[]{userId});
        
        if (cursor.moveToFirst()) {
            String username = cursor.getString(cursor.getColumnIndexOrThrow("username"));
            String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));
            String avatarUri = cursor.getString(cursor.getColumnIndexOrThrow("avatar"));
            
            tvUsername.setText(username);
            tvEmail.setText(email);
            
            if (avatarUri != null && !avatarUri.isEmpty()) {
                try {
                    ivAvatar.setImageURI(Uri.parse(avatarUri));
                } catch (Exception e) {
                    ivAvatar.setImageResource(R.mipmap.ic_launcher);
                }
            }

            String role = dbHelper.getUserRole(username);
            if ("Admin".equals(role)) {
                btnEdit.setText("Quản lý hệ thống");
                btnEdit.setOnClickListener(v -> {
                    // Chuyển đến Dashboard thay vì danh sách truyện trực tiếp
                    startActivity(new Intent(ProfileActivity.this, AdminDashboardActivity.class));
                });
            } else {
                btnEdit.setText("Chỉnh sửa thông tin");
                btnEdit.setOnClickListener(v -> {
                    startActivity(new Intent(ProfileActivity.this, EditProfileActivity.class));
                });
            }
        }
        cursor.close();
    }
}
