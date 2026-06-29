package com.example.btlv1;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.card.MaterialCardView;

public class AdminDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        Toolbar toolbar = findViewById(R.id.toolbarAdminDash);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        MaterialCardView cardNovels = findViewById(R.id.cardManageNovels);
        MaterialCardView cardUsers = findViewById(R.id.cardManageUsers);

        cardNovels.setOnClickListener(v -> {
            startActivity(new Intent(AdminDashboardActivity.this, AdminNovelListActivity.class));
        });

        cardUsers.setOnClickListener(v -> {
            startActivity(new Intent(AdminDashboardActivity.this, AdminUserManagementActivity.class));
        });
    }
}
