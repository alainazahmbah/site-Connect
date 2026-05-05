package com.sitesense.sitesense;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CrewMemberAdapter extends
        RecyclerView.Adapter<CrewMemberAdapter.CrewViewHolder> {

    public interface CrewActionListener {
        void onEditCrew(CrewMember crew);
        void onDeleteCrew(CrewMember crew);
    }

    private final List<CrewMember> crewList;
    private final CrewActionListener listener;

    public CrewMemberAdapter(List<CrewMember> crewList, CrewActionListener listener) {
        this.crewList = crewList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CrewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_crew_member, parent, false);
        return new CrewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CrewViewHolder holder, int position) {
        CrewMember crew = crewList.get(position);

        holder.tvPersonName.setText(crew.getName());
        holder.tvPersonSub.setText(crew.getRole() != null ?
                crew.getRole() : "No role specified");

        // Avatar initials
        String initials = getInitials(crew.getName());
        holder.tvAvatar.setText(initials);

        // On site badge
        if (crew.isOnSite()) {
            holder.tvOnSite.setVisibility(View.VISIBLE);
        } else {
            holder.tvOnSite.setVisibility(View.GONE);
        }

        holder.btnEditPerson.setOnClickListener(v -> {
            if (listener != null) listener.onEditCrew(crew);
        });
        holder.btnDeletePerson.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteCrew(crew);
        });
    }

    @Override
    public int getItemCount() { return crewList.size(); }

    public void updateList(List<CrewMember> newList) {
        crewList.clear();
        crewList.addAll(newList);
        notifyDataSetChanged();
    }

    public void remove(CrewMember crew) {
        int pos = crewList.indexOf(crew);
        if (pos != -1) {
            crewList.remove(pos);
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

    public static class CrewViewHolder extends RecyclerView.ViewHolder {
        TextView tvAvatar, tvPersonName, tvPersonSub, tvOnSite;
        ImageButton btnEditPerson, btnDeletePerson;

        public CrewViewHolder(@NonNull View itemView) {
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