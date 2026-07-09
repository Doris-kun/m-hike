package com.example.mhike.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhike.R;
import com.example.mhike.models.Hike;

import java.util.List;

/**
 * HikeAdapter - Adapter cho RecyclerView, hien thi danh sach cac Hike
 *
 * Adapter la "cau noi" giua data (List<Hike>) va UI (RecyclerView).
 * No co 3 nhiem vu chinh:
 *   1. Tao ViewHolder cho 1 dong (onCreateViewHolder)
 *   2. Gan data vao ViewHolder (onBindViewHolder)
 *   3. Bao co bao nhieu dong (getItemCount)
 *
 * Ngoai ra, ho tro click listener de xu ly khi user bam vao 1 hike.
 */
public class HikeAdapter extends RecyclerView.Adapter<HikeAdapter.HikeViewHolder> {

    // ==================== FIELDS ====================

    private List<Hike> hikeList;
    private OnHikeClickListener clickListener;


    // ==================== INTERFACE CLICK LISTENER ====================

    /**
     * Interface de Activity implement.
     * Khi user bam vao 1 hike, Adapter se goi ham onHikeClick() cua Activity.
     */
    public interface OnHikeClickListener {
        void onHikeClick(Hike hike);
    }


    // ==================== CONSTRUCTOR ====================

    public HikeAdapter(List<Hike> hikeList, OnHikeClickListener clickListener) {
        this.hikeList = hikeList;
        this.clickListener = clickListener;
    }


    // ==================== HAM UPDATE DATA ====================

    /**
     * Goi ham nay khi data thay doi (VD: user vua them hike moi, hoac xoa)
     */
    public void updateData(List<Hike> newList) {
        this.hikeList = newList;
        notifyDataSetChanged();
    }


    // ==================== 3 HAM BAT BUOC CUA ADAPTER ====================

    /**
     * 1. Tao 1 ViewHolder moi.
     */
    @NonNull
    @Override
    public HikeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_hike, parent, false);
        return new HikeViewHolder(view);
    }

    /**
     * 2. Gan data vao ViewHolder o vi tri position.
     */
    @Override
    public void onBindViewHolder(@NonNull HikeViewHolder holder, int position) {
        Hike hike = hikeList.get(position);

        holder.textViewName.setText(hike.getName());
        holder.textViewLocation.setText("Location: " + hike.getLocation());
        holder.textViewDate.setText("Date: " + hike.getDate());
        holder.textViewDifficulty.setText("Difficulty: " + hike.getDifficulty());
        holder.textViewLength.setText(hike.getLength() + " km");

        // Set click listener cho ca CardView
        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onHikeClick(hike);
            }
        });
    }

    /**
     * 3. Tra ve tong so item.
     */
    @Override
    public int getItemCount() {
        return hikeList == null ? 0 : hikeList.size();
    }


    // ==================== VIEWHOLDER CLASS ====================

    /**
     * ViewHolder - dai dien cho 1 dong (1 CardView) trong list.
     * Giu tham chieu den cac TextView de truy cap nhanh.
     */
    public static class HikeViewHolder extends RecyclerView.ViewHolder {
        TextView textViewName;
        TextView textViewLocation;
        TextView textViewDate;
        TextView textViewDifficulty;
        TextView textViewLength;

        public HikeViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewName = itemView.findViewById(R.id.textViewHikeName);
            textViewLocation = itemView.findViewById(R.id.textViewHikeLocation);
            textViewDate = itemView.findViewById(R.id.textViewHikeDate);
            textViewDifficulty = itemView.findViewById(R.id.textViewHikeDifficulty);
            textViewLength = itemView.findViewById(R.id.textViewHikeLength);
        }
    }
}