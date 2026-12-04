package fr.epitech.rabbithell.Entity.combat.skill;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

import fr.epitech.rabbithell.Entity.combat.AttackHit;
import fr.epitech.rabbithell.Entity.combat.Trainer;
import fr.epitech.rabbithell.Entity.enemy.Enemy;
import fr.epitech.rabbithell.graphics.SpriteSheet;

/** Generic projectile: flies straight, homes on its target, or goes out and comes back (boomerang). */
public class MovingHit extends AttackHit {
    public enum Motion { STRAIGHT, HOMING, BOOMERANG }

    private static final float HOMING_TURN_RATE = 5f;
    private static final float HOMING_SEARCH_RANGE = 450f;
    private static final float CATCH_DISTANCE = 18f;

    private final SpriteSheet sheet;
    private final Motion motion;
    private final int damage;
    private final int pierce;
    private final float size;
    private final float speed;
    private final float outDistance;
    private final List<Enemy> enemies;
    private final Trainer trainer;
    private final Vector2 velocity = new Vector2();
    private final Vector2 desired = new Vector2();
    private final Circle bounds = new Circle();
    private final Set<Enemy> alreadyHit = new HashSet<>();

    private Enemy target;
    private float age;
    private float travelled;
    private boolean returning;
    private boolean done;
    private boolean endHandled;
    private boolean spin;
    private int loopFrames;
    private Runnable onEnd;

    public MovingHit(SpriteSheet sheet, Motion motion, int damage, int pierce, float size, float speed, float lifetime,
            float startX, float startY, float directionX, float directionY, float outDistance,
            Enemy target, List<Enemy> enemies, Trainer trainer) {
        super(startX, startY, sheet, size, lifetime, 0);
        this.sheet = sheet;
        this.motion = motion;
        this.damage = damage;
        this.pierce = pierce;
        this.size = size;
        this.speed = speed;
        this.outDistance = outDistance;
        this.target = target;
        this.enemies = enemies;
        this.trainer = trainer;
        this.velocity.set(directionX, directionY).nor().scl(speed);
        if (velocity.isZero()) {
            velocity.set(speed, 0);
        }
        this.loopFrames = Math.min(3, sheet.getRowCount());
    }

    /** Spins on itself instead of pointing where it flies (leaves, blades). */
    public MovingHit spinning() {
        this.spin = true;
        return this;
    }

    /** Number of frames looped while flying (3 for the classic projectile strips). */
    public MovingHit loop(int frames) {
        this.loopFrames = Math.max(1, Math.min(frames, sheet.getRowCount()));
        return this;
    }

    /** Called once when the projectile disappears (e.g. to leave a puddle). */
    public MovingHit onEnd(Runnable action) {
        this.onEnd = action;
        return this;
    }

    @Override
    public void update(float delta) {
        if (!done) {
            age += delta;
            super.update(delta);
        }
        if (isFinished() && !endHandled) {
            endHandled = true;
            if (onEnd != null) {
                onEnd.run();
            }
        }
    }

    @Override
    public boolean isFinished() {
        return done || super.isFinished();
    }

    @Override
    protected void updatePosition(float delta) {
        if (motion == Motion.HOMING) {
            steerToTarget(delta);
        } else if (motion == Motion.BOOMERANG) {
            travelled += speed * delta;
            if (!returning && travelled >= outDistance) {
                returning = true;
                alreadyHit.clear();
            }
            if (returning) {
                float trainerX = trainer.getPositionX() + (float) trainer.getSize() / 2f;
                float trainerY = trainer.getPositionY() + (float) trainer.getSize() / 2f;
                desired.set(trainerX - getPositionX(), trainerY - getPositionY());
                if (desired.len() < CATCH_DISTANCE) {
                    done = true;
                    return;
                }
                velocity.set(desired).nor().scl(speed);
            }
        }
        setPositionX(getPositionX() + velocity.x * delta);
        setPositionY(getPositionY() + velocity.y * delta);
    }

    private void steerToTarget(float delta) {
        if (target == null || target.isDead()) {
            target = nearestEnemy();
        }
        if (target == null) {
            return;
        }
        desired.set(target.getPositionX() + (float) target.getSize() / 2f - getPositionX(),
                target.getPositionY() + (float) target.getSize() / 2f - getPositionY());
        float wanted = desired.angleRad();
        float current = velocity.angleRad();
        float difference = (float) Math.atan2(Math.sin(wanted - current), Math.cos(wanted - current));
        float turn = MathUtils.clamp(difference, -HOMING_TURN_RATE * delta, HOMING_TURN_RATE * delta);
        velocity.setAngleRad(current + turn);
    }

    private Enemy nearestEnemy() {
        Enemy best = null;
        float bestDistance = HOMING_SEARCH_RANGE * HOMING_SEARCH_RANGE;
        for (Enemy enemy : enemies) {
            if (enemy.isDead() || alreadyHit.contains(enemy)) {
                continue;
            }
            float dx = enemy.getPositionX() - getPositionX();
            float dy = enemy.getPositionY() - getPositionY();
            float distance = dx * dx + dy * dy;
            if (distance < bestDistance) {
                bestDistance = distance;
                best = enemy;
            }
        }
        return best;
    }

    @Override
    public void applyDamage(List<Enemy> enemyList, int ignoredDamage, int ignoredPierce) {
        if (isFinished()) {
            return;
        }
        bounds.set(getPositionX(), getPositionY(), size * 0.4f);
        for (Enemy enemy : enemyList) {
            if (enemy.isDead() || alreadyHit.contains(enemy) || !Intersector.overlaps(bounds, enemy.getHitbox())) {
                continue;
            }
            enemy.takeDamage(damage);
            onEnemyHit(enemy);
            alreadyHit.add(enemy);
            if (motion != Motion.BOOMERANG && alreadyHit.size() >= pierce) {
                done = true;
                return;
            }
        }
    }

    @Override
    public void applyDamage(List<Enemy> enemyList, int damage, int pierce, float delta) {
        applyDamage(enemyList, damage, pierce);
    }

    @Override
    protected float getEffectSourceX() {
        return getPositionX() - velocity.x * 0.1f;
    }

    @Override
    protected float getEffectSourceY() {
        return getPositionY() - velocity.y * 0.1f;
    }

    @Override
    protected float getRotation() {
        return spin ? age * 720f : velocity.angleDeg();
    }

    @Override
    public void draw(Batch batch) {
        if (isFinished()) {
            return;
        }
        TextureRegion region = sheet.getSprite((int) (age / 0.1f) % loopFrames, 0);
        float width = size;
        float height = size * region.getRegionHeight() / region.getRegionWidth();
        Color previous = applyTint(batch);
        batch.draw(region, getPositionX() - width / 2f, getPositionY() - height / 2f, width / 2f, height / 2f,
                width, height, 1f, 1f, getRotation());
        restoreTint(batch, previous);
    }
}
