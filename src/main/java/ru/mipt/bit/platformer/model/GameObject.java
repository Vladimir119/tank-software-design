package ru.mipt.bit.platformer.model;

/** Domain interface: an object participating in the game simulation. */
public interface GameObject {
    Cell position();
    default double timeToTransition() { return Double.POSITIVE_INFINITY; }
    void live(float delta, WorldAccess world);
}
