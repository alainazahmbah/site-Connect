package com.sitesense.sitesense;

import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    public static final int TYPE_USER = 0;
    public static final int TYPE_AI = 1;

    public static class Message {
        String text;
        Bitmap image;
        int type;

        public Message(String text, int type) {
            this.text = text;
            this.type = type;
        }

        public Message(String text, Bitmap image, int type) {
            this.text = text;
            this.image = image;
            this.type = type;
        }
    }

    private final List<Message> messages;

    public MessageAdapter(List<Message> messages) {
        this.messages = messages;
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        Message message = messages.get(position);

        holder.userMessageContainer.setVisibility(View.GONE);
        holder.aiMessageContainer.setVisibility(View.GONE);
        holder.tvUserMessage.setVisibility(View.GONE);
        holder.userImage.setVisibility(View.GONE);

        if (message.type == TYPE_USER) {
            holder.userMessageContainer.setVisibility(View.VISIBLE);

            if (message.image != null) {
                holder.userImage.setVisibility(View.VISIBLE);
                holder.userImage.setImageBitmap(message.image);
            }

            if (message.text != null && !message.text.isEmpty()) {
                holder.tvUserMessage.setVisibility(View.VISIBLE);
                holder.tvUserMessage.setText(message.text);
            }

        } else {
            holder.aiMessageContainer.setVisibility(View.VISIBLE);
            holder.tvAiMessage.setText(message.text);
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    public static class MessageViewHolder extends RecyclerView.ViewHolder {
        LinearLayout userMessageContainer;
        LinearLayout aiMessageContainer;
        TextView tvUserMessage;
        TextView tvAiMessage;
        ImageView userImage;

        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            userMessageContainer = itemView.findViewById(R.id.userMessageContainer);
            aiMessageContainer = itemView.findViewById(R.id.aiMessageContainer);
            tvUserMessage = itemView.findViewById(R.id.tvUserMessage);
            tvAiMessage = itemView.findViewById(R.id.tvAiMessage);
            userImage = itemView.findViewById(R.id.userImage);
        }
    }
}