package com.example.btlv1.adapters;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import com.example.btlv1.AdminAddChapterActivity;
import com.example.btlv1.ChapterDetailActivity;
import com.example.btlv1.R;
import com.example.btlv1.database.DatabaseHelper;
import com.example.btlv1.models.Chapter;
import java.util.List;

public class ChapterAdapter extends RecyclerView.Adapter<ChapterAdapter.ChapterViewHolder> {

    private Context context;
    private List<Chapter> chapterList;
    private DatabaseHelper dbHelper;

    public ChapterAdapter(Context context, List<Chapter> chapterList) {
        this.context = context;
        this.chapterList = chapterList;
        this.dbHelper = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public ChapterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_chapter, parent, false);
        return new ChapterViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChapterViewHolder holder, int position) {
        Chapter chapter = chapterList.get(position);
        holder.tvTitle.setText(chapter.getTitle());
        
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ChapterDetailActivity.class);
            intent.putExtra("chapterTitle", chapter.getTitle());
            intent.putExtra("chapterContent", chapter.getContent());
            context.startActivity(intent);
        });

        // Long click for Admin options: Edit or Delete
        holder.itemView.setOnLongClickListener(v -> {
            SharedPreferences prefs = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
            String role = prefs.getString("role", "User");

            if ("Admin".equals(role)) {
                String[] options = {"Sửa chương", "Xóa chương"};
                new AlertDialog.Builder(context)
                    .setTitle("Tùy chọn quản trị")
                    .setItems(options, (dialog, which) -> {
                        if (which == 0) {
                            // EDIT CHAPTER
                            Intent intent = new Intent(context, AdminAddChapterActivity.class);
                            intent.putExtra("chapterId", chapter.getId());
                            intent.putExtra("chapterTitle", chapter.getTitle());
                            intent.putExtra("chapterContent", chapter.getContent());
                            // We might also need novelTitle for the UI in AdminAddChapterActivity
                            // but for simplicity we can pass a placeholder or get it from chapter model if stored
                            intent.putExtra("novelTitle", "Đang sửa..."); 
                            context.startActivity(intent);
                        } else {
                            // DELETE CHAPTER
                            confirmDelete(chapter, position);
                        }
                    })
                    .show();
                return true;
            }
            return false;
        });
    }

    private void confirmDelete(Chapter chapter, int position) {
        new AlertDialog.Builder(context)
            .setTitle("Xác nhận xóa")
            .setMessage("Bạn có chắc muốn xóa chương này?")
            .setPositiveButton("Xóa", (dialog, which) -> {
                if (dbHelper.deleteChapter(chapter.getId())) {
                    chapterList.remove(position);
                    notifyItemRemoved(position);
                    notifyItemRangeChanged(position, chapterList.size());
                    Toast.makeText(context, "Đã xóa chương", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Hủy", null)
            .show();
    }

    @Override
    public int getItemCount() {
        return chapterList.size();
    }

    public static class ChapterViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        public ChapterViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvChapterItemTitle);
        }
    }
}
