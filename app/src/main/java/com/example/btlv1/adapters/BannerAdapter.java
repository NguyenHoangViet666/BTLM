package com.example.btlv1.adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.btlv1.NovelDetailActivity;
import com.example.btlv1.R;
import com.example.btlv1.models.Novel;
import java.util.List;

public class BannerAdapter extends RecyclerView.Adapter<BannerAdapter.BannerViewHolder> {

    private Context context;
    private List<Novel> featuredNovels;

    public BannerAdapter(Context context, List<Novel> featuredNovels) {
        this.context = context;
        this.featuredNovels = featuredNovels;
    }

    @NonNull
    @Override
    public BannerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_banner, parent, false);
        return new BannerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BannerViewHolder holder, int position) {
        Novel novel = featuredNovels.get(position);
        holder.tvTitle.setText(novel.getTitle());
        holder.tvAuthor.setText("Tác giả: " + novel.getAuthor());
        
        // HIỂN THỊ ẢNH BÌA THẬT LÊN BANNER
        if (novel.getCoverUrl() != null && !novel.getCoverUrl().isEmpty()) {
            try {
                holder.ivBanner.setImageURI(Uri.parse(novel.getCoverUrl()));
            } catch (Exception e) {
                holder.ivBanner.setImageResource(R.mipmap.ic_launcher);
            }
        } else {
            holder.ivBanner.setImageResource(R.mipmap.ic_launcher);
        }

        holder.btnRead.setOnClickListener(v -> {
            Intent intent = new Intent(context, NovelDetailActivity.class);
            intent.putExtra("novelId", novel.getId());
            context.startActivity(intent);
        });
        
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, NovelDetailActivity.class);
            intent.putExtra("novelId", novel.getId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return featuredNovels.size();
    }

    public static class BannerViewHolder extends RecyclerView.ViewHolder {
        ImageView ivBanner;
        TextView tvTitle, tvAuthor;
        Button btnRead;

        public BannerViewHolder(@NonNull View itemView) {
            super(itemView);
            ivBanner = itemView.findViewById(R.id.ivBannerImage);
            tvTitle = itemView.findViewById(R.id.tvBannerTitle);
            tvAuthor = itemView.findViewById(R.id.tvBannerAuthor);
            btnRead = itemView.findViewById(R.id.btnBannerRead);
        }
    }
}
