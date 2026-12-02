package fr.epitech.rabbithell.Entity.combat;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import java.util.ArrayList;
import java.util.List;

import fr.epitech.rabbithell.Entity.enemy.Enemy;
import fr.epitech.rabbithell.graphics.SpriteSheet;

public class ProjectileHit extends AttackHit {
    private static final int FLIGHT_FRAME_COUNT = 3;
    private static final int IMPACT_FRAME_COUNT = 3;
    private static final float FRAME_DURATION = 0.1f;

    private final SpriteSheet spriteSheet;
    private final float velocityX;
    private final float velocityY;
    private final float rotation;
    private float age;
    private boolean impacting;
    private float impactAge;
    private final Polygon collisionBounds = new Polygon(new float[8]);
    private final Polygon targetBounds = new Polygon(new float[8]);
    private final float[] targetVertices = new float[8];
    private final float[] localVertices = new float[8];
    private final ArrayList<Enemy> hitEnemies = new ArrayList<>();

    public ProjectileHit(float centerX, float centerY, SpriteSheet spriteSheet, double size,
            float directionX, float directionY, float speed, float lifetime) {
        super(centerX, centerY, spriteSheet, size, lifetime, 0);
        this.spriteSheet = spriteSheet;
        Vector2 direction = new Vector2(directionX, directionY).nor();
        this.velocityX = direction.x * speed;
        this.velocityY = direction.y * speed;
        this.rotation = direction.angleDeg();
    }

    @Override
    public void update(float delta) {
        if (impacting) {
            impactAge += delta;
            return;
        }
        age += delta;
        super.update(delta);
    }

    @Override
    protected void updatePosition(float delta) {
        if (impacting) {
            return;
        }
        setPositionX(getPositionX() + velocityX * delta);
        setPositionY(getPositionY() + velocityY * delta);
    }

    
    @Override
    protected float getRotation() {
        return rotation;
    }

    @Override
    public void draw(Batch batch) {
        int frameIndex;
        if (impacting) {
            int impactFrame = (int) (impactAge / FRAME_DURATION);
            impactFrame = Math.min(impactFrame, IMPACT_FRAME_COUNT - 1);
            frameIndex = FLIGHT_FRAME_COUNT + impactFrame;
        } else {
            frameIndex = (int) (age / FRAME_DURATION) % FLIGHT_FRAME_COUNT;
        }
        TextureRegion frame = spriteSheet.getSprite(frameIndex, 0);
        float width = (float) getSize();
        float height = width * frame.getRegionHeight() / frame.getRegionWidth();
        batch.draw(frame, getPositionX() - width / 2f, getPositionY() - height / 2f,
                width / 2f, height / 2f, width, height, 1f, 1f, getRotation());
    }

    @Override
    public void applyDamage(List<Enemy> enemies, int damage, int pierce) {
        if (impacting || isFinished()) {
            return;
        }
        if (hitEnemies.size() >= pierce) {
            startImpact();
            return;
        }

        int frameIndex = (int) (age / FRAME_DURATION) % FLIGHT_FRAME_COUNT;
        TextureRegion frame = spriteSheet.getSprite(frameIndex, 0);
        float halfDiagonal = (float) (getSize() * 0.5 * Math.hypot(1, (double) frame.getRegionHeight() / frame.getRegionWidth()));
        Polygon projectile = null;
        Rectangle projectileBounds = null;
        for (Enemy enemy : enemies) {
            if (enemy.isDead() || hasHitEnemy(enemy)) {
                continue;
            }
            Rectangle target = enemy.getHitbox();
            if (target.x > getPositionX() + halfDiagonal || target.x + target.width < getPositionX() - halfDiagonal
                    || target.y > getPositionY() + halfDiagonal || target.y + target.height < getPositionY() - halfDiagonal) {
                continue;
            }
            if (projectile == null) {
                projectile = getCollisionBounds();
                projectileBounds = projectile.getBoundingRectangle();
            }
            if (!touches(target, projectile, projectileBounds)) {
                continue;
            }

            enemy.takeDamage(damage);
            hitEnemies.add(enemy);
            onEnemyHit(enemy, enemies);
            if (hitEnemies.size() >= pierce) {
                startImpact();
                return;
            }
        }
    }

    protected void onEnemyHit(Enemy enemy, List<Enemy> enemies) {
    }

    protected boolean hasHitEnemy(Enemy enemy) {
        return hitEnemies.contains(enemy);
    }

    private void startImpact() {
        impacting = true;
        impactAge = 0f;
    }

    @Override
    public boolean isFinished() {
        if (impacting) {
            return impactAge >= IMPACT_FRAME_COUNT * FRAME_DURATION;
        }
        return super.isFinished();
    }

    private Polygon getCollisionBounds() {
        int frameIndex = (int) (age / FRAME_DURATION) % FLIGHT_FRAME_COUNT;
        TextureRegion frame = spriteSheet.getSprite(frameIndex, 0);
        Rectangle pixels = spriteSheet.getOpaqueBounds(frameIndex, 0);
        float scale = (float) getSize() / frame.getRegionWidth();
        float x = (pixels.x - frame.getRegionWidth() / 2f) * scale;
        float y = (pixels.y - frame.getRegionHeight() / 2f) * scale;
        float right = x + pixels.width * scale;
        float top = y + pixels.height * scale;
        localVertices[0] = x;
        localVertices[1] = y;
        localVertices[2] = right;
        localVertices[3] = y;
        localVertices[4] = right;
        localVertices[5] = top;
        localVertices[6] = x;
        localVertices[7] = top;
        collisionBounds.setVertices(localVertices);
        collisionBounds.setPosition(getPositionX(), getPositionY());
        collisionBounds.setRotation(rotation);
        return collisionBounds;
    }

    @Override
    public void drawHitbox(ShapeRenderer renderer) {
        if (!impacting && !isFinished()) {
            renderer.polygon(getCollisionBounds().getTransformedVertices());
        }
    }

    private boolean touches(Rectangle target, Polygon projectile, Rectangle bounds) {
        if (!bounds.overlaps(target)) {
            return false;
        }
        float x = target.x;
        float y = target.y;
        float width = target.width;
        float height = target.height;
        targetVertices[0] = x;
        targetVertices[1] = y;
        targetVertices[2] = x + width;
        targetVertices[3] = y;
        targetVertices[4] = x + width;
        targetVertices[5] = y + height;
        targetVertices[6] = x;
        targetVertices[7] = y + height;
        targetBounds.setVertices(targetVertices);
        return bounds.width > 0 && bounds.height > 0
                && Intersector.overlapConvexPolygons(projectile, targetBounds);
    }
}
