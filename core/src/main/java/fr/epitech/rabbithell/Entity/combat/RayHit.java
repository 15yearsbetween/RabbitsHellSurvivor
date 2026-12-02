package fr.epitech.rabbithell.Entity.combat;

import java.util.function.DoubleSupplier;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import fr.epitech.rabbithell.Entity.enemy.Enemy;
import fr.epitech.rabbithell.graphics.SpriteSheet;

public class RayHit extends AttackHit {
    private final Trainer trainer;
    private final SpriteSheet spriteSheet;
    private final float length;
    private final float thickness;
    private final DoubleSupplier lifetime;
    private final float rotation;
    private final boolean continuousDamage;
    private final Polygon collisionBounds = new Polygon(new float[8]);
    private final Polygon targetBounds = new Polygon(new float[8]);
    private final float[] collisionVertices = new float[8];
    private final float[] targetVertices = new float[8];
    private final ArrayList<Enemy> touchingEnemies = new ArrayList<>();
    private float lastDelta;
    private float damageElapsed;
    private boolean damageApplied;

    private float age;
    private float frameAge;
    private int currentFrame;
    private boolean frameDrawn;
    private boolean finished;

    public RayHit(Trainer trainer, SpriteSheet spriteSheet,
            double length, float thickness, float lifetime) {
        this(trainer, spriteSheet, length, thickness, () -> lifetime);
    }

    public RayHit(Trainer trainer, SpriteSheet spriteSheet,
            double length, float thickness, DoubleSupplier lifetime) {
        this(trainer, spriteSheet, length, thickness, lifetime, true);
    }

    public RayHit(Trainer trainer, SpriteSheet spriteSheet,
            double length, float thickness, DoubleSupplier lifetime, boolean continuousDamage) {
        super(trainer.getPositionX(), trainer.getPositionY(), spriteSheet,
                length, (float) lifetime.getAsDouble(), 0);
        this.trainer = trainer;
        this.spriteSheet = spriteSheet;
        this.length = (float) length;
        this.thickness = thickness;
        this.lifetime = lifetime;
        this.continuousDamage = continuousDamage;
        this.rotation = MathUtils.random(7) * 45f;
        followTrainer();
    }

    @Override
    public void update(float delta) {
        if (finished) {
            return;
        }
        lastDelta = delta;
        damageApplied = false;
        age += delta;
        frameAge += delta;
        updatePosition(delta);

        float duration = (float) lifetime.getAsDouble();
        float frameDuration = Math.min(0.1f, duration / 6f);

        if (!frameDrawn || frameAge < frameDuration) {
            return;
        }

        if (currentFrame == 5) {
            finished = age >= duration;
            return;
        }

        if (currentFrame == 3) {
            float endingStart = duration - 2f * frameDuration;
            if (age >= endingStart) {
                currentFrame = 4;
            } else {
                currentFrame = 2;
            }
        } else {
            currentFrame++;
        }
        frameAge -= frameDuration;
        frameDrawn = false;
    }

    @Override
    public boolean isFinished() {
        return finished;
    }

    @Override
    protected void updatePosition(float delta) {
        followTrainer();
    }

    private void followTrainer() {
        setPositionX(trainer.getPositionX() + (float) trainer.getSize() / 2f);
        setPositionY(trainer.getPositionY() + (float) trainer.getSize() / 2f);
    }

    @Override
    protected float getRotation() {
        return rotation;
    }

    @Override
    public void draw(Batch batch) {
        // The lightning link has only two frames instead of the six-phase ray sheet.
        int frameIndex = getFrameIndex();
        TextureRegion frame = spriteSheet.getSprite(frameIndex, 0);
        batch.draw(
                frame,
                getPositionX(),
                getPositionY() - thickness / 2f,
                0f,
                thickness / 2f,
                length,
                thickness,
                1f,
                1f,
                getRotation());
        frameDrawn = true;
    }

    @Override
    public void applyDamage(List<Enemy> enemies, int damage, int pierce) {
        applyDamage(enemies, damage, pierce, lastDelta);
    }

    @Override
    public void applyDamage(List<Enemy> enemies, int damage, int pierce, float delta) {
        if (!continuousDamage || finished || damageApplied) {
            return;
        }
        if (delta <= 0 || !Float.isFinite(delta)) {
            return;
        }
        damageApplied = true;
        float activeDelta = getActiveDamageTime(delta);
        damageElapsed += activeDelta;
        if (activeDelta <= 0 || pierce <= 0 || !updateCollisionBounds()) {
            return;
        }

        touchingEnemies.clear();
        for (Enemy enemy : enemies) {
            if (enemy.isDead() || touchingEnemies.contains(enemy)) {
                continue;
            }
            if (!overlaps(enemy.getHitbox())) {
                continue;
            }
            touchingEnemies.add(enemy);
        }
        touchingEnemies.sort(Comparator.comparingDouble(this::distanceFromStartSquared));
        int targetCount = Math.min(pierce, touchingEnemies.size());
        for (int i = 0; i < targetCount; i++) {
            touchingEnemies.get(i).takeDamage(damage, activeDelta);
        }
    }

    private float getActiveDamageTime(float delta) {
        float duration = (float) lifetime.getAsDouble();
        float frameStart = Math.max(0f, age - lastDelta);
        float remainingDamageTime = duration - damageElapsed;
        float remainingFrameTime = duration - frameStart;

        float activeTime = Math.min(remainingDamageTime, remainingFrameTime);
        activeTime = Math.max(0f, activeTime);
        return Math.min(delta, activeTime);
    }

    private int getFrameIndex() {
        if (spriteSheet.getRowCount() == 2) {
            return currentFrame % 2;
        }
        return currentFrame;
    }

    private double distanceFromStartSquared(Enemy enemy) {
        Rectangle bounds = enemy.getHitbox();
        float closestX = MathUtils.clamp(getPositionX(), bounds.x, bounds.x + bounds.width);
        float closestY = MathUtils.clamp(getPositionY(), bounds.y, bounds.y + bounds.height);
        float distanceX = closestX - getPositionX();
        float distanceY = closestY - getPositionY();
        return distanceX * distanceX + distanceY * distanceY;
    }

    private boolean updateCollisionBounds() {
        int frameIndex = getFrameIndex();
        TextureRegion frame = spriteSheet.getSprite(frameIndex, 0);
        Rectangle pixels = spriteSheet.getOpaqueBounds(frameIndex, 0);
        if (pixels.width <= 0 || pixels.height <= 0) {
            return false;
        }
        float scaleX = length / frame.getRegionWidth();
        float scaleY = thickness / frame.getRegionHeight();
        float x = pixels.x * scaleX;
        float y = pixels.y * scaleY - thickness / 2f;
        float right = x + pixels.width * scaleX;
        float top = y + pixels.height * scaleY;
        collisionVertices[0] = x;
        collisionVertices[1] = y;
        collisionVertices[2] = right;
        collisionVertices[3] = y;
        collisionVertices[4] = right;
        collisionVertices[5] = top;
        collisionVertices[6] = x;
        collisionVertices[7] = top;
        collisionBounds.setVertices(collisionVertices);
        collisionBounds.setPosition(getPositionX(), getPositionY());
        collisionBounds.setRotation(rotation);
        return true;
    }

    private boolean overlaps(Rectangle bounds) {
        targetVertices[0] = bounds.x;
        targetVertices[1] = bounds.y;
        targetVertices[2] = bounds.x + bounds.width;
        targetVertices[3] = bounds.y;
        targetVertices[4] = bounds.x + bounds.width;
        targetVertices[5] = bounds.y + bounds.height;
        targetVertices[6] = bounds.x;
        targetVertices[7] = bounds.y + bounds.height;
        targetBounds.setVertices(targetVertices);
        return Intersector.overlapConvexPolygons(collisionBounds, targetBounds);
    }

    @Override
    public void drawHitbox(ShapeRenderer renderer) {
        if (continuousDamage && !finished && age < lifetime.getAsDouble() && updateCollisionBounds()) {
            renderer.polygon(collisionBounds.getTransformedVertices());
        }
    }
}
