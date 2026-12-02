package fr.epitech.rabbithell.Entity.combat;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import fr.epitech.rabbithell.Entity.enemy.Enemy;
import fr.epitech.rabbithell.graphics.SpriteSheet;

final class ElectricBallHit extends ProjectileHit {
    private final Set<Enemy> secondaryTargets = new HashSet<>();
    private final Projectile attack;
    private final float linkRange;

    ElectricBallHit(float centerX, float centerY, SpriteSheet sheet, double size, float directionX, float directionY,
            float speed, float lifetime, float linkRange, Projectile attack) {
        super(centerX, centerY, sheet, size, directionX, directionY, speed, lifetime);
        this.linkRange = linkRange;
        this.attack = attack;
    }

    @Override
    protected void onEnemyHit(Enemy source, List<Enemy> enemies) {
        for (Enemy target : enemies) {
            if (target == source || target.isDead()) {
                continue;
            }
            if (hasHitEnemy(target) || secondaryTargets.contains(target)) {
                continue;
            }
            if (!ElectricTargeting.inRange(source, target, linkRange)) {
                continue;
            }
            secondaryTargets.add(target);
            attack.createSecondaryLink(source, target);
        }
    }
}
