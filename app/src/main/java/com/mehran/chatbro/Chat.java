package com.mehran.chatbro;

import java.sql.Time;
import java.time.LocalTime;

public class Chat {

    private String chatText;
    private Boolean isUser;
    private LocalTime messageTime;

    public Chat() {
    }

    public Chat(String chatText, Boolean isUser, LocalTime messageTime) {
        this.chatText = chatText;
        this.isUser = isUser;
        this.messageTime = messageTime;
    }

    public String getChatText() {
        return chatText;
    }

    public void setChatText(String chatText) {
        this.chatText = chatText;
    }

    public Boolean getUser() {
        return isUser;
    }

    public void setUser(Boolean user) {
        isUser = user;
    }

    public LocalTime getMessageTime() {
        return messageTime;
    }

    public void setMessageTime(LocalTime messageTime) {
        this.messageTime = messageTime;
    }
}
