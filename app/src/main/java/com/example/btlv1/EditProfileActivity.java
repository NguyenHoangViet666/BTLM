package com.example.btlv1;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.btlv1.database.DatabaseHelper;

public class EditProfileActivity extends AppCompatActivity {

    private EditText etUsername, etEmail, etPassword;
    private Button btnSave;
    private DatabaseHelper dbHelper;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        dbHelper = new DatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        userId = prefs.getString("userId", "");

        Toolbar toolbar = findViewById(R.id.toolbarEditProfile);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        etUsername = findViewById(R.id.etEditUsername);
        etEmail = findViewById(R.id.etEditEmail);
        etPassword = findViewById(R.id.etEditPassword);
        btnSave = findViewById(R.id.btnSaveProfile);

        // Load current data
        etUsername.setText(prefs.getString("username", ""));
        etEmail.setText(prefs.getString("email", ""));

        btnSave.setOnClickListener(v -> {
            String newUsername = etUsername.getText().toString().trim();
            String newEmail = etEmail.getText().toString().trim();
            String newPassword = etPassword.getText().toString().trim();

            if (newUsername.isEmpty() || newEmail.isEmpty()) {
                Toast.makeText(this, "Vui lòng không để trống Tên và Email", Toast.LENGTH_SHORT).show();
                return;
            }

            if (dbHelper.updateUser(userId, newUsername, newEmail, newPassword)) {
                // Update SharedPreferences
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("username", newUsername);
                editor.putString("email", newEmail);
                editor.apply();

                Toast.makeText(this, "Cập nhật thông tin thành công!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Lỗi khi cập nhật thông tin", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
