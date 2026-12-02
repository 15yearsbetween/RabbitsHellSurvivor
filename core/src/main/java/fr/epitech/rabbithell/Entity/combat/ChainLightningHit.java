package fr.epitech.rabbithell.Entity.combat;

import java.util.ArrayList;
import java.util.List;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import fr.epitech.rabbithell.Entity.enemy.Enemy;
import fr.epitech.rabbithell.Entity.Entity;
import fr.epitech.rabbithell.graphics.SpriteSheet;

final class ChainLightningHit extends AttackHit {
    private final List<Enemy> targets;
    private final List<LightningLink> links = new ArrayList<>();
    private boolean damageApplied;

    ChainLightningHit(Trainer trainer, List<Enemy> targets, SpriteSheet firstSheet,
            SpriteSheet linkSheet, float duration) {
        super(trainer.getPositionX(), trainer.getPositionY(), firstSheet, 0, duration, 0);
        this.targets = List.copyOf(targets);
        Entity source = trainer;
        for (Enemy target : targets) {
            SpriteSheet sheet = linkSheet;
            if (source == trainer) {
                sheet = firstSheet;
            }
            links.add(new LightningLink(source, target, sheet,
                    duration, ElectricAttackSettings.LINK_THICKNESS));
            source = target;
        }
    }

    @Override
    public void applyDamage(List<Enemy> enemies, int damage, int pierce) {
        if (damageApplied || isFinished()) {
            return;
        }
        damageApplied = true;
        for (Enemy target : targets) {
            if (!target.isDead() && enemies.contains(target)) {
                target.takeDamage(damage);
            }
        }
    }

    @Override
    public void update(float delta) {
        for (LightningLink link : links) {
            link.update(delta);
        }
    }

    @Override
    protected void updatePosition(float delta) {}

    @Override
    public boolean isFinished() {
        for (LightningLink link : links) {
            if (!link.isFinished()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void draw(Batch batch) {
        for (LightningLink link : links) {
            link.draw(batch);
        }
    }

    @Override
    public void drawHitbox(ShapeRenderer renderer) {
        for (LightningLink link : links) {
            link.drawHitbox(renderer);
        }
    }
}
