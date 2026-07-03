package me.pan_truskawka045.calculator.server;

import me.pan_truskawka045.calculator.entity.Entity;

import java.util.*;

final class SceneUpdateQueue {
    private final List<Integer> pendingRemovedEntityIds = new ArrayList<>();
    private final List<Entity> pendingAddedEntities = new ArrayList<>();

    public void queue(List<Integer> removedIds, List<Integer> addedIds, Collection<Entity> trackedEntities) {
        if (!removedIds.isEmpty()) {
            pendingRemovedEntityIds.addAll(removedIds);
        }
        if (!addedIds.isEmpty()) {
            Set<Integer> addedIdSet = new HashSet<>(addedIds);
            trackedEntities.stream()
                    .filter(entity -> addedIdSet.contains(entity.entityId()))
                    .forEach(pendingAddedEntities::add);
        }
    }

    public SceneUpdate drain() {
        SceneUpdate update = new SceneUpdate(List.copyOf(pendingRemovedEntityIds), List.copyOf(pendingAddedEntities));
        pendingRemovedEntityIds.clear();
        pendingAddedEntities.clear();
        return update;
    }
}
