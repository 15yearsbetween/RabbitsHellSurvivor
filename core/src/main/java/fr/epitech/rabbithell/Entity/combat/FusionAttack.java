package fr.epitech.rabbithell.Entity.combat;

import static fr.epitech.rabbithell.Entity.combat.FusionType.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import fr.epitech.rabbithell.Entity.combat.keyword.Keyword;
import fr.epitech.rabbithell.Entity.enemy.Enemy;
import fr.epitech.rabbithell.Entity.Entity;
import fr.epitech.rabbithell.graphics.SpriteSheet;

public final class FusionAttack {
    private static final float GEYSER_INTERVAL = 0.5f;
    private static final float MAX_STEP = 1f / 60f;
    private static final float[] VINE_LENGTHS = { 33, 128, 140, 140, 140, 128 };
    private static final float WAVE_CORE_HALF_WIDTH = 42f;

    private final FusionType kind;
    private final Trainer trainer;
    private final SpriteSheet sprites;
    private final SpriteSheet lightning;
    private final List<Geyser> geysers = new ArrayList<>();
    private final List<Vector2> marks = new ArrayList<>();
    private final List<LightningLink> arcs = new ArrayList<>();
    private final Set<Enemy> frontHits = new HashSet<>();
    private final Set<Enemy> arcHits = new HashSet<>();
    private final Map<Enemy, Float> vineHits = new HashMap<>();
    private final Map<Enemy, Burn> burns = new HashMap<>();
    private final Rectangle expanded = new Rectangle();
    private final Vector2 vineRoot = new Vector2();
    private final Vector2 vineBend = new Vector2();
    private final Vector2 vineTip = new Vector2();
    private boolean active;
    private float age;
    private float cooldown;
    private float ringTime;
    private float waveX;
    private float width;
    private float height;

    FusionAttack(FusionType kind, Trainer trainer) {
        this.kind = kind;
        this.trainer = trainer;
        sprites = SpriteSheet.verticalStrip(kind.sprite, FRAME_COUNT);
        lightning = kind == WAVE || kind == RING || kind == STORM
                ? SpriteSheet.verticalStrip(RayType.ARC_ELECTRIQUE.getImagePath(), RayType.ARC_ELECTRIQUE.getFrameCount())
                : null;
    }

    public void update(List<Enemy> enemies, float delta, float viewWidth, float viewHeight) {
        width = viewWidth;
        height = viewHeight;
        for (float remaining = delta; remaining > 0; ) {
            float step = Math.min(remaining, MAX_STEP);
            tick(enemies, step);
            remaining -= step;
        }
    }

    private void tick(List<Enemy> enemies, float step) {
        arcs.removeIf(arc -> {
            arc.update(step);
            return arc.isFinished();
        });
        burns.entrySet().removeIf(entry -> entry.getKey().isDead() || entry.getValue().tick(entry.getKey(), step));
        vineHits.keySet().removeIf(Enemy::isDead);
        if (kind == STORM || kind == STEAM) {
            tickGeysers(enemies, step);
            return;
        }

        cooldown = Math.max(0, cooldown - step);

        if (kind == RING) {
            ringTime = (ringTime + step) % (FRAME_COUNT * kind.frameTime);
            if (cooldown == 0) {
                List<Enemy> targets = nearby(enemies, centerX(), centerY(), RING_RANGE);
                for (Enemy enemy : targets.subList(0, Math.min(RING_TARGETS, targets.size()))) {
                    dischargeFromRing(enemy);
                    cooldown = kind.cooldown;
                }
            }
            return;
        }

        if (!active && cooldown == 0) {
            start(enemies);
        }
        if (!active) {
            return;
        }
        float previous = age;
        age += step;

        switch (kind) {
            case STORM, STEAM -> throw new IllegalStateException(kind.name());
            case WAVE -> updateWave(enemies);
            case LOTUS -> updateLotus(enemies, previous);
            case VINE -> updateVine(enemies);
            default -> throw new IllegalStateException(kind.name());
        }

        if (age >= duration()) {
            active = false;
            marks.clear();
            frontHits.clear();
            arcHits.clear();
            vineHits.clear();
        }
    }

    private void start(List<Enemy> enemies) {
        List<Enemy> targets = nearby(enemies, centerX(), centerY(), TARGET_RANGE);
        if (targets.isEmpty()) {
            return;
        }

        if (kind == LOTUS) {
            Rectangle bounds = targets.get(0).getHitbox();
            marks.add(new Vector2(x(bounds), y(bounds)));
        }
        waveX = centerX() - width / 2f - WAVE_MARGIN;
        age = 0;
        active = true;
        cooldown = kind.cooldown;
    }

    private void tickGeysers(List<Enemy> enemies, float step) {
        float previous = age;
        age += step;

        float start = age + cooldown - step;
        cooldown -= step;
        if (cooldown <= 0) {
            List<Enemy> targets = nearby(enemies, centerX(), centerY(), TARGET_RANGE);
            if (!targets.isEmpty()) {
                Enemy target = targets.get(0);
                for (Enemy candidate : targets) {
                    if (geysers.stream().noneMatch(geyser -> geyser.target() == candidate)) {
                        target = candidate;
                        break;
                    }
                }
                Rectangle bounds = target.getHitbox();
                geysers.add(new Geyser(target, new Vector2(x(bounds), y(bounds)), start));
                cooldown += GEYSER_INTERVAL;
            } else {
                cooldown = 0;
            }
        }

        for (Geyser geyser : geysers) {
            Vector2 point = geyser.point();
            float impactTime = geyser.start() + WARNING;
            if (crossed(previous, impactTime)) {
                if (kind == STORM) {
                    arcs.add(new LightningLink(point.x, point.y + BOLT_HEIGHT, point.x, point.y,
                            lightning, kind.frameTime, ARC_THICKNESS));
                    hitMark(enemies, point, BOLT_RADIUS, BOLT_DEPTH, LIGHTNING_DAMAGE);
                } else {
                    hitMark(enemies, point, STEAM_RADIUS, BLAST_DEPTH, STEAM_DAMAGE);
                }
            }
            if (kind == STORM && crossed(previous, impactTime + kind.frameTime)) {
                hitMark(enemies, point, STORM_RADIUS, BLAST_DEPTH, EXPLOSION_DAMAGE);
            }
        }
        geysers.removeIf(geyser -> age - geyser.start() >= geyserDuration());
    }

    private void hitMark(List<Enemy> enemies, Vector2 point, float radius, float depth, int damage) {
        for (Enemy enemy : enemies) {
            if (!enemy.isDead() && touchesGround(enemy, point, radius, depth)) {
                enemy.takeDamage(damage);
                if (kind == STEAM && !enemy.isDead()) {
                    burns.put(enemy, new Burn());
                }
            }
        }
    }

    private void updateWave(List<Enemy> enemies) {
        float previousX = waveX;
        waveX = centerX() - width / 2f - WAVE_MARGIN + age * WAVE_SPEED;
        float halfCore = WAVE_CORE_HALF_WIDTH * waveScale();
        float left = Math.min(previousX, waveX) - halfCore;
        float right = Math.max(previousX, waveX) + halfCore;
        float bottom = centerY() - height / 2f;
        for (Enemy enemy : enemies) {
            if (!enemy.isDead() && enemy.overlapsHitbox(left, bottom, right - left, height) && frontHits.add(enemy)) {
                enemy.takeDamage(WAVE_DAMAGE);
                Rectangle bounds = enemy.getHitbox();
                for (Enemy neighbor : nearby(enemies, x(bounds), y(bounds), WAVE_ARC_RANGE)) {
                    if (neighbor != enemy && arcHits.add(neighbor)) {
                        discharge(enemy, neighbor, WAVE_ARC_DAMAGE);
                        break;
                    }
                }
            }
        }
    }

    private void updateLotus(List<Enemy> enemies, float previous) {
        Vector2 point = marks.get(0);
        float closeTime = LOTUS_WARNING + LOTUS_PULL_TIME + 2 * kind.frameTime;
        float pullStep = Math.min(age, LOTUS_WARNING + LOTUS_PULL_TIME) - Math.max(previous, LOTUS_WARNING);
        for (Enemy enemy : enemies) {
            if (enemy.isDead()) {
                continue;
            }
            if (pullStep > 0 && touchesGround(enemy, point, LOTUS_PULL_RADIUS, GROUND_DEPTH)) {
                Rectangle bounds = enemy.getHitbox();
                float dx = point.x - x(bounds);
                float dy = point.y - y(bounds);
                float distance = Vector2.len(dx, dy);
                if (distance > 0) {
                    float speed = LOTUS_PULL_SPEED * (enemy.isBoss() ? BOSS_PULL_RATIO : 1f);
                    float fraction = Math.min(1f, speed * pullStep / distance);
                    enemy.setPositionX(enemy.getPositionX() + dx * fraction);
                    enemy.setPositionY(enemy.getPositionY() + dy * fraction);
                }
            }
            if (crossed(previous, closeTime) && touchesGround(enemy, point, LOTUS_CAPTURE_RADIUS, GROUND_DEPTH)) {
                int damage = enemy.isBoss()
                        ? Math.min(BOSS_DAMAGE_CAP, Math.round(enemy.getHp() * BOSS_DAMAGE_RATIO))
                        : (int) Math.ceil(enemy.getHp_act());
                enemy.takeDamage(damage);
            }
        }
    }

    private void updateVine(List<Enemy> enemies) {
        float angle = vineAngle();
        float length = VINE_LENGTHS[frame()];
        vineRoot.set(centerX(), feetY());
        vineBend.set(length * 0.58f, 4f).rotateDeg(angle).add(vineRoot);
        vineTip.set(length, -3f).rotateDeg(angle).add(vineRoot);
        for (Enemy enemy : enemies) {
            if (enemy.isDead() || age < vineHits.getOrDefault(enemy, 0f)) {
                continue;
            }
            Rectangle bounds = enemy.getHitbox();
            expanded.set(bounds.x - VINE_THICKNESS / 2f, bounds.y - VINE_THICKNESS / 2f,
                    bounds.width + VINE_THICKNESS, bounds.height + VINE_THICKNESS);
            if (Intersector.intersectSegmentRectangle(vineRoot, vineBend, expanded)
                    || Intersector.intersectSegmentRectangle(vineBend, vineTip, expanded)) {
                enemy.takeDamage(VINE_DAMAGE);
                vineHits.put(enemy, age + VINE_HIT_INTERVAL);
            }
        }
    }

    private void dischargeFromRing(Enemy enemy) {
        Rectangle bounds = enemy.getHitbox();
        float dx = x(bounds) - centerX();
        float dy = y(bounds) - feetY();
        float distance = Vector2.len(dx, dy / GROUND_DEPTH);
        float fraction = distance == 0 ? 0 : Math.min(1f, RING_RADIUS / distance);
        arcs.add(new LightningLink(centerX() + dx * fraction, feetY() + dy * fraction,
                x(bounds), y(bounds), lightning, ARC_DURATION, ARC_THICKNESS));
        enemy.takeDamage(RING_DAMAGE);
    }

    private void discharge(Entity source, Enemy target, int damage) {
        arcs.add(new LightningLink(source, target, lightning, ARC_DURATION, ARC_THICKNESS));
        target.takeDamage(damage);
    }

    private List<Enemy> nearby(List<Enemy> enemies, float x, float y, float radius) {
        List<Enemy> targets = new ArrayList<>();
        for (Enemy enemy : enemies) {
            if (!enemy.isDead() && distanceSquared(enemy, x, y) <= radius * radius) {
                targets.add(enemy);
            }
        }
        targets.sort(Comparator.comparingDouble(enemy -> distanceSquared(enemy, x, y)));
        return targets;
    }

    private static float distanceSquared(Enemy enemy, float x, float y) {
        Rectangle bounds = enemy.getHitbox();
        return Vector2.dst2(x, y, x(bounds), y(bounds));
    }

    private static boolean touchesGround(Enemy enemy, Vector2 point, float radius, float depth) {
        Rectangle bounds = enemy.getHitbox();
        float dx = MathUtils.clamp(point.x, bounds.x, bounds.x + bounds.width) - point.x;
        float dy = (MathUtils.clamp(point.y, bounds.y, bounds.y + bounds.height) - point.y) / depth;
        return dx * dx + dy * dy <= radius * radius;
    }

    private static float x(Rectangle bounds) {
        return bounds.x + bounds.width / 2f;
    }

    private static float y(Rectangle bounds) {
        return bounds.y + bounds.height / 2f;
    }

    private float centerX() {
        return trainer.getPositionX() + (float) trainer.getSize() / 2f;
    }

    private float centerY() {
        return trainer.getPositionY() + (float) trainer.getSize() / 2f;
    }

    private float feetY() {
        return trainer.getPositionY() + (float) trainer.getSize() * 0.20f;
    }

    private boolean crossed(float previous, float time) {
        return previous < time && age >= time;
    }

    private float duration() {
        return switch (kind) {
            case LOTUS -> LOTUS_WARNING + LOTUS_PULL_TIME + 3 * kind.frameTime;
            case VINE -> VINE_DURATION;
            case WAVE -> (width + 2 * WAVE_MARGIN) / WAVE_SPEED;
            default -> 0;
        };
    }

    private float geyserDuration() {
        return WARNING + (FRAME_COUNT - 2) * kind.frameTime;
    }

    private int frame() {
        return switch (kind) {
            case STORM, STEAM -> throw new IllegalStateException(kind.name());
            case LOTUS -> age < LOTUS_WARNING ? 0
                    : age < LOTUS_WARNING + LOTUS_PULL_TIME ? 1 + (int) ((age - LOTUS_WARNING) / kind.frameTime) % 2
                    : Math.min(5, 3 + (int) ((age - LOTUS_WARNING - LOTUS_PULL_TIME) / kind.frameTime));
            case VINE -> age < kind.frameTime ? 0 : age >= VINE_DURATION - kind.frameTime ? 5
                    : 1 + (int) ((age - kind.frameTime) / kind.frameTime) % 4;
            case WAVE -> age < 2 * kind.frameTime ? (int) (age / kind.frameTime)
                    : age >= duration() - kind.frameTime ? 5 : 2 + (int) (age / kind.frameTime) % 3;
            case RING -> (int) (ringTime / kind.frameTime) % FRAME_COUNT;
        };
    }

    public void drawGround(Batch batch) {
        if (kind == RING) {
            drawFrame(batch, centerX(), feetY(), kind.scale, 0);
        }
        if (kind == STORM || kind == STEAM) {
            drawGeysers(batch, true);
        }
        if (active) {
            switch (kind) {
                case LOTUS -> {
                    Vector2 point = marks.get(0);
                    drawFrame(batch, point.x, point.y, kind.scale, 0);
                }
                default -> { }
            }
        }
    }

    public void drawForeground(Batch batch) {
        if (kind == STORM || kind == STEAM) {
            drawGeysers(batch, false);
        }
        if (active) {
            switch (kind) {
                case WAVE -> drawFrame(batch, waveX, centerY(), waveScale(), 0);
                case VINE -> drawFrame(batch, centerX(), feetY(), kind.scale, vineAngle());
                default -> { }
            }
        }
        float tint = batch.getPackedColor();
        if (!arcs.isEmpty() && kind == STORM) {
            batch.setColor(Color.ORANGE);
        }
        for (LightningLink arc : arcs) {
            arc.draw(batch);
        }
        batch.setPackedColor(tint);
    }

    private void drawGeysers(Batch batch, boolean warningLayer) {
        for (Geyser geyser : geysers) {
            float markAge = age - geyser.start();
            boolean warning = markAge < WARNING;
            if (markAge < 0 || markAge >= geyserDuration() || warning != warningLayer) {
                continue;
            }
            int spriteFrame = warning ? (markAge < WARNING / 2f ? 0 : 1)
                    : Math.min(FRAME_COUNT - 1, 2 + (int) ((markAge - WARNING) / kind.frameTime));
            Vector2 point = geyser.point();
            drawFrame(batch, point.x, point.y, kind.scale, 0, spriteFrame);
        }
    }

    private float waveScale() {
        return height / sprites.getSprite(0, 0).getRegionHeight();
    }

    private float vineAngle() {
        return age / VINE_DURATION * 360f * VINE_ROTATIONS;
    }

    private void drawFrame(Batch batch, float x, float y, float scale, float angle) {
        drawFrame(batch, x, y, scale, angle, frame());
    }

    private void drawFrame(Batch batch, float x, float y, float scale, float angle, int spriteFrame) {
        TextureRegion region = sprites.getSprite(spriteFrame, 0);
        float originX = kind.pivotX * scale;
        float originY = (region.getRegionHeight() - kind.pivotY) * scale;
        batch.draw(region, x - originX, y - originY, originX, originY,
                region.getRegionWidth() * scale, region.getRegionHeight() * scale, 1f, 1f, angle);
    }

    public void dispose() {
        sprites.dispose();
        if (lightning != null) {
            lightning.dispose();
        }
        geysers.clear();
        marks.clear();
        arcs.clear();
        frontHits.clear();
        arcHits.clear();
        vineHits.clear();
        burns.clear();
    }

    private record Geyser(Enemy target, Vector2 point, float start) { }

    /** Keywords of the fusion (see FusionType#getKeywords). */
    public Set<Keyword> getKeywords() {
        return kind.getKeywords();
    }

    private static final class Burn {
        private int remaining = BURN_TICKS;
        private float untilTick = BURN_INTERVAL;

        private boolean tick(Enemy enemy, float step) {
            untilTick -= step;
            if (untilTick <= 0) {
                enemy.takeDamage(BURN_DAMAGE);
                untilTick += BURN_INTERVAL;
                remaining--;
            }
            return remaining == 0 || enemy.isDead();
        }
    }
}
