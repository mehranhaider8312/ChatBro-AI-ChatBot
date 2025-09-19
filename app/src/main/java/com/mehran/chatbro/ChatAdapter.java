package com.mehran.chatbro;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.ai.type.Content;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {

    private List<Chat> chatList;
    private ChatViewHolder currentView;
    private Context context;

    public ChatAdapter(List<Chat> chatList, Context context) {
        this.context = context;
        this.chatList = chatList;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.single_chat_design, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {

        Chat chat = chatList.get(position);
        currentView = holder;
        holder.botMessageContainer.setVisibility(View.GONE);
        holder.userMessageContainer.setVisibility(View.GONE);
        holder.typingIndicator.setVisibility(View.GONE);

        if (chat.getChatText() == null) {
            holder.typingIndicator.setVisibility(View.VISIBLE);
        } else if (chat.getUser()) {
            // Show user bubble
            holder.typingIndicator.setVisibility(View.VISIBLE);

            holder.userMessageContainer.setVisibility(View.VISIBLE);
            holder.userMessageText.setText(chat.getChatText());
            holder.userMessageTime.setText(formatTime(chat.getMessageTime()));
        } else {
            // Show bot bubble
            holder.botMessageContainer.setVisibility(View.VISIBLE);
            holder.botMessageText.setText(chat.getChatText());
            holder.botMessageTime.setText(formatTime(chat.getMessageTime()));
        }

        holder.ivCopyContent.setOnClickListener(V ->{

            String currentMessageData = holder.botMessageText.getText().toString().trim();
            copyToClipboard(currentMessageData);
        });

    }

    public void setTypingIndicator(boolean isTyping){
        if (isTyping)
            currentView.typingIndicator.setVisibility(View.VISIBLE);
        else
            currentView.typingIndicator.setVisibility(View.GONE);
    }

    private String formatTime(LocalTime time) {
        if (time != null) {
            return time.format(DateTimeFormatter.ofPattern("HH:mm"));
        }
        return "";
    }

    private void copyToClipboard(String text){

        ClipboardManager clipBoardManager = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Bot Result",text);
        clipBoardManager.setPrimaryClip(clip);
        Toast.makeText(context,"Content Copied to Clip Board",Toast.LENGTH_SHORT).show();

    }


    @Override
    public int getItemCount() {
        return chatList.size();
    }

    static class ChatViewHolder extends RecyclerView.ViewHolder {
        LinearLayout botMessageContainer, userMessageContainer, typingIndicator;
        TextView botMessageText, botMessageTime, userMessageText, userMessageTime;
        ImageView ivCopyContent;

        public ChatViewHolder(@NonNull View itemView) {
            super(itemView);

            botMessageContainer = itemView.findViewById(R.id.botMessageContainer);
            botMessageText = itemView.findViewById(R.id.botMessageText);
            botMessageTime = itemView.findViewById(R.id.botMessageTime);

            userMessageContainer = itemView.findViewById(R.id.userMessageContainer);
            userMessageText = itemView.findViewById(R.id.userMessageText);
            userMessageTime = itemView.findViewById(R.id.userMessageTime);

            typingIndicator = itemView.findViewById(R.id.typingIndicator);
            ivCopyContent = itemView.findViewById(R.id.ivCopyContent);
        }
    }
}
