package me.pan_truskawka045.calculator.server;

import me.pan_truskawka045.calculator.entity.Entity;

import java.util.List;

public record SceneUpdate(List<Integer> removedEntityIds, List<Entity> addedEntities) {
    public static SceneUpdate empty() {
        return new SceneUpdate(List.of(), List.of());
    }

    public boolean isEmpty() {
        return removedEntityIds.isEmpty() && addedEntities.isEmpty();
    }
}
