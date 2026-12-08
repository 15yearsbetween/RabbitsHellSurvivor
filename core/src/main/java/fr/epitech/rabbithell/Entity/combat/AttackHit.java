package fr.epitech.rabbithell.Entity.combat;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import fr.epitech.rabbithell.Entity.enemy.Enemy;
import fr.epitech.rabbithell.Entity.Entity;
import fr.epitech.rabbithell.graphics.SpriteSheet;

public abstract class AttackHit extends Entity {
    private final SpriteSheet spriteSheet;
    private final float totalLifetime;
    private float remainingLifetime;
    private int currentFrame;
    private final int hitFrame;
    private boolean hasStruck = false;
    private boolean striking = false;
    private boolean onGround;
    private AttackEffect effect = AttackEffect.NONE;
    private float effectPower;
    private Color tint;

    protected AttackHit(float positionX, float positionY, SpriteSheet spriteSheet, double size, float lifetime,
            int hitFrame) {
        super(positionX, positionY, size);
        this.spriteSheet = spriteSheet;
        this.totalLifetime = lifetime;
        this.remainingLifetime = lifetime;
        this.currentFrame = 0;
        this.hitFrame = hitFrame;
    }

    protected boolean touches(Entity other) {
        float drawWidth = (float) getSize();
        float drawHeight = getDrawnHeight();

        float rectangleWidth = isVertical() ? drawHeight : drawWidth;
        float rectangleHeight = isVertical() ? drawWidth : drawHeight;

        float centerX = getPositionX() + (drawWidth / 2);
        float centerY = getPositionY() + (drawWidth / 2);
        float left = centerX - (rectangleWidth / 2);
        float bottom = centerY - (rectangleHeight / 2);

        if (other instanceof Enemy enemy) {
            return enemy.overlapsHitbox(left, bottom, rectangleWidth, rectangleHeight);
        }

        return left < other.getPositionX() + other.getSize()
                && left + rectangleWidth > other.getPositionX()
                && bottom < other.getPositionY() + other.getSize()
                && bottom + rectangleHeight > other.getPositionY();
    }

    public void applyDamage(List<Enemy> enemies, int damage, int pierce) {
        if (!striking) {
            return;
        }

        int hitCount = 0;
        for (Enemy enemy : enemies) {
            if (touches(enemy)) {
                enemy.takeDamage(damage);
                onEnemyHit(enemy);
                System.out.println(enemy.getName() + " hit, HP left: " + enemy.getHp_act());
                hitCount++;
                if (hitCount >= pierce) {
                    break;
                }
            }
        }
    }

    public void applyDamage(List<Enemy> enemies, int damage, int pierce, float delta) {
        applyDamage(enemies, damage, pierce);
    }

    /** Secondary effect (burn, slow, stun, knockback) applied to every enemy this hit touches. */
    /** Ground hits (zones, puddles...) are drawn under the enemies and companions. */
    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public void setEffect(AttackEffect effect, float power) {
        this.effect = effect == null ? AttackEffect.NONE : effect;
        this.effectPower = power;
    }

    /** Colour multiplied with the sprite when drawing (null = original colours). */
    public void setTint(Color tint) {
        this.tint = tint;
    }

    /** Called by subclasses right after damaging an enemy. */
    protected void onEnemyHit(Enemy enemy) {
        effect.apply(enemy, effectPower, getEffectSourceX(), getEffectSourceY());
    }

    /** Point the effects come from (used by knockback). */
    protected float getEffectSourceX() {
        return getPositionX() + (float) getSize() / 2f;
    }

    protected float getEffectSourceY() {
        return getPositionY() + (float) getSize() / 2f;
    }

    /** Applies the tint to the batch and returns the previous colour, to give back to restoreTint. */
    protected Color applyTint(Batch batch) {
        if (tint == null) {
            return null;
        }
        Color previous = batch.getColor().cpy();
        batch.setColor(tint);
        return previous;
    }

    protected void restoreTint(Batch batch, Color previous) {
        if (previous != null) {
            batch.setColor(previous);
        }
    }

    public void update(float delta) {
        remainingLifetime -= delta;
        updateFrame();
        updatePosition(delta);
    }

    protected abstract void updatePosition(float delta);

    protected float getRotation() {
        return 0f;
    }

    public boolean isFinished() {
        return remainingLifetime <= 0;
    }

    public boolean isStriking() {
        return this.striking;
    }

    public void drawHitbox(ShapeRenderer renderer) {
    }

    private boolean isVertical() {
        return Math.abs(getRotation()) % 180 == 90;
    }

    private float getDrawnHeight() {
        TextureRegion frame = spriteSheet.getSprite(currentFrame, 0);
        float width = (float) getSize();
        return width * frame.getRegionHeight() / frame.getRegionWidth();
    }

    public void draw(Batch batch) {
        TextureRegion frame = spriteSheet.getSprite(currentFrame, 0);
        float width = (float) getSize();
        float height = getDrawnHeight();
        float drawY = getPositionY() + (width - height) / 2;
        Color previous = applyTint(batch);
        batch.draw(frame, getPositionX(), drawY, width / 2, height / 2, width, height, 1f, 1f, getRotation());
        restoreTint(batch, previous);
    }

    private void updateFrame() {
        int frameCount = spriteSheet.getRowCount();
        float age = totalLifetime - remainingLifetime;
        float progression = age / totalLifetime;
        int frame = (int) (progression * frameCount);
        currentFrame = Math.min(frame, frameCount - 1);
        striking = (!hasStruck && currentFrame >= hitFrame);
        if (striking) {
            hasStruck = true;
        }
    }
}
