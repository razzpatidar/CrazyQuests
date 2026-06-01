package me.crazyquests.quest;

import org.jspecify.annotations.NonNull;

import java.util.UUID;

public final class ActiveQuest {

    private final UUID ownerId;
    private final Quest quest;
    private long progress;
    private boolean completed;
    private final long startTime;

    public ActiveQuest(UUID ownerId, Quest quest) {
        this.ownerId = ownerId;
        this.quest = quest;
        this.progress = 0;
        this.completed = false;
        this.startTime = System.currentTimeMillis();
    }

    public ActiveQuest(UUID ownerId, @NonNull Quest quest, long progress, long startTime) {
        this.ownerId = ownerId;
        this.quest = quest;
        this.progress = progress;
        this.completed = progress >= quest.objective().required();
        this.startTime = startTime;
    }

    public void increment(long amount) {
        if (completed) return;
        progress = Math.min(progress + amount, quest.objective().required());
        if (progress >= quest.objective().required()) completed = true;
    }

    public double progressPercent() {
        return (double) progress / quest.objective().required() * 100.0;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public Quest getQuest() {
        return quest;
    }

    public long getProgress() {
        return progress;
    }

    public boolean isCompleted() {
        return completed;
    }

    public long getStartTime() {
        return startTime;
    }
}