package com.gymmigo.app.data.remote;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Request model for LLM API calls.
 * Compatible with OpenAI/NVIDIA API format.
 */
public class LlmRequest {

    @SerializedName("model")
    private String model;

    @SerializedName("messages")
    private List<Message> messages;

    @SerializedName("temperature")
    private float temperature;

    @SerializedName("max_tokens")
    private int maxTokens;

    @SerializedName("top_p")
    private float topP;

    public LlmRequest() {
        this.model = "nvidia/llama-3.1-nemotron-70b-instruct";
        this.temperature = 0.7f;
        this.maxTokens = 4096;
        this.topP = 1.0f;
    }

    public static class Message {
        @SerializedName("role")
        private String role;

        @SerializedName("content")
        private String content;

        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }
    }

    // Getters and Setters
    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public List<Message> getMessages() {
        return messages;
    }

    public void setMessages(List<Message> messages) {
        this.messages = messages;
    }

    public float getTemperature() {
        return temperature;
    }

    public void setTemperature(float temperature) {
        this.temperature = temperature;
    }

    public int getMaxTokens() {
        return maxTokens;
    }

    public void setMaxTokens(int maxTokens) {
        this.maxTokens = maxTokens;
    }

    public float getTopP() {
        return topP;
    }

    public void setTopP(float topP) {
        this.topP = topP;
    }
}
