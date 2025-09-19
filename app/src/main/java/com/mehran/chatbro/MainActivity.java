package com.mehran.chatbro;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.cardview.widget.CardView;

import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.firebase.FirebaseApp;
import com.google.firebase.ai.FirebaseAI;
import com.google.firebase.ai.GenerativeModel;
import com.google.firebase.ai.java.ChatFutures;
import com.google.firebase.ai.java.GenerativeModelFutures;
import com.google.firebase.ai.type.Content;
import com.google.firebase.ai.type.GenerateContentResponse;
import com.google.firebase.ai.type.GenerativeBackend;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    LinearLayoutManager layoutManager;
    LinearLayout defaultLayout;
    CardView recipeCard, imageCard, chatCard;
    RecyclerView chatsRecyclerView;
    ImageView ivSendMessage, ivProfile, ivDelete;
    EditText etUserMessage;
    TextView tvRecipeName;

    ChatFutures chatHistory;

    GenerativeModel generativeAI;
    GenerativeModelFutures model;

    ChatAdapter chatAdapter;
    List<Chat> chatsList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        init();

        chatCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String chatMessage = "Hello! I'd like to start a conversation.";
                showChatInterface();
                sendUserMessage(chatMessage);
            }
        });

        imageCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String imageMessage = "Can you help me generate creative ideas for images or describe how to create visual content?";
                showChatInterface();
                sendUserMessage(imageMessage);
            }
        });

        recipeCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String recipe = tvRecipeName.getText().toString();
                String recipeMessage = "Can you suggest a delicious recipe for " + recipe + " today?";
                sendUserMessage(recipeMessage);
            }
        });

        ivSendMessage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                InputMethodManager inputMethodManager = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);

                String promptMessage = etUserMessage.getText().toString().trim();
                if (TextUtils.isEmpty(promptMessage)) {
                    callToast("Cannot send an Empty message");
                    return;
                } else {
                    etUserMessage.setText("");
                    sendUserMessage(promptMessage);
                }
                if (inputMethodManager != null) {
                    inputMethodManager.hideSoftInputFromWindow(v.getWindowToken(), 0);
                }
            }
        });

        ivDelete.setOnClickListener(v -> {

            Button btnClearChat, btnCancel;
            View view = LayoutInflater.from(this).inflate(R.layout.confirm_dialog, null, false);
            btnClearChat = view.findViewById(R.id.btnClearChat);
            btnCancel = view.findViewById(R.id.btnCancel);

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setView(view);

            AlertDialog clearAlert = builder.create();
            clearAlert.show();

            btnClearChat.setOnClickListener(v2 -> {

                if (chatsList.isEmpty()) {
                    callToast("Start a Chat First");
                    clearAlert.dismiss();
                    return;
                }
                chatsList.clear();
                chatAdapter.notifyDataSetChanged();
                ivDelete.setImageResource(R.drawable.ic_bin_black);

                // Show default layout again
                defaultLayout.setVisibility(View.VISIBLE);
                chatsRecyclerView.setVisibility(View.GONE);

                clearAlert.dismiss();
            });

            btnCancel.setOnClickListener(v3 -> {
                clearAlert.dismiss();
            });
        });

    }
    private void init() {

        FirebaseApp.initializeApp(this);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        try {
            generativeAI = FirebaseAI.getInstance(GenerativeBackend.googleAI()).generativeModel("gemini-2.0-flash-exp");
            model = GenerativeModelFutures.from(generativeAI);
            chatHistory = model.startChat();
        } catch (Exception e) {
            callToast("Failed to initialize AI model: " + e.getMessage());
            e.printStackTrace();
        }

        defaultLayout = findViewById(R.id.defaultLayout);
        chatCard = findViewById(R.id.chatCardView);
        imageCard = findViewById(R.id.imageCardView);
        recipeCard = findViewById(R.id.recipeCardView);

        tvRecipeName = findViewById(R.id.tvRecipeName);
        ivDelete = findViewById(R.id.ivDelete);
        ivProfile = findViewById(R.id.ivProfile);
        etUserMessage = findViewById(R.id.etUserMessage);
        chatsRecyclerView = findViewById(R.id.chatRecyclerView);
        ivSendMessage = findViewById(R.id.sendButton);

        chatsList = new ArrayList<>();
        chatAdapter = new ChatAdapter(chatsList, this);
        chatsRecyclerView.setAdapter(chatAdapter);

        layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        chatsRecyclerView.setLayoutManager(layoutManager);

        defaultLayout.setVisibility(View.VISIBLE);
        chatsRecyclerView.setVisibility(View.GONE);
    }
    public void showChatInterface(){
        if (View.VISIBLE == defaultLayout.getVisibility()){
            defaultLayout.setVisibility(View.GONE);
            chatsRecyclerView.setVisibility(View.VISIBLE);
        }
    }
    private void sendUserMessage(String userMessage) {

        showChatInterface();
        addMessageToChat(userMessage, true, LocalTime.now()); // true for user message
        Content.Builder userContent = new Content.Builder().setRole("user").addText(userMessage);
        Content message = userContent.build();

        ListenableFuture<GenerateContentResponse> response = chatHistory.sendMessage(message);

        Futures.addCallback(response, new FutureCallback<GenerateContentResponse>() {
            @Override
            public void onSuccess(GenerateContentResponse result) {
                String botReply = result.getText();
                runOnUiThread(() -> {
                    if (chatAdapter != null) {
                        chatAdapter.setTypingIndicator(false);
                    }
                    addMessageToChat(botReply, false, LocalTime.now()); // false for bot message
                });
            }

            @Override
            public void onFailure(Throwable t) {
                runOnUiThread(() -> {
                    if (chatAdapter != null) {
                        chatAdapter.setTypingIndicator(false);
                    }
                    addMessageToChat("Error: while fetching your response ", false, LocalTime.now()); // false for bot message
                    t.printStackTrace();
                });
            }
        }, Runnable::run);
    }

    public void addMessageToChat(String message, Boolean sender, LocalTime messageTime) {

        if (chatsList != null && chatAdapter != null) {
            chatsList.add(new Chat(message, sender, messageTime));
            ivDelete.setImageResource(R.drawable.ic_bin_red);
            chatAdapter.notifyItemInserted(chatsList.size() - 1);
            chatsRecyclerView.smoothScrollToPosition(chatsList.size() - 1);
        }
    }

    public void callToast(String message) {
        Toast.makeText(this, " " + message, Toast.LENGTH_SHORT).show();
    }
}