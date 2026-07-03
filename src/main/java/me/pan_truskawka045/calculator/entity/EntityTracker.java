package me.pan_truskawka045.calculator.entity;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public final class EntityTracker {
    private static final AtomicInteger NEXT_ENTITY_ID = new AtomicInteger(1);

    private final Map<Integer, Entity> entities = new LinkedHashMap<>();

    public static int nextEntityId() {
        return NEXT_ENTITY_ID.getAndIncrement();
    }

    public void add(Entity entity) {
        Entity previous = entities.get(entity.entityId());
        if (previous == entity) {
            return;
        }
        if (previous != null) {
            throw new IllegalArgumentException("Entity ID already tracked locally: " + entity.entityId());
        }
        entities.put(entity.entityId(), entity);
    }

    public List<Entity> replaceSurface(Collection<? extends Entity> newSurfaceEntities, Collection<Integer> previousSurfaceIds) {
        List<Entity> removed = new ArrayList<>();
        for (Integer id : previousSurfaceIds) {
            Entity entity = entities.remove(id);
            if (entity != null) {
                removed.add(entity);
            }
        }
        newSurfaceEntities.forEach(this::add);
        return removed;
    }

    public Entity remove(int entityId) {
        return entities.remove(entityId);
    }

    public Collection<Entity> entities() {
        return List.copyOf(entities.values());
    }
}
