package ru.mipt.bit.platformer.graphics;

import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import ru.mipt.bit.platformer.model.GameObject;

/** Infrastructure: creates a graphical component for a game object. */
@FunctionalInterface
public interface ObjectViewFactory {
    ObjectView create(GameObject object, TiledMapTileLayer layer);
}
