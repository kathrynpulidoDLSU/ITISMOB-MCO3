package com.example.greendoorz;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;

public class ReservationAdapter extends RecyclerView.Adapter<ReservationAdapter.ViewHolder> {

    /** MainActivity implements this so it can show the dialogs and touch the database. */
    public interface Listener {
        void onDetails(Reservation reservation);
        void onCancel(Reservation reservation);
    }

    private final Context context;
    private final Listener listener;
    private ArrayList<Reservation> list;

    public ReservationAdapter(Context context, ArrayList<Reservation> list, Listener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    // Swap the list when the user taps Upcoming / Past, or when the data changes
    public void setList(ArrayList<Reservation> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_reservation, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Reservation r = list.get(position);

        holder.tvRoomName.setText(r.getRoomName());
        holder.tvDetails.setText(r.getDetails());
        holder.tvDateTime.setText(r.getDateTime());

        holder.tvStatus.setText(r.getDisplayStatus());
        holder.tvStatus.setTextColor(statusColor(r.getDisplayStatus()));

        // Cancel only shows for reservations that can still be cancelled
        holder.btnCancel.setVisibility(r.isCancellable() ? View.VISIBLE : View.GONE);

        holder.btnDetails.setOnClickListener(v -> listener.onDetails(r));
        holder.btnCancel.setOnClickListener(v -> listener.onCancel(r));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    private int statusColor(String status) {
        switch (status) {
            case DatabaseHelper.RES_STATUS_UPCOMING:
                return Color.parseColor("#F9A825");
            case DatabaseHelper.RES_STATUS_CHECKED_IN:
                return Color.parseColor("#1B8E4B");
            case DatabaseHelper.RES_STATUS_COMPLETED:
                return Color.parseColor("#4F5F57");
            default: // Cancelled, Missed
                return Color.parseColor("#D32F2F");
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRoomName, tvDetails, tvDateTime, tvStatus;
        MaterialButton btnDetails, btnCancel;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoomName = itemView.findViewById(R.id.tvRoomName);
            tvDetails = itemView.findViewById(R.id.tvDetails);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnDetails = itemView.findViewById(R.id.btnDetails);
            btnCancel = itemView.findViewById(R.id.btnCancel);
        }
    }
}
