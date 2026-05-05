package com.sitesense.sitesense;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class IncidentAdapter extends RecyclerView.Adapter<IncidentAdapter.IncidentViewHolder> {

    public interface IncidentActionListener {
        void onEditIncident(IncidentReport incident);
        void onDeleteIncident(IncidentReport incident);
    }

    private final List<IncidentReport> incidentList;
    private final IncidentActionListener listener;

    public IncidentAdapter(List<IncidentReport> incidentList,
                           IncidentActionListener listener) {
        this.incidentList = incidentList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public IncidentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_incident, parent, false);
        return new IncidentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull IncidentViewHolder holder, int position) {
        IncidentReport incident = incidentList.get(position);

        holder.tvIncidentTitle.setText(incident.getTitle());
        holder.tvLocation.setText(incident.getLocation() != null ?
                incident.getLocation() : "Location not specified");
        holder.tvReportedBy.setText("Reported by " + incident.getReportedBy());
        holder.tvTimeAgo.setText(incident.getTimeAgo());
        holder.tvStatus.setText(incident.getStatus());
        holder.tvSeverity.setText(incident.getSeverity());

        // Status color
        holder.tvStatus.setTextColor(incident.getStatusColor());

        // Severity color
        holder.tvSeverity.setTextColor(incident.getSeverityColor());

        // Severity bar color
        holder.severityBar.setBackgroundColor(incident.getSeverityColor());

        // Buttons
        holder.btnEditIncident.setOnClickListener(v -> {
            if (listener != null) listener.onEditIncident(incident);
        });

        holder.btnDeleteIncident.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteIncident(incident);
        });
    }

    @Override
    public int getItemCount() {
        return incidentList.size();
    }

    public void updateList(List<IncidentReport> newList) {
        incidentList.clear();
        incidentList.addAll(newList);
        notifyDataSetChanged();
    }

    public void removeIncident(IncidentReport incident) {
        int pos = incidentList.indexOf(incident);
        if (pos != -1) {
            incidentList.remove(pos);
            notifyItemRemoved(pos);
        }
    }

    public static class IncidentViewHolder extends RecyclerView.ViewHolder {
        View severityBar;
        TextView tvIncidentTitle, tvStatus, tvLocation;
        TextView tvReportedBy, tvTimeAgo, tvSeverity;
        ImageButton btnEditIncident, btnDeleteIncident;

        public IncidentViewHolder(@NonNull View itemView) {
            super(itemView);
            severityBar = itemView.findViewById(R.id.severityBar);
            tvIncidentTitle = itemView.findViewById(R.id.tvIncidentTitle);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvReportedBy = itemView.findViewById(R.id.tvReportedBy);
            tvTimeAgo = itemView.findViewById(R.id.tvTimeAgo);
            tvSeverity = itemView.findViewById(R.id.tvSeverity);
            btnEditIncident = itemView.findViewById(R.id.btnEditIncident);
            btnDeleteIncident = itemView.findViewById(R.id.btnDeleteIncident);
        }
    }
}