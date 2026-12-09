package fr.epitech.rabbithell.Entity.combat;

import java.util.Set;
import fr.epitech.rabbithell.Entity.combat.keyword.Keyword;

import java.util.List;
import java.util.ArrayList;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import fr.epitech.rabbithell.Entity.enemy.Enemy;
import fr.epitech.rabbithell.graphics.SpriteSheet;

import com.badlogic.gdx.math.MathUtils;

public class Projectile extends Attack {
    private final ProjectileType projectileType;
    private final List<Enemy> enemies;
    private final SpriteSheet linkSheet;
    private final List<LightningLink> links = new ArrayList<>();

    public Projectile(ProjectileType projectileType, Trainer trainer, List<Enemy> enemies) {
        super(projectileType.getDamage(), projectileType.getLifetime(), projectileType.getCdr(),
                projectileType.getPierce(), trainer, projectileType.getImagePath(),
                projectileType.getHitSize());
        this.projectileType = projectileType;
        this.enemies = enemies;
        if (projectileType.isElectricBall()) {
            this.linkSheet = SpriteSheet.verticalStrip(RayType.ARC_ELECTRIQUE.getImagePath(),
                    RayType.ARC_ELECTRIQUE.getFrameCount());
        } else {
            this.linkSheet = null;
        }
    }

    @Override
    public float getLifetime() {
        return projectileType.getLifetime();
    }

    @Override
    protected AttackHit createAttackHit() {
        Trainer trainer = getTrainer();
        float startX = trainer.getPositionX() + (float) trainer.getSize() / 2f;
        float startY = trainer.getPositionY() + (float) trainer.getSize() / 2f;
        Enemy nearest = null;
        double nearestDistanceSquared = Double.POSITIVE_INFINITY;

        for (Enemy enemy : enemies) {
            if (enemy.isDead()) {
                continue;
            }
            double dx = enemy.getPositionX() + enemy.getSize() / 2 - startX;
            double dy = enemy.getPositionY() + enemy.getSize() / 2 - startY;
            double distanceSquared = dx * dx + dy * dy;
            if (distanceSquared < nearestDistanceSquared) {
                nearest = enemy;
                nearestDistanceSquared = distanceSquared;
            }
        }
        if (nearest == null) {
            return null;
        }

        float directionX = nearest.getPositionX() + (float) nearest.getSize() / 2f - startX;
        float directionY = nearest.getPositionY() + (float) nearest.getSize() / 2f - startY;
        if (directionX == 0f && directionY == 0f) {
            float angle = trainer.getLookingDirection().getAngle();
            directionX = MathUtils.cosDeg(angle);
            directionY = MathUtils.sinDeg(angle);
        }
        if (projectileType.isElectricBall()) {
            return new ElectricBallHit(startX, startY, getSpriteSheet(), getHitSize(), directionX, directionY,
                    projectileType.getSpeed(), getLifetime(), ElectricAttackSettings.ORBE_D_ORAGE_LINK_RANGE,
                    this);
        }
        return new ProjectileHit(startX, startY, getSpriteSheet(), getHitSize(),
                directionX, directionY, projectileType.getSpeed(), getLifetime());
    }

    void createSecondaryLink(Enemy source, Enemy target) {
        links.add(new LightningLink(source, target, linkSheet,
                ElectricAttackSettings.ORBE_D_ORAGE_LINK_DURATION, ElectricAttackSettings.LINK_THICKNESS));
        target.takeDamage(ElectricAttackSettings.ORBE_D_ORAGE_LINK_DAMAGE);
    }

    @Override
    public void update(float delta) {
        for (LightningLink link : links) {
            link.update(delta);
        }
        for (int i = links.size() - 1; i >= 0; i--) {
            if (links.get(i).isFinished()) {
                links.remove(i);
            }
        }
        super.update(delta);
    }

    @Override
    public void draw(Batch batch) {
        super.draw(batch);
        for (LightningLink link : links) {
            link.draw(batch);
        }
    }

    @Override
    public void drawHitboxes(ShapeRenderer renderer) {
        super.drawHitboxes(renderer);
        for (LightningLink link : links) {
            link.drawHitbox(renderer);
        }
    }

    @Override
    public void dispose() {
        links.clear();
        super.dispose();
        if (linkSheet != null) {
            linkSheet.dispose();
        }
    }

    @Override
    protected Keyword getElement() {
        return projectileType.getElement();
    }

    @Override
    protected Keyword getReach() {
        return Keyword.DISTANCE;
    }

    @Override
    protected Set<Keyword> getShapes() {
        return Set.of(Keyword.PROJECTILE);
    }

    @Override
    protected boolean isContinuous() {
        return false;
    }
}
