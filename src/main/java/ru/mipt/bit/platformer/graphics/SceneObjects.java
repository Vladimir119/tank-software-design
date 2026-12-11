package ru.mipt.bit.platformer.graphics;

import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import ru.mipt.bit.platformer.model.*;
import java.util.*;

/** Infrastructure output adapter: maintains the graphical scene from world events. */
public final class SceneObjects implements WorldListener {
    private final Map<GameObject, ObjectView> views = new LinkedHashMap<>();
    private final ObjectViewFactory factory;
    private final TiledMapTileLayer layer;

    public SceneObjects(ObjectViewFactory factory, TiledMapTileLayer layer) {
        this.factory = Objects.requireNonNull(factory);
        this.layer = layer;
    }

    @Override
    public void added(GameObject object) { views.computeIfAbsent(object, key -> factory.create(key, layer)); }

    @Override
    public void removed(GameObject object) { views.remove(object); }

    public List<GameObject> objects() { return List.copyOf(views.keySet()); }
    public List<ObjectView> views() { return List.copyOf(views.values()); }
}
