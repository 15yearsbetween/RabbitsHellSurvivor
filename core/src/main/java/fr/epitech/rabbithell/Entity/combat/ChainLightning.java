package fr.epitech.rabbithell.Entity.combat;

import java.util.List;
import fr.epitech.rabbithell.Entity.enemy.Enemy;
import fr.epitech.rabbithell.graphics.SpriteSheet;

public class ChainLightning extends Attack {
    private final List<Enemy> enemies;
    private final SpriteSheet linkSheet;

    public ChainLightning(Trainer trainer, List<Enemy> enemies) {
        super(RayType.PLUME_FOUDRE.getDamage(), RayType.PLUME_FOUDRE.getLifetime(), RayType.PLUME_FOUDRE.getCdr(),
                RayType.PLUME_FOUDRE.getPierce(), trainer, RayType.PLUME_FOUDRE.getImagePath(), RayType.PLUME_FOUDRE.getLength());
        this.enemies = enemies;
        linkSheet = SpriteSheet.verticalStrip(RayType.ARC_ELECTRIQUE.getImagePath(),
                RayType.ARC_ELECTRIQUE.getFrameCount());
    }

    @Override
    protected AttackHit createAttackHit() {
        List<Enemy> targets = ElectricTargeting.chain(getTrainer(), enemies,
                ElectricAttackSettings.PLUME_FOUDRE_FIRST_TARGET_RANGE,
                ElectricAttackSettings.PLUME_FOUDRE_BOUNCE_RANGE, ElectricAttackSettings.PLUME_FOUDRE_MAX_BOUNCES);
        if (targets.isEmpty()) {
            return null;
        }
        return new ChainLightningHit(getTrainer(), targets,
                getSpriteSheet(), linkSheet, RayType.PLUME_FOUDRE.getLifetime());
    }

    @Override
    public void dispose() {
        super.dispose();
        linkSheet.dispose();
    }
}
