package com.example.btlv1.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.btlv1.NovelDetailActivity;
import com.example.btlv1.R;
import com.example.btlv1.models.Novel;
import java.util.List;

public class HotNovelAdapter extends RecyclerView.Adapter<HotNovelAdapter.HotViewHolder> {

    private Context context;
    private List<Novel> novelList;

    public HotNovelAdapter(Context context, List<Novel> novelList) {
        this.context = context;
        this.novelList = novelList;
    }

    @NonNull
    @Override
    public HotViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_novel_horizontal, parent, false);
        return new HotViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HotViewHolder holder, int viewType) {
        Novel novel = novelList.get(viewType);
        holder.tvTitle.setText(novel.getTitle());
        holder.tvRating.setText(String.format("★ %.1f", novel.getRating()));
        holder.ivCover.setImageResource(R.mipmap.ic_launcher);

        // Hiển thị nhãn HOT nếu điểm đánh giá >= 4.5
        if (novel.getRating() >= 4.5f) {
            holder.tvBadgeHot.setVisibility(View.VISIBLE);
        } else {
            holder.tvBadgeHot.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, NovelDetailActivity.class);
            intent.putExtra("novelId", novel.getId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return novelList.size();
    }

    public static class HotViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvRating, tvBadgeHot;
        ImageView ivCover;

        public HotViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitleHoriz);
            tvRating = itemView.findViewById(R.id.tvRatingHoriz);
            tvBadgeHot = itemView.findViewById(R.id.tvBadgeHot);
            ivCover = itemView.findViewById(R.id.ivCoverHoriz);
        }
    }
}
