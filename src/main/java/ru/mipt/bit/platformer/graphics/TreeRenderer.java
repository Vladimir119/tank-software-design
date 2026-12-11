package ru.mipt.bit.platformer.graphics;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.math.Rectangle;
import ru.mipt.bit.platformer.model.Tree;

import static ru.mipt.bit.platformer.util.GdxGameUtils.*;

/** Infrastructure: LibGDX drawing of a tree. */
public final class TreeRenderer implements ObjectView {
    private final Tree tree;
    private final TextureRegion image;
    private final Rectangle bounds;
    private final GridPoint2 position = new GridPoint2();
    private final TiledMapTileLayer layer;

    public TreeRenderer(Tree tree, TiledMapTileLayer layer, TextureRegion image) {
        this.tree = tree;
        this.image = image;
        bounds = createBoundingRectangle(image);
        this.layer = layer;
    }

    public void draw(Batch batch) {
        position.set(tree.position().x(), tree.position().y());
        moveRectangleAtTileCenter(layer, bounds, position);
        batch.setColor(1, 1, 1, 1);
        drawTextureRegionUnscaled(batch, image, bounds, 0);
    }

    @Override
    public Rectangle bounds() { return bounds; }
}
