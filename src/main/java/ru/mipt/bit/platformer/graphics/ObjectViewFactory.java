package ru.mipt.bit.platformer.graphics;

import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import ru.mipt.bit.platformer.model.GameObject;

@FunctionalInterface
public interface ObjectViewFactory {
    ObjectView create(GameObject object, TiledMapTileLayer layer);
}
