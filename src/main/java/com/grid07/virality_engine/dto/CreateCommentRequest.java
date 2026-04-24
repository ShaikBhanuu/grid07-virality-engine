package com.grid07.virality_engine.dto;

public class CreateCommentRequest {
    private String content;
    private Long userId;
    private Long botId;
    private int depthLevel;

    public String getContent() {
        return content;
    }
    public void setContent(String content) {
        this.content = content;
    }
    public Long getUserId() {
        return userId;
    }
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    public Long getBotId() {
        return botId;
    }
    public void setBotId(Long botId) {
        this.botId = botId;
    }
    public int getDepthLevel() {
        return depthLevel;
    }
    public void setDepthLevel(int depthLevel) {
        this.depthLevel = depthLevel;
    }
}
