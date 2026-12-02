package fr.epitech.rabbithell.Entity.combat;

import java.util.ArrayList;
import java.util.List;
import com.badlogic.gdx.math.Rectangle;

import fr.epitech.rabbithell.Entity.enemy.Enemy;
import fr.epitech.rabbithell.Entity.Entity;

final class ElectricTargeting {
    private ElectricTargeting() {}

    static float centerX(Entity entity) {
        if (entity instanceof Enemy enemy) {
            Rectangle hitbox = enemy.getHitbox();
            return hitbox.x + hitbox.width / 2f;
        }
        return entity.getPositionX() + (float) entity.getSize() / 2f;
    }

    static float centerY(Entity entity) {
        if (entity instanceof Enemy enemy) {
            Rectangle hitbox = enemy.getHitbox();
            return hitbox.y + hitbox.height / 2f;
        }
        return entity.getPositionY() + (float) entity.getSize() / 2f;
    }

    static boolean inRange(Entity source, Enemy target, float range) {
        if (range < 0) {
            return false;
        }
        return distanceSquared(source, target) <= range * range;
    }

    private static float distanceSquared(Entity source, Enemy target) {
        float dx = centerX(source) - centerX(target);
        float dy = centerY(source) - centerY(target);
        return dx * dx + dy * dy;
    }

    static List<Enemy> chain(Entity start, List<Enemy> enemies, float firstRange,
            float bounceRange, int maxBounces) {
        List<Enemy> targets = new ArrayList<>();
        Entity source = start;
        float range = firstRange;
        for (int hop = 0; hop <= Math.max(0, maxBounces); hop++) {
            Enemy nearest = null;
            float nearestDistance = Float.POSITIVE_INFINITY;
            for (Enemy candidate : enemies) {
                if (candidate.isDead() || targets.contains(candidate)) {
                    continue;
                }
                if (!inRange(source, candidate, range)) {
                    continue;
                }
                float distance = distanceSquared(source, candidate);
                if (distance < nearestDistance) {
                    nearest = candidate;
                    nearestDistance = distance;
                }
            }
            if (nearest == null) {
                break;
            }
            targets.add(nearest);
            source = nearest;
            range = bounceRange;
        }
        return targets;
    }
}
