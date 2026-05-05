package com.sitesense.sitesense;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class DocumentAdapter extends RecyclerView.Adapter<DocumentAdapter.DocumentViewHolder> {

    public interface DocumentActionListener {
        void onOpenDocument(Document document);
        void onDeleteDocument(Document document);
    }

    private List<Document> documentList;
    private List<Document> documentListFull;
    private final DocumentActionListener listener;

    public DocumentAdapter(List<Document> documentList, DocumentActionListener listener) {
        this.documentList = documentList;
        this.documentListFull = new ArrayList<>(documentList);
        this.listener = listener;
    }

    @NonNull
    @Override
    public DocumentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_document, parent, false);
        return new DocumentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DocumentViewHolder holder, int position) {
        Document document = documentList.get(position);

        // Set document name
        holder.tvDocumentName.setText(document.getName());

        // Set uploaded by
        holder.tvUploadedBy.setText("Uploaded by " + document.getUploadedBy());

        // Set category
        holder.tvCategory.setText(document.getCategory());

        // Set file size
        holder.tvFileSize.setText(document.getReadableFileSize());

        // Set time ago
        holder.tvTimeAgo.setText(document.getTimeAgo());

        // Set file icon based on type
        setFileIcon(holder.ivFileIcon, document.getFileType());

        // Open button
        holder.btnOpenDocument.setOnClickListener(v -> {
            if (listener != null) listener.onOpenDocument(document);
        });

        // Delete button
        holder.btnDeleteDocument.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteDocument(document);
        });
    }

    @Override
    public int getItemCount() {
        return documentList.size();
    }

    // ─── SEARCH FILTER ───────────────────────────────────────────────────────────

    public void filter(String query) {
        documentList.clear();
        if (query.isEmpty()) {
            documentList.addAll(documentListFull);
        } else {
            String lowerQuery = query.toLowerCase().trim();
            for (Document doc : documentListFull) {
                if (doc.getName().toLowerCase().contains(lowerQuery) ||
                        doc.getCategory().toLowerCase().contains(lowerQuery) ||
                        doc.getFileType().toLowerCase().contains(lowerQuery)) {
                    documentList.add(doc);
                }
            }
        }
        notifyDataSetChanged();
    }

    // ─── CATEGORY FILTER ─────────────────────────────────────────────────────────

    public void filterByCategory(String category) {
        documentList.clear();
        if (category.equals("All")) {
            documentList.addAll(documentListFull);
        } else {
            for (Document doc : documentListFull) {
                if (doc.getCategory().equals(category)) {
                    documentList.add(doc);
                }
            }
        }
        notifyDataSetChanged();
    }

    // ─── UPDATE LIST ─────────────────────────────────────────────────────────────

    public void updateList(List<Document> newList) {
        documentList.clear();
        documentListFull.clear();
        documentList.addAll(newList);
        documentListFull.addAll(newList);
        notifyDataSetChanged();
    }

    // ─── REMOVE ITEM ─────────────────────────────────────────────────────────────

    public void removeDocument(Document document) {
        int position = documentList.indexOf(document);
        if (position != -1) {
            documentList.remove(position);
            documentListFull.remove(document);
            notifyItemRemoved(position);
        }
    }

    // ─── FILE ICON HELPER ────────────────────────────────────────────────────────

    private void setFileIcon(ImageView imageView, String fileType) {
        if (fileType == null) {
            imageView.setImageResource(R.drawable.ic_file_generic);
            return;
        }
        switch (fileType.toLowerCase()) {
            case "pdf":
                imageView.setImageResource(R.drawable.ic_pdf);
                break;
            case "doc":
            case "docx":
                imageView.setImageResource(R.drawable.ic_doc);
                break;
            case "xls":
            case "xlsx":
                imageView.setImageResource(R.drawable.ic_xls);
                break;
            case "jpg":
            case "jpeg":
            case "png":
                imageView.setImageResource(R.drawable.ic_image_file);
                break;
            case "dwg":
            case "dxf":
                imageView.setImageResource(R.drawable.ic_drawing);
                break;
            default:
                imageView.setImageResource(R.drawable.ic_file_generic);
                break;
        }
    }

    // ─── VIEW HOLDER ─────────────────────────────────────────────────────────────

    public static class DocumentViewHolder extends RecyclerView.ViewHolder {
        ImageView ivFileIcon;
        TextView tvDocumentName;
        TextView tvUploadedBy;
        TextView tvCategory;
        TextView tvFileSize;
        TextView tvTimeAgo;
        ImageButton btnOpenDocument;
        ImageButton btnDeleteDocument;

        public DocumentViewHolder(@NonNull View itemView) {
            super(itemView);
            ivFileIcon = itemView.findViewById(R.id.ivFileIcon);
            tvDocumentName = itemView.findViewById(R.id.tvDocumentName);
            tvUploadedBy = itemView.findViewById(R.id.tvUploadedBy);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvFileSize = itemView.findViewById(R.id.tvFileSize);
            tvTimeAgo = itemView.findViewById(R.id.tvTimeAgo);
            btnOpenDocument = itemView.findViewById(R.id.btnOpenDocument);
            btnDeleteDocument = itemView.findViewById(R.id.btnDeleteDocument);
        }
    }
}