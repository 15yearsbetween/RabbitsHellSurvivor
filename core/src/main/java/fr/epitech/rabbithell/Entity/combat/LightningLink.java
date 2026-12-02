package fr.epitech.rabbithell.Entity.combat;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import fr.epitech.rabbithell.Entity.enemy.Enemy;
import fr.epitech.rabbithell.Entity.Entity;
import fr.epitech.rabbithell.Entity.LivingEntity;
import fr.epitech.rabbithell.graphics.SpriteSheet;

final class LightningLink {
    private Entity source;
    private Enemy target;
    private final TextureRegion[] frames;
    private final float duration;
    private final float thickness;
    private float age;
    private float startX;
    private float startY;
    private float endX;
    private float endY;

    LightningLink(Entity source, Enemy target, SpriteSheet sheet, float duration, float thickness) {
        this(sheet, duration, thickness);
        this.source = source;
        this.target = target;
        followEndpoints();
    }

    LightningLink(float startX, float startY, float endX, float endY, SpriteSheet sheet,
            float duration, float thickness) {
        this(sheet, duration, thickness);
        this.startX = startX;
        this.startY = startY;
        this.endX = endX;
        this.endY = endY;
    }

    private LightningLink(SpriteSheet sheet, float duration, float thickness) {
        this.duration = duration;
        this.thickness = thickness;
        frames = new TextureRegion[sheet.getRowCount()];
        for (int i = 0; i < frames.length; i++) {
            TextureRegion frame = sheet.getSprite(i, 0);
            Rectangle visible = sheet.getOpaqueBounds(i, 0);
            if (visible.width <= 0 || visible.height <= 0) {
                frames[i] = frame;
            } else {
                int cropX = (int) visible.x;
                int cropY = frame.getRegionHeight() - (int) (visible.y + visible.height);
                frames[i] = new TextureRegion(frame, cropX, cropY,
                        (int) visible.width, (int) visible.height);
            }
        }
    }

    private void followEndpoints() {
        if (source != null) {
            startX = ElectricTargeting.centerX(source);
            startY = ElectricTargeting.centerY(source);
            if (source instanceof LivingEntity living && living.isDead()) {
                source = null;
            }
        }
        if (target != null) {
            endX = ElectricTargeting.centerX(target);
            endY = ElectricTargeting.centerY(target);
            if (target.isDead()) {
                target = null;
            }
        }
    }

    void update(float delta) {
        age += delta;
        followEndpoints();
    }

    boolean isFinished() {
        return age >= duration;
    }

    void draw(Batch batch) {
        if (isFinished()) {
            return;
        }
        followEndpoints();
        int frame = (int) (age / ElectricAttackSettings.LINK_FRAME_DURATION);
        if (frames.length == 2) {
            frame = frame % 2;
        } else {
            frame = Math.min(frame, frames.length - 1);
        }
        float dx = endX - startX;
        float dy = endY - startY;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        batch.draw(frames[frame], startX, startY - thickness / 2f,
                0f, thickness / 2f, distance, thickness, 1f, 1f,
                MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees);
    }

    void drawHitbox(ShapeRenderer renderer) {
        if (!isFinished()) {
            followEndpoints();
            renderer.line(startX, startY, endX, endY);
        }
    }
}
