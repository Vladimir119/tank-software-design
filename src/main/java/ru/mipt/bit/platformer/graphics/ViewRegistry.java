package ru.mipt.bit.platformer.graphics;

import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import ru.mipt.bit.platformer.model.GameObject;
import java.util.*;
import java.util.function.BiFunction;

/** Infrastructure: maps object types to factories supplied by the composition root. */
public final class ViewRegistry implements ObjectViewFactory {
    private final Map<Class<?>, ObjectViewFactory> factories = new HashMap<>();

    public <T extends GameObject> void register(Class<T> type, BiFunction<T, TiledMapTileLayer, ObjectView> factory) {
        Objects.requireNonNull(factory);
        factories.put(type, (object, layer) -> factory.apply(type.cast(object), layer));
    }

    @Override
    public ObjectView create(GameObject object, TiledMapTileLayer layer) {
        ObjectViewFactory factory = factories.get(object.getClass());
        if (factory == null) throw new IllegalArgumentException("No view for " + object.getClass().getName());
        return Objects.requireNonNull(factory.create(object, layer));
    }
}
