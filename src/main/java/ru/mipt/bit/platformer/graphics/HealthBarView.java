package ru.mipt.bit.platformer.graphics;

import ru.mipt.bit.platformer.application.port.GameView;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import ru.mipt.bit.platformer.model.*;

/** Infrastructure output adapter: decorates GameView with health bars. */
public final class HealthBarView implements GameView {
    private final GameView base;
    private final SceneObjects scene;
    private final HealthDisplay display;
    private final Camera camera;
    private final ShapeRenderer shapes = new ShapeRenderer();

    public HealthBarView(GameView base, SceneObjects scene, HealthDisplay display,
                         Camera camera) {
        this.base = base;
        this.scene = scene;
        this.display = display;
        this.camera = camera;
    }

    @Override
    public void draw() {
        base.draw();
        if (!display.visible()) return;
        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (ObjectView view : scene.views()) {
            if (view.healthFraction() < 0) continue;
            Rectangle bar = barBounds(view);
            shapes.setColor(0.2f, 0.1f, 0.1f, 1);
            shapes.rect(bar.x, bar.y, bar.width, bar.height);
            shapes.setColor(0.2f, 0.9f, 0.2f, 1);
            shapes.rect(bar.x, bar.y, bar.width * view.healthFraction(), bar.height);
        }
        shapes.end();
    }

    public static Rectangle barBounds(ObjectView view) {
        Rectangle bounds = view.bounds();
        return new Rectangle(bounds.x, bounds.y + bounds.height + 6, bounds.width, 8);
    }

    @Override
    public void close() {
        shapes.dispose();
        base.close();
    }
}
