package me.pan_truskawka045.calculator.entity;

public final class EntityIdAllocator {
    public int next() {
        return EntityTracker.nextEntityId();
    }
}
