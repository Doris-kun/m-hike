package com.example.mhike.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhike.R;
import com.example.mhike.models.Observation;

import java.util.List;

/**
 * ObservationAdapter - Adapter cho RecyclerView hien thi danh sach observation
 *
 * Tuong tu HikeAdapter, gom 3 nhiem vu:
 *   1. onCreateViewHolder - tao ViewHolder moi
 *   2. onBindViewHolder - gan data vao view
 *   3. getItemCount - so luong item
 *
 * Ho tro click listener de xu ly khi user bam vao 1 observation.
 */
public class ObservationAdapter extends RecyclerView.Adapter<ObservationAdapter.ObservationViewHolder> {

    // ==================== FIELDS ====================
    private List<Observation> observationList;
    private OnObservationClickListener clickListener;


    // ==================== INTERFACE CLICK LISTENER ====================

    public interface OnObservationClickListener {
        void onObservationClick(Observation observation);
    }


    // ==================== CONSTRUCTOR ====================

    public ObservationAdapter(List<Observation> observationList, OnObservationClickListener clickListener) {
        this.observationList = observationList;
        this.clickListener = clickListener;
    }


    // ==================== UPDATE DATA ====================

    public void updateData(List<Observation> newList) {
        this.observationList = newList;
        notifyDataSetChanged();
    }


    // ==================== 3 HAM BAT BUOC ====================

    @NonNull
    @Override
    public ObservationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_observation, parent, false);
        return new ObservationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ObservationViewHolder holder, int position) {
        Observation obs = observationList.get(position);

        holder.textViewContent.setText(obs.getObservation());
        holder.textViewTime.setText("Time: " + obs.getTime());

        // Comments co the null hoac rong -> hien "No comments"
        String comments = obs.getComments();
        if (comments == null || comments.isEmpty()) {
            holder.textViewComments.setText("(No comments)");
        } else {
            holder.textViewComments.setText("Comments: " + comments);
        }

        // Click listener cho ca CardView
        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onObservationClick(obs);
            }
        });
    }

    @Override
    public int getItemCount() {
        return observationList == null ? 0 : observationList.size();
    }


    // ==================== VIEWHOLDER CLASS ====================

    public static class ObservationViewHolder extends RecyclerView.ViewHolder {
        TextView textViewContent;
        TextView textViewTime;
        TextView textViewComments;

        public ObservationViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewContent = itemView.findViewById(R.id.textViewObservationContent);
            textViewTime = itemView.findViewById(R.id.textViewObservationTime);
            textViewComments = itemView.findViewById(R.id.textViewObservationComments);
        }
    }
}