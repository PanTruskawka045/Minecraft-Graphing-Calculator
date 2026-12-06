package me.pan_truskawka045.calculator.network.scene;

import lombok.RequiredArgsConstructor;
import me.pan_truskawka045.calculator.entity.Entity;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RequiredArgsConstructor
public final class PlayerSceneTracker {
    private final int playerEntityId;
    private final Set<Integer> visibleEntityIds = new HashSet<>();

    public PlayerSceneTracker() {
        this(Integer.MIN_VALUE);
    }

    public List<Entity> untracked(Collection<? extends Entity> entities) {
        return entities.stream()
                .filter(entity -> entity.entityId() != playerEntityId)
                .filter(entity -> !visibleEntityIds.contains(entity.entityId()))
                .map(Entity.class::cast)
                .toList();
    }

    public List<Integer> visibleRemoved(Collection<Integer> entityIds) {
        return entityIds.stream()
                .filter(entityId -> entityId != playerEntityId)
                .filter(visibleEntityIds::contains)
                .toList();
    }

    public void markSpawned(Collection<? extends Entity> entities) {
        for (Entity entity : entities) {
            if (entity.entityId() != playerEntityId) {
                visibleEntityIds.add(entity.entityId());
            }
        }
    }

    public void markRemoved(Collection<Integer> entityIds) {
        visibleEntityIds.removeAll(entityIds);
    }

    public int visibleCount() {
        return visibleEntityIds.size();
    }

    public void clear() {
        visibleEntityIds.clear();
    }
}
