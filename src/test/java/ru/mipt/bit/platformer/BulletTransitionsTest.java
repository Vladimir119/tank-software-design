package ru.mipt.bit.platformer;

import org.junit.jupiter.api.Test;
import ru.mipt.bit.platformer.model.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class BulletTransitionsTest {
    private final Tank owner = new Tank(new Cell(9, 9), 0.4f);

    private Bullet bullet(int x, int y, Direction direction, float duration) {
        return new Bullet(new Cell(x, y), direction, owner, 25, duration);
    }

    private GameWorld world(Bullet... bullets) {
        GameWorld world = new GameWorld(new Field(10, 10, List.of()), List.of(owner));
        for (Bullet bullet : bullets) world.add(bullet);
        return world;
    }

    @Test void fastPerpendicularBulletsMeetInCommonCellRegardlessOfInsertionOrder() {
        for (boolean reverse : List.of(false, true)) {
            Bullet horizontal = bullet(0, 1, Direction.RIGHT, 0.005f);
            Bullet vertical = bullet(1, 0, Direction.UP, 0.005f);
            GameWorld world = reverse ? world(vertical, horizontal) : world(horizontal, vertical);
            world.live(0.02f);
            assertFalse(world.contains(horizontal));
            assertFalse(world.contains(vertical));
        }
    }

    @Test void adjacentOppositeBulletsCannotSwapCells() {
        Bullet left = bullet(1, 1, Direction.RIGHT, 0.005f);
        Bullet right = bullet(2, 1, Direction.LEFT, 0.005f);
        GameWorld world = world(left, right);
        world.live(0.02f);
        assertEquals(List.of(owner), world.objects());
    }

    @Test void allThreeBulletsAreRemovedAtOneTransition() {
        Bullet left = bullet(0, 1, Direction.RIGHT, 0.005f);
        Bullet right = bullet(2, 1, Direction.LEFT, 0.005f);
        Bullet below = bullet(1, 0, Direction.UP, 0.005f);
        GameWorld world = world(left, right, below);
        List<GameObject> removed = new ArrayList<>();
        world.subscribe(new WorldListener() {
            public void added(GameObject object) { }
            public void removed(GameObject object) { removed.add(object); }
        });
        world.live(0.02f);
        assertEquals(Set.of(left, right, below), new HashSet<>(removed));
        assertEquals(3, removed.size());
        assertEquals(List.of(owner), world.objects());
    }

    @Test void differentSpeedsStillMeetAtSharedEventTime() {
        Bullet horizontal = bullet(0, 1, Direction.RIGHT, 0.005f);
        Bullet vertical = bullet(2, 0, Direction.UP, 0.01f);
        GameWorld world = world(horizontal, vertical);
        world.live(0.02f);
        assertEquals(List.of(owner), world.objects());
    }

    @Test void crossingSameCellAtDifferentTimesDoesNotCountAsCollision() {
        Bullet horizontal = bullet(0, 1, Direction.RIGHT, 0.005f);
        Bullet vertical = bullet(2, 0, Direction.UP, 0.02f);
        GameWorld world = world(horizontal, vertical);
        world.live(0.021f);
        assertTrue(world.contains(horizontal));
        assertTrue(world.contains(vertical));
        assertEquals(new Cell(4, 1), horizontal.position());
        assertEquals(new Cell(2, 1), vertical.position());
    }

    @Test void frameSplittingAndPartialProgressPreserveCollisions() {
        for (boolean split : List.of(false, true)) {
            Bullet horizontal = bullet(0, 1, Direction.RIGHT, 0.005f);
            GameWorld world = world(horizontal);
            world.live(0.003f);
            Bullet vertical = bullet(1, 0, Direction.UP, 0.005f);
            world.add(vertical);
            if (split) for (int i = 0; i < 20; i++) world.live(0.001f);
            else world.live(0.02f);
            assertEquals(List.of(owner), world.objects());
        }
    }

    @Test void clocksKeepPartialProgressBetweenFrames() {
        Bullet bullet = bullet(0, 0, Direction.RIGHT, 0.005f);
        GameWorld world = world(bullet);
        world.live(0.002f);
        assertEquals(new Cell(0, 0), bullet.position());
        assertEquals(0.4f, bullet.progress(), 0.00001f);
        world.live(0.004f);
        assertEquals(new Cell(1, 0), bullet.position());
        assertEquals(0.2f, bullet.progress(), 0.00001f);
    }
}
