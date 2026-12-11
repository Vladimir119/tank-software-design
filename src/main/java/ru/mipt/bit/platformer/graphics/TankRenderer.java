package ru.mipt.bit.platformer.graphics;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Rectangle;
import ru.mipt.bit.platformer.model.Tank;
import ru.mipt.bit.platformer.util.TileMovement;

import static ru.mipt.bit.platformer.util.GdxGameUtils.*;

/** Infrastructure: LibGDX drawing of a tank. */
public final class TankRenderer implements ObjectView {
    private final Tank tank;
    private final boolean player;
    private final TextureRegion image;
    private final Rectangle bounds;
    private final GridPoint2 from = new GridPoint2();
    private final GridPoint2 to = new GridPoint2();
    private final TileMovement movement;

    public TankRenderer(Tank tank, TiledMapTileLayer layer, TextureRegion image, boolean player, Interpolation interpolation) {
        this.tank = tank;
        this.player = player;
        this.image = image;
        bounds = createBoundingRectangle(image);
        movement = new TileMovement(layer, interpolation);
    }

    public void draw(Batch batch) {
        from.set(tank.position().x(), tank.position().y());
        to.set(tank.destination().x(), tank.destination().y());
        movement.moveRectangleBetweenTileCenters(bounds, from, to, tank.progress());
        if (player) batch.setColor(1, 1, 1, 1);
        else batch.setColor(1, 0.55f, 0.55f, 1);
        drawTextureRegionUnscaled(batch, image, bounds, tank.direction().rotation());
    }

    @Override
    public Rectangle bounds() { return bounds; }

    @Override
    public float healthFraction() { return (float) tank.health() / tank.maxHealth(); }
}
