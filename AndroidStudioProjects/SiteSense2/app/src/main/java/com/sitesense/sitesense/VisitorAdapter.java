package com.sitesense.sitesense;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class VisitorAdapter extends
        RecyclerView.Adapter<VisitorAdapter.VisitorViewHolder> {

    public interface VisitorActionListener {
        void onEditVisitor(Visitor visitor);
        void onDeleteVisitor(Visitor visitor);
    }

    private final List<Visitor> visitorList;
    private final VisitorActionListener listener;

    public VisitorAdapter(List<Visitor> visitorList, VisitorActionListener listener) {
        this.visitorList = visitorList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VisitorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_crew_member, parent, false);
        return new VisitorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VisitorViewHolder holder, int position) {
        Visitor visitor = visitorList.get(position);

        holder.tvPersonName.setText(visitor.getName());
        holder.tvPersonSub.setText(visitor.getCompany() != null ?
                visitor.getCompany() + " — " + visitor.getPurpose()
                : visitor.getPurpose());

        String initials = getInitials(visitor.getName());
        holder.tvAvatar.setText(initials);
        holder.tvAvatar.setBackgroundResource(R.drawable.bg_visitor_avatar);
        holder.tvOnSite.setVisibility(View.GONE);

        holder.btnEditPerson.setOnClickListener(v -> {
            if (listener != null) listener.onEditVisitor(visitor);
        });
        holder.btnDeletePerson.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteVisitor(visitor);
        });
    }

    @Override
    public int getItemCount() { return visitorList.size(); }

    public void updateList(List<Visitor> newList) {
        visitorList.clear();
        visitorList.addAll(newList);
        notifyDataSetChanged();
    }

    public void remove(Visitor visitor) {
        int pos = visitorList.indexOf(visitor);
        if (pos != -1) {
            visitorList.remove(pos);
            notifyItemRemoved(pos);
        }
    }

    private String getInitials(String name) {
        if (name == null || name.isEmpty()) return "?";
        String[] parts = name.trim().split(" ");
        if (parts.length >= 2) {
            return String.valueOf(parts[0].charAt(0)).toUpperCase()
                    + String.valueOf(parts[1].charAt(0)).toUpperCase();
        }
        return String.valueOf(parts[0].charAt(0)).toUpperCase();
    }

    public static class VisitorViewHolder extends RecyclerView.ViewHolder {
        TextView tvAvatar, tvPersonName, tvPersonSub, tvOnSite;
        ImageButton btnEditPerson, btnDeletePerson;

        public VisitorViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAvatar = itemView.findViewById(R.id.tvAvatar);
            tvPersonName = itemView.findViewById(R.id.tvPersonName);
            tvPersonSub = itemView.findViewById(R.id.tvPersonSub);
            tvOnSite = itemView.findViewById(R.id.tvOnSite);
            btnEditPerson = itemView.findViewById(R.id.btnEditPerson);
            btnDeletePerson = itemView.findViewById(R.id.btnDeletePerson);
        }
    }
}