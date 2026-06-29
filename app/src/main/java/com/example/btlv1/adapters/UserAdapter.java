package com.example.btlv1.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import com.example.btlv1.R;
import com.example.btlv1.database.DatabaseHelper;
import com.example.btlv1.models.User;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private Context context;
    private List<User> userList;
    private DatabaseHelper dbHelper;

    public UserAdapter(Context context, List<User> userList) {
        this.context = context;
        this.userList = userList;
        this.dbHelper = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = userList.get(position);
        holder.tvUsername.setText(user.getUsername());
        holder.tvEmail.setText(user.getEmail());
        holder.tvRole.setText(user.getRole());

        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Xác nhận xóa")
                    .setMessage("Bạn có chắc chắn muốn xóa người dùng " + user.getUsername() + "?")
                    .setPositiveButton("Xóa", (dialog, which) -> {
                        if (dbHelper.deleteUser(user.getId())) {
                            userList.remove(position);
                            notifyItemRemoved(position);
                            notifyItemRangeChanged(position, userList.size());
                            Toast.makeText(context, "Đã xóa người dùng", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });

        // Nhấn giữ để đổi quyền Admin/User
        holder.itemView.setOnLongClickListener(v -> {
            String newRole = user.getRole().equals("Admin") ? "User" : "Admin";
            new AlertDialog.Builder(context)
                    .setTitle("Thay đổi quyền hạn")
                    .setMessage("Đổi quyền của " + user.getUsername() + " thành " + newRole + "?")
                    .setPositiveButton("Đồng ý", (dialog, which) -> {
                        dbHelper.updateUserRole(user.getId(), newRole);
                        // Cập nhật local list để hiện thị
                        userList.set(position, new User(user.getId(), user.getUsername(), user.getEmail(), newRole));
                        notifyItemChanged(position);
                        Toast.makeText(context, "Đã cập nhật quyền hạn", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView tvUsername, tvEmail, tvRole;
        ImageButton btnDelete;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUsername = itemView.findViewById(R.id.tvUserItemUsername);
            tvEmail = itemView.findViewById(R.id.tvUserItemEmail);
            tvRole = itemView.findViewById(R.id.tvUserItemRole);
            btnDelete = itemView.findViewById(R.id.btnDeleteUser);
        }
    }
}
