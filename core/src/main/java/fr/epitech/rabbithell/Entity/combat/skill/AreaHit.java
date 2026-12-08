package fr.epitech.rabbithell.Entity.combat.skill;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import fr.epitech.rabbithell.Entity.combat.AttackHit;
import fr.epitech.rabbithell.Entity.combat.Trainer;
import fr.epitech.rabbithell.Entity.enemy.Enemy;
import fr.epitech.rabbithell.graphics.SpriteSheet;

/**
 * Generic damaging area: a circle or a rectangle whose center and size can change over time.
 * Used by orbitals, auras, ground zones, whips, waves, shockwaves and random strikes.
 */
public class AreaHit extends AttackHit {
    public enum Shape { CIRCLE, RECTANGLE }

    /** ONCE: each enemy is hit at most once. TICK: each enemy is hit again every tick interval. */
    public enum DamageMode { ONCE, TICK }

    /** Where the area is at a given age (in seconds). */
    public interface Position {
        void at(float age, Vector2 out);
    }

    /** A size (radius, width or height) at a given age. */
    public interface Size {
        float at(float age);
    }

    private final SpriteSheet sheet;
    private final Shape shape;
    private final DamageMode mode;
    private final int damage;
    private final float tick;
    private final float lifetime;
    private final Position position;
    private final Size width;
    private final Size height;
    private final Map<Enemy, Float> nextHit = new HashMap<>();
    private final Vector2 center = new Vector2();
    private final Circle circle = new Circle();
    private final Rectangle rectangle = new Rectangle();

    private float age;
    private float delay;
    private float armTime;
    private float rotation;
    private float pictureScale = 1f;
    private float pictureShiftY;
    private float pictureWidth;
    private float pictureHeight;
    private int loopFrames;
    private float frameTime = 0.1f;
    private Trainer healTarget;
    private float healPerTick;
    private float nextHeal;

    /**
     * @param width  radius for a circle, full width for a rectangle
     * @param height ignored for a circle, full height for a rectangle
     */
    public AreaHit(SpriteSheet sheet, Shape shape, DamageMode mode, int damage, float tick, float lifetime,
            Position position, Size width, Size height) {
        super(0, 0, sheet, 1, lifetime, 0);
        this.sheet = sheet;
        this.shape = shape;
        this.mode = mode;
        this.damage = damage;
        this.tick = tick;
        this.lifetime = lifetime;
        this.position = position;
        this.width = width;
        this.height = height;
        position.at(0, center);
        setPositionX(center.x);
        setPositionY(center.y);
    }

    /** The area only starts hitting (and showing) after this many seconds. */
    public AreaHit delay(float seconds) {
        this.delay = seconds;
        return this;
    }

    /** Rotation of the drawn sprite, in degrees. */
    public AreaHit rotation(float degrees) {
        this.rotation = degrees;
        return this;
    }

    /**
     * Draws the picture {@code scale} times bigger than the area, moved up by {@code shiftY} of its drawn height.
     * Useful when the interesting part of an image (an impact, for instance) does not fill its frame.
     */
    public AreaHit picture(float scale, float shiftY) {
        this.pictureScale = scale;
        this.pictureShiftY = shiftY;
        return this;
    }

    /** Draws the picture with a fixed size (before rotation) instead of the size of the area. */
    public AreaHit pictureSize(float width, float height) {
        this.pictureWidth = width;
        this.pictureHeight = height;
        return this;
    }

    /** The area only starts hurting {@code seconds} after appearing (e.g. when a falling meteor lands). */
    public AreaHit armAfter(float seconds) {
        this.armTime = seconds;
        return this;
    }

    /** Loops over the first {@code frames} frames instead of playing the strip once over the lifetime. */
    public AreaHit loop(int frames, float secondsPerFrame) {
        this.loopFrames = frames;
        this.frameTime = secondsPerFrame;
        return this;
    }

    /** Heals the trainer by {@code amount} every tick while standing inside the area. */
    public AreaHit heals(Trainer trainer, float amount) {
        this.healTarget = trainer;
        this.healPerTick = amount;
        return this;
    }

    @Override
    public void update(float delta) {
        super.update(delta);
        age += delta;
    }

    @Override
    protected void updatePosition(float delta) {
        position.at(age, center);
        setPositionX(center.x);
        setPositionY(center.y);
    }

    @Override
    protected float getEffectSourceX() {
        return center.x;
    }

    @Override
    protected float getEffectSourceY() {
        return center.y;
    }

    @Override
    public void applyDamage(List<Enemy> enemies, int ignoredDamage, int pierce) {
        if (age < delay + armTime || isFinished()) {
            return;
        }
        updateBounds();
        healTrainer();
        int touched = 0;
        for (Enemy enemy : enemies) {
            if (touched >= pierce) {
                break;
            }
            if (enemy.isDead() || !contains(enemy.getHitbox())) {
                continue;
            }
            Float next = nextHit.get(enemy);
            if (next != null && (mode == DamageMode.ONCE || age < next)) {
                continue;
            }
            nextHit.put(enemy, age + tick);
            enemy.takeDamage(damage);
            onEnemyHit(enemy);
            touched++;
        }
    }

    @Override
    public void applyDamage(List<Enemy> enemies, int damage, int pierce, float delta) {
        applyDamage(enemies, damage, pierce);
    }

    private void healTrainer() {
        if (healTarget == null || age < nextHeal) {
            return;
        }
        nextHeal = age + tick;
        float trainerX = healTarget.getPositionX() + (float) healTarget.getSize() / 2f;
        float trainerY = healTarget.getPositionY() + (float) healTarget.getSize() / 2f;
        boolean inside = shape == Shape.CIRCLE ? circle.contains(trainerX, trainerY)
                : rectangle.contains(trainerX, trainerY);
        if (inside) {
            healTarget.heal(healPerTick);
        }
    }

    private void updateBounds() {
        if (shape == Shape.CIRCLE) {
            circle.set(center.x, center.y, Math.max(0.1f, width.at(age)));
        } else {
            float w = width.at(age);
            float h = height.at(age);
            rectangle.set(center.x - w / 2f, center.y - h / 2f, w, h);
        }
    }

    private boolean contains(Rectangle hitbox) {
        return shape == Shape.CIRCLE ? Intersector.overlaps(circle, hitbox) : rectangle.overlaps(hitbox);
    }

    @Override
    public void draw(Batch batch) {
        if (age < delay) {
            return;
        }
        int frameCount = sheet.getRowCount();
        int frame;
        if (loopFrames > 0) {
            frame = (int) (age / frameTime) % Math.min(loopFrames, frameCount);
        } else {
            float progress = (age - delay) / Math.max(0.001f, lifetime - delay);
            frame = Math.min(frameCount - 1, (int) (progress * frameCount));
        }
        TextureRegion region = sheet.getSprite(frame, 0);
        float w;
        float h;
        if (shape == Shape.CIRCLE) {
            w = h = 2f * width.at(age);
        } else {
            w = width.at(age);
            h = height.at(age);
        }
        if (pictureWidth > 0) {
            w = pictureWidth;
            h = pictureHeight;
        }
        w *= pictureScale;
        h *= pictureScale;
        float y = center.y + pictureShiftY * h;
        Color previous = applyTint(batch);
        batch.draw(region, center.x - w / 2f, y - h / 2f, w / 2f, h / 2f, w, h, 1f, 1f, rotation);
        restoreTint(batch, previous);
    }
}
