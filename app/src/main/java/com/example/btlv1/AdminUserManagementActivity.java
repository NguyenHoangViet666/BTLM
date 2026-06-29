package com.example.btlv1;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.btlv1.adapters.UserAdapter;
import com.example.btlv1.database.DatabaseHelper;
import com.example.btlv1.models.User;
import java.util.ArrayList;
import java.util.List;

public class AdminUserManagementActivity extends AppCompatActivity {

    private RecyclerView rvUsers;
    private UserAdapter adapter;
    private List<User> userList;
    private DatabaseHelper dbHelper;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_user_management);

        dbHelper = new DatabaseHelper(this);
        
        // Lấy ID của Admin đang đăng nhập để ẩn khỏi danh sách
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentUserId = prefs.getString("userId", "");

        rvUsers = findViewById(R.id.rvUserMgmt);
        rvUsers.setLayoutManager(new LinearLayoutManager(this));

        Toolbar toolbar = findViewById(R.id.toolbarUserMgmt);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        loadUsers();
    }

    private void loadUsers() {
        userList = new ArrayList<>();
        Cursor cursor = dbHelper.getAllUsersWithRoles();
        if (cursor.moveToFirst()) {
            do {
                String userId = cursor.getString(cursor.getColumnIndexOrThrow("id"));
                
                // NẾU LÀ BẢN THÂN THÌ BỎ QUA, KHÔNG HIỆN LÊN ĐỂ TRÁNH TỰ XÓA MÌNH :)))
                if (userId.equals(currentUserId)) continue;

                userList.add(new User(
                        userId,
                        cursor.getString(cursor.getColumnIndexOrThrow("username")),
                        cursor.getString(cursor.getColumnIndexOrThrow("email")),
                        cursor.getString(cursor.getColumnIndexOrThrow("role_name"))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();

        adapter = new UserAdapter(this, userList);
        rvUsers.setAdapter(adapter);
    }
}
