package com.example.btlv1.adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.btlv1.AdminActivity;
import com.example.btlv1.AdminAddChapterActivity;
import com.example.btlv1.NovelDetailActivity;
import com.example.btlv1.R;
import com.example.btlv1.models.Novel;
import java.util.List;

public class NovelAdapter extends RecyclerView.Adapter<NovelAdapter.NovelViewHolder> {

    private Context context;
    private List<Novel> novelList;
    private boolean isAdminMode = false;

    public NovelAdapter(Context context, List<Novel> novelList) {
        this.context = context;
        this.novelList = novelList;
    }

    public void setAdminMode(boolean adminMode) {
        this.isAdminMode = adminMode;
    }

    public void updateList(List<Novel> newList) {
        this.novelList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NovelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_novel, parent, false);
        return new NovelViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NovelViewHolder holder, int viewType) {
        Novel novel = novelList.get(viewType);
        holder.tvTitle.setText(novel.getTitle());
        holder.tvAuthor.setText(novel.getAuthor());
        holder.tvStatus.setText(novel.getStatus());
        holder.tvRating.setText(String.format("★ %.1f", novel.getRating()));
        
        // HIỂN THỊ ẢNH BÌA THẬT NẾU CÓ
        if (novel.getCoverUrl() != null && !novel.getCoverUrl().isEmpty()) {
            try {
                holder.ivCover.setImageURI(Uri.parse(novel.getCoverUrl()));
            } catch (Exception e) {
                holder.ivCover.setImageResource(R.mipmap.ic_launcher);
            }
        } else {
            holder.ivCover.setImageResource(R.mipmap.ic_launcher);
        }

        holder.itemView.setOnClickListener(v -> {
            if (isAdminMode) {
                Intent intent = new Intent(context, AdminActivity.class);
                intent.putExtra("novelId", novel.getId());
                intent.putExtra("title", novel.getTitle());
                intent.putExtra("author", novel.getAuthor());
                intent.putExtra("desc", novel.getDescription());
                intent.putExtra("type", novel.getType());
                intent.putExtra("status", novel.getStatus());
                intent.putExtra("isFeatured", novel.isFeatured());
                context.startActivity(intent);
            } else {
                Intent intent = new Intent(context, NovelDetailActivity.class);
                intent.putExtra("novelId", novel.getId());
                context.startActivity(intent);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (isAdminMode) {
                Intent intent = new Intent(context, AdminAddChapterActivity.class);
                intent.putExtra("novelId", novel.getId());
                intent.putExtra("novelTitle", novel.getTitle());
                context.startActivity(intent);
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return novelList.size();
    }

    public static class NovelViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvAuthor, tvStatus, tvRating;
        ImageView ivCover;

        public NovelViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvAuthor = itemView.findViewById(R.id.tvAuthor);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvRating = itemView.findViewById(R.id.tvRating);
            ivCover = itemView.findViewById(R.id.ivCover);
        }
    }
}
