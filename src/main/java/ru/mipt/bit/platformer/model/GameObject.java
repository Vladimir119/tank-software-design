package ru.mipt.bit.platformer.model;

public interface GameObject {
    Cell position();
    default double timeToTransition() { return Double.POSITIVE_INFINITY; }
    void live(float delta, GameWorld world);
}
