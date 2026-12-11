package ru.mipt.bit.platformer.model;

import java.util.*;

/** Domain service: implements WorldAccess and publishes object changes. */
public final class GameWorld implements WorldAccess {
    private final Field field;
    private final List<GameObject> objects = new ArrayList<>();
    private final List<WorldListener> listeners = new ArrayList<>();

    public GameWorld(Field field, List<Tank> tanks) {
        this.field = Objects.requireNonNull(field);
        for (Tree tree : field.trees()) add(tree);
        for (Tank tank : tanks) add(tank);
    }

    public void subscribe(WorldListener listener) {
        Objects.requireNonNull(listener);
        if (listeners.contains(listener)) return;
        listeners.add(listener);
        for (GameObject object : List.copyOf(objects)) listener.added(object);
    }

    public void unsubscribe(WorldListener listener) { listeners.remove(listener); }

    public void add(GameObject object) {
        Objects.requireNonNull(object);
        if (objects.contains(object)) return;
        if (object instanceof Tank tank && (!tank.alive() || !canEnter(tank.position()))) {
            throw new IllegalArgumentException("Tank must start in a free cell");
        }
        objects.add(object);
        for (WorldListener listener : List.copyOf(listeners)) listener.added(object);
        if (object instanceof Bullet bullet) collide(bullet);
    }

    public void remove(GameObject object) {
        if (!objects.remove(object)) return;
        for (WorldListener listener : List.copyOf(listeners)) listener.removed(object);
    }

    public boolean contains(GameObject object) { return objects.contains(object); }
    public List<GameObject> objects() { return List.copyOf(objects); }

    @Override
    public boolean canEnter(Cell cell) {
        if (!field.contains(cell)) return false;
        return objects.stream().noneMatch(object ->
                object instanceof Tree && object.position().equals(cell)
                || object instanceof Tank tank && tank.alive()
                && (tank.position().equals(cell) || tank.destination().equals(cell)));
    }

    public boolean collide(Bullet bullet) {
        resolveCollisions(Map.of());
        return !contains(bullet);
    }

    private void resolveCollisions(Map<Bullet, Cell> previous) {
        List<Bullet> bullets = objects.stream().filter(Bullet.class::isInstance).map(Bullet.class::cast).toList();
        Set<GameObject> removed = new LinkedHashSet<>();
        Map<Tank, Integer> damage = new LinkedHashMap<>();
        for (Bullet bullet : bullets) {
            if (!field.contains(bullet.position())) removed.add(bullet);
            for (GameObject other : objects) {
                if (other == bullet.owner() || other instanceof Bullet) continue;
                boolean hit = other.position().equals(bullet.position());
                if (other instanceof Tank tank) hit |= tank.destination().equals(bullet.position());
                if (!hit) continue;
                removed.add(bullet);
                if (other instanceof Tank tank) damage.merge(tank, bullet.damage(), Integer::sum);
            }
        }
        for (int i = 0; i < bullets.size(); i++) {
            Bullet first = bullets.get(i);
            for (int j = i + 1; j < bullets.size(); j++) {
                Bullet second = bullets.get(j);
                boolean sameCell = first.position().equals(second.position());
                boolean swapped = previous.containsKey(first) && previous.containsKey(second)
                        && first.position().equals(previous.get(second))
                        && second.position().equals(previous.get(first));
                if (sameCell || swapped) {
                    removed.add(first);
                    removed.add(second);
                }
            }
        }
        damage.forEach((tank, amount) -> {
            tank.damage(amount);
            if (!tank.alive()) removed.add(tank);
        });
        removed.forEach(this::remove);
    }

    public void live(float delta) {
        if (!Float.isFinite(delta) || delta < 0) throw new IllegalArgumentException("Invalid delta");
        double remaining = delta;
        do {
            for (GameObject object : List.copyOf(objects)) {
                if (object instanceof Tank tank && !tank.alive()) remove(tank);
            }
            resolveCollisions(Map.of());
            double step = remaining;
            for (GameObject object : objects) step = Math.min(step, object.timeToTransition());
            List<Bullet> due = new ArrayList<>();
            Map<Bullet, Cell> previous = new LinkedHashMap<>();
            for (GameObject object : objects) {
                if (object instanceof Bullet bullet) {
                    previous.put(bullet, bullet.position());
                    if (bullet.timeToTransition() <= step) due.add(bullet);
                }
            }
            for (GameObject object : List.copyOf(objects)) {
                if (!contains(object)) continue;
                if (object instanceof Bullet bullet) bullet.advance(step);
                else object.live((float) step, this);
            }
            for (Bullet bullet : due) if (contains(bullet)) bullet.transition();
            resolveCollisions(previous);
            remaining -= step;
        } while (remaining > 0);
    }
}
