package ru.mipt.bit.platformer.graphics;

import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Rectangle;
import ru.mipt.bit.platformer.model.Bullet;

/** Infrastructure: LibGDX drawing of a projectile. */
public final class BulletRenderer implements ObjectView {
    private final Bullet bullet;
    private final TextureRegion image;
    private final TiledMapTileLayer layer;
    private final Rectangle bounds = new Rectangle(0, 0, 14, 14);

    public BulletRenderer(Bullet bullet, TiledMapTileLayer layer, TextureRegion image) {
        this.bullet = bullet;
        this.layer = layer;
        this.image = image;
    }

    @Override
    public void draw(Batch batch) {
        float x = (bullet.position().x() + 0.5f + bullet.direction().dx() * bullet.progress()) * layer.getTileWidth();
        float y = (bullet.position().y() + 0.5f + bullet.direction().dy() * bullet.progress()) * layer.getTileHeight();
        bounds.setCenter(x, y);
        batch.setColor(1, 0.85f, 0.1f, 1);
        batch.draw(image, bounds.x, bounds.y, bounds.width, bounds.height);
    }

    @Override
    public Rectangle bounds() { return bounds; }
}
