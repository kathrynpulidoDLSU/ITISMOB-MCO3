package com.example.greendoorz;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.ViewHolder> {

    private Context context;
    private ArrayList<Room> list;

    public RoomAdapter(Context context, ArrayList<Room> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_room, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Room room = list.get(position);

        holder.tvRoomName.setText(room.getRoomName());
        holder.tvRoomInfo.setText(room.getBuilding() + " · Floor " + room.getFloor()
                + " · Seats " + room.getSeats());
        holder.tvStatus.setText(room.getStatus());

        // Change dot color depending on the room's status
        int dotColor;
        if (room.getStatus().equals("Available")) {
            dotColor = Color.parseColor("#1B8E4B");
        } else if (room.getStatus().equals("Occupied")) {
            dotColor = Color.parseColor("#D32F2F");
        } else {
            dotColor = Color.parseColor("#F9A825");   // Reserved
        }
        holder.viewDot.setBackgroundTintList(ColorStateList.valueOf(dotColor));

        holder.btnDetails.setOnClickListener(v -> {
            Intent intent = new Intent(context, RoomDetailsActivity.class);
            intent.putExtra("EXTRA_ROOM_NAME", room.getRoomName());
            intent.putExtra("room", room);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() { return list.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRoomName, tvRoomInfo, tvStatus;
        View viewDot;
        MaterialButton btnDetails;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoomName = itemView.findViewById(R.id.tvRoomName);
            tvRoomInfo = itemView.findViewById(R.id.tvRoomInfo);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            viewDot = itemView.findViewById(R.id.viewDot);
            btnDetails = itemView.findViewById(R.id.btnDetails);
        }
    }
}
