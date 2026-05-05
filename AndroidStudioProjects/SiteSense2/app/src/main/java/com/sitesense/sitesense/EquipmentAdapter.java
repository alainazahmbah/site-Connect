package com.sitesense.sitesense;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class EquipmentAdapter extends
        RecyclerView.Adapter<EquipmentAdapter.EquipmentViewHolder> {

    public interface EquipmentActionListener {
        void onEditEquipment(Equipment equipment);
        void onDeleteEquipment(Equipment equipment);
    }

    private List<Equipment> equipmentList;
    private List<Equipment> equipmentListFull;
    private final EquipmentActionListener listener;

    public EquipmentAdapter(List<Equipment> equipmentList,
                            EquipmentActionListener listener) {
        this.equipmentList = equipmentList;
        this.equipmentListFull = new ArrayList<>(equipmentList);
        this.listener = listener;
    }

    @NonNull
    @Override
    public EquipmentViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_equipment, parent, false);
        return new EquipmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EquipmentViewHolder holder,
                                 int position) {
        Equipment e = equipmentList.get(position);

        holder.tvCategoryEmoji.setText(e.getCategoryEmoji());
        holder.tvEquipmentName.setText(e.getName());
        holder.tvLocation.setText("📍 " + (e.getLocation() != null
                && !e.getLocation().isEmpty() ? e.getLocation() : "No location"));
        holder.tvStatus.setText(e.getStatus());
        holder.tvStatus.setTextColor(e.getStatusColor());
        holder.tvCondition.setText(e.getCondition());
        holder.tvCondition.setTextColor(e.getConditionColor());
        holder.tvQuantity.setText("Qty: " + e.getQuantity());
        holder.statusBar.setBackgroundColor(e.getStatusColor());

        holder.btnEditEquipment.setOnClickListener(v -> {
            if (listener != null) listener.onEditEquipment(e);
        });
        holder.btnDeleteEquipment.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteEquipment(e);
        });
    }

    @Override
    public int getItemCount() { return equipmentList.size(); }

    public void updateList(List<Equipment> newList) {
        equipmentList.clear();
        equipmentListFull.clear();
        equipmentList.addAll(newList);
        equipmentListFull.addAll(newList);
        notifyDataSetChanged();
    }

    public void filter(String query) {
        equipmentList.clear();
        if (query.isEmpty()) {
            equipmentList.addAll(equipmentListFull);
        } else {
            String lower = query.toLowerCase().trim();
            for (Equipment e : equipmentListFull) {
                if (e.getName().toLowerCase().contains(lower) ||
                        (e.getCategory() != null &&
                                e.getCategory().toLowerCase().contains(lower)) ||
                        (e.getLocation() != null &&
                                e.getLocation().toLowerCase().contains(lower))) {
                    equipmentList.add(e);
                }
            }
        }
        notifyDataSetChanged();
    }

    public void filterByStatus(String status) {
        equipmentList.clear();
        if (status.equals("All")) {
            equipmentList.addAll(equipmentListFull);
        } else {
            for (Equipment e : equipmentListFull) {
                if (status.equals(e.getStatus()) ||
                        status.equals(e.getCategory())) {
                    equipmentList.add(e);
                }
            }
        }
        notifyDataSetChanged();
    }

    public void remove(Equipment equipment) {
        int pos = equipmentList.indexOf(equipment);
        if (pos != -1) {
            equipmentList.remove(pos);
            equipmentListFull.remove(equipment);
            notifyItemRemoved(pos);
        }
    }

    public static class EquipmentViewHolder extends RecyclerView.ViewHolder {
        View statusBar;
        TextView tvCategoryEmoji, tvEquipmentName, tvLocation;
        TextView tvStatus, tvCondition, tvQuantity;
        ImageButton btnEditEquipment, btnDeleteEquipment;

        public EquipmentViewHolder(@NonNull View itemView) {
            super(itemView);
            statusBar = itemView.findViewById(R.id.statusBar);
            tvCategoryEmoji = itemView.findViewById(R.id.tvCategoryEmoji);
            tvEquipmentName = itemView.findViewById(R.id.tvEquipmentName);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvCondition = itemView.findViewById(R.id.tvCondition);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            btnEditEquipment = itemView.findViewById(R.id.btnEditEquipment);
            btnDeleteEquipment = itemView.findViewById(R.id.btnDeleteEquipment);
        }
    }
}