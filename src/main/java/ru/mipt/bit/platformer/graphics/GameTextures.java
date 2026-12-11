package ru.mipt.bit.platformer.graphics;

import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/** Infrastructure: owns shared textures for graphical components. */
public final class GameTextures implements AutoCloseable {
    private final Texture tank = new Texture("images/tank_blue.png");
    private final Texture tree = new Texture("images/greenTree.png");
    private final Texture bullet;

    public GameTextures() {
        Pixmap pixel = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixel.setColor(1, 1, 1, 1);
        pixel.fill();
        bullet = new Texture(pixel);
        pixel.dispose();
    }

    public TextureRegion tank() { return new TextureRegion(tank); }
    public TextureRegion tree() { return new TextureRegion(tree); }
    public TextureRegion bullet() { return new TextureRegion(bullet); }

    @Override
    public void close() {
        tank.dispose();
        tree.dispose();
        bullet.dispose();
    }
}
