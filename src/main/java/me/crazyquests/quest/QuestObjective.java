package me.crazyquests.quest;

public record QuestObjective(QuestType type, String target, long required) {

    public boolean matches(String candidate) {
        return target.equalsIgnoreCase("ANY") || target.equalsIgnoreCase(candidate);
    }
}