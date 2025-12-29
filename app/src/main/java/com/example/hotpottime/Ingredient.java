package com.example.hotpottime;

import java.util.UUID;

public class Ingredient {
    private String id;          // 唯一ID，用于标记定时器
    private String name;
    private String emoji;
    private int totalSeconds;   // 总时间
    private int originalIndex;  // 原始在菜单里的位置（用于归位）

    // 动态状态
    private boolean isCooking = false;
    private boolean isReady = false;
    private long currentSecondsLeft = 0;

    public Ingredient(String name, String emoji, int seconds) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.emoji = emoji;
        this.totalSeconds = seconds;
    }

    // Getters and Setters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmoji() { return emoji; }
    public int getTotalSeconds() { return totalSeconds; }

    public int getOriginalIndex() { return originalIndex; }
    public void setOriginalIndex(int originalIndex) { this.originalIndex = originalIndex; }

    public boolean isCooking() { return isCooking; }
    public void setCooking(boolean cooking) { isCooking = cooking; }

    public boolean isReady() { return isReady; }
    public void setReady(boolean ready) { isReady = ready; }

    public long getCurrentSecondsLeft() { return currentSecondsLeft; }
    public void setCurrentSecondsLeft(long currentSecondsLeft) { this.currentSecondsLeft = currentSecondsLeft; }
}