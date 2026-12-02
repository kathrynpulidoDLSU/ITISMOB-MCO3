package com.example.greendoorz;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;

public class ReservationAdapter extends RecyclerView.Adapter<ReservationAdapter.ViewHolder> {

    private Context context;
    private ArrayList<Reservation> list;

    public ReservationAdapter(Context context, ArrayList<Reservation> list) {
        this.context = context;
        this.list = list;
    }

    // Swap the list when the user taps Upcoming / Past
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

        holder.btnDetails.setOnClickListener(v ->
                Toast.makeText(context, "Details: " + r.getRoomName(), Toast.LENGTH_SHORT).show());

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRoomName, tvDetails, tvDateTime;
        MaterialButton btnDetails;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoomName = itemView.findViewById(R.id.tvRoomName);
            tvDetails = itemView.findViewById(R.id.tvDetails);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            btnDetails = itemView.findViewById(R.id.btnDetails);
        }
    }
}
