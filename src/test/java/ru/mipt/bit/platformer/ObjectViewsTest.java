package ru.mipt.bit.platformer;

import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.*;
import org.junit.jupiter.api.Test;
import ru.mipt.bit.platformer.graphics.*;
import ru.mipt.bit.platformer.model.*;
import java.lang.reflect.Proxy;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ObjectViewsTest {
    private record Marker(Cell position) implements GameObject {
        public void live(float delta, WorldAccess world) { }
    }

    @Test void newObjectTypeUsesRegisteredViewAndObserverLifecycle() {
        ViewRegistry registry = new ViewRegistry();
        List<Marker> drawn = new ArrayList<>();
        List<ObjectView> created = new ArrayList<>();
        registry.register(Marker.class, (marker, layer) -> {
            ObjectView view = new ObjectView() {
                public void draw(Batch batch) { drawn.add(marker); }
                public Rectangle bounds() { return new Rectangle(); }
            };
            created.add(view);
            return view;
        });
        SceneObjects scene = new SceneObjects(registry, null);
        GameWorld world = new GameWorld(new Field(4, 4, List.of()), List.of());
        Marker first = new Marker(new Cell(0, 0));
        world.add(first);
        world.subscribe(scene);
        world.subscribe(scene);
        Marker second = new Marker(new Cell(1, 0));
        world.add(second);
        scene.views().forEach(view -> view.draw(null));
        assertEquals(List.of(first, second), drawn);
        assertEquals(2, created.size());
        world.remove(first);
        assertEquals(List.of(created.get(1)), scene.views());
        assertThrows(UnsupportedOperationException.class, () -> scene.views().clear());
        assertThrows(IllegalArgumentException.class,
                () -> registry.create(new Tree(new Cell(2, 0)), null));
    }

    @Test void healthBarFollowsActualRenderedBoundsForDifferentInterpolations() {
        TiledMapTileLayer layer = new TiledMapTileLayer(4, 4, 128, 128);
        Tank tank = new Tank(new Cell(0, 0), 0.4f);
        tank.move(Direction.RIGHT, cell -> true);
        tank.update(0.1f);
        TextureRegion image = new TextureRegion() {
            public int getRegionWidth() { return 80; }
            public int getRegionHeight() { return 60; }
        };
        List<Float> drawnX = new ArrayList<>();
        Batch batch = (Batch) Proxy.newProxyInstance(Batch.class.getClassLoader(), new Class<?>[] {Batch.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("draw")) drawnX.add((Float) args[1]);
                    return null;
                });
        for (Interpolation interpolation : List.of(Interpolation.linear, Interpolation.smooth)) {
            ObjectView view = new TankRenderer(tank, layer, image, true, interpolation);
            view.draw(batch);
            Rectangle bounds = view.bounds();
            Rectangle bar = HealthBarView.barBounds(view);
            assertEquals(drawnX.get(drawnX.size() - 1), bounds.x);
            assertEquals(bounds.x, bar.x);
            assertEquals(bounds.y + bounds.height + 6, bar.y);
            assertEquals(bounds.width, bar.width);
            assertEquals(tank.health() / 100f, view.healthFraction());
            tank.damage(10);
        }
        assertNotEquals(drawnX.get(0), drawnX.get(1));
    }
}
