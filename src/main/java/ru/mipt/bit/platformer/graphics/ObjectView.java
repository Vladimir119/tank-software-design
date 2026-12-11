package ru.mipt.bit.platformer.graphics;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;

/** Infrastructure: common drawing contract with the current rendered bounds. */
public interface ObjectView {
    void draw(Batch batch);
    Rectangle bounds();
    default float healthFraction() { return -1; }
}
