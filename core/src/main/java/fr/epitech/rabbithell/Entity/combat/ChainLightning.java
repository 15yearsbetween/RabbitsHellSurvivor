package fr.epitech.rabbithell.Entity.combat;

import java.util.Set;
import fr.epitech.rabbithell.Entity.combat.keyword.Keyword;

import java.util.List;
import fr.epitech.rabbithell.Entity.enemy.Enemy;
import fr.epitech.rabbithell.graphics.SpriteSheet;

public class ChainLightning extends Attack {
    private final List<Enemy> enemies;
    private final SpriteSheet linkSheet;

    private final RayType rayType;

    public ChainLightning(Trainer trainer, List<Enemy> enemies) {
        this(RayType.PLUME_FOUDRE, trainer, enemies);
    }

    public ChainLightning(RayType rayType, Trainer trainer, List<Enemy> enemies) {
        super(rayType.getDamage(), rayType.getLifetime(), rayType.getCdr(),
                rayType.getPierce(), trainer, rayType.getImagePath(), rayType.getLength());
        this.rayType = rayType;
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
                getSpriteSheet(), linkSheet, rayType.getLifetime());
    }

    @Override
    public void dispose() {
        super.dispose();
        linkSheet.dispose();
    }

    @Override
    protected Keyword getElement() {
        return rayType.getElement();
    }

    @Override
    protected Keyword getReach() {
        return Keyword.DISTANCE;
    }

    /** Chains count as rays. */
    @Override
    protected Set<Keyword> getShapes() {
        return Set.of(Keyword.RAYON);
    }

    @Override
    protected boolean isContinuous() {
        return false;
    }
}
