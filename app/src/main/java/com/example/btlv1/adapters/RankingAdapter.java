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
import com.example.btlv1.NovelDetailActivity;
import com.example.btlv1.R;
import com.example.btlv1.models.Novel;
import java.util.List;

public class RankingAdapter extends RecyclerView.Adapter<RankingAdapter.RankingViewHolder> {

    private Context context;
    private List<Novel> rankingList;

    public RankingAdapter(Context context, List<Novel> rankingList) {
        this.context = context;
        this.rankingList = rankingList;
    }

    @NonNull
    @Override
    public RankingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_ranking, parent, false);
        return new RankingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RankingViewHolder holder, int position) {
        Novel novel = rankingList.get(position);
        holder.tvRank.setText(String.valueOf(position + 1));
        holder.tvTitle.setText(novel.getTitle());
        holder.tvAuthor.setText(novel.getAuthor());
        holder.tvRating.setText(String.format("★ %.1f", novel.getRating()));

        if (novel.getCoverUrl() != null && !novel.getCoverUrl().isEmpty()) {
            try {
                holder.ivCover.setImageURI(Uri.parse(novel.getCoverUrl()));
            } catch (Exception e) {
                holder.ivCover.setImageResource(R.mipmap.ic_launcher);
            }
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, NovelDetailActivity.class);
            intent.putExtra("novelId", novel.getId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return Math.min(rankingList.size(), 3); // Chỉ lấy Top 3 cho đẹp
    }

    public static class RankingViewHolder extends RecyclerView.ViewHolder {
        TextView tvRank, tvTitle, tvAuthor, tvRating;
        ImageView ivCover;

        public RankingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRank = itemView.findViewById(R.id.tvRankNumber);
            tvTitle = itemView.findViewById(R.id.tvRankTitle);
            tvAuthor = itemView.findViewById(R.id.tvRankAuthor);
            tvRating = itemView.findViewById(R.id.tvRankRating);
            ivCover = itemView.findViewById(R.id.ivRankCover);
        }
    }
}
