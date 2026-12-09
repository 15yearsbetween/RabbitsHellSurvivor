package fr.epitech.rabbithell.Entity.combat;

import java.util.Set;
import fr.epitech.rabbithell.Entity.combat.keyword.Keyword;

public class Ray extends Attack {
    private final RayType rayType;

    public Ray(RayType rayType, Trainer trainer) {
        super(
                rayType.getDamage(),
                rayType.getLifetime(),
                rayType.getCdr(),
                rayType.getPierce(),
                trainer,
                rayType.getImagePath(),
                rayType.getLength(), 0, rayType.getFrameCount());

        this.rayType = rayType;
    }

    @Override
    public float getLifetime() {
        return rayType.getLifetime();
    }

    @Override
    protected AttackHit createAttackHit() {
        return new RayHit(
                getTrainer(),
                getSpriteSheet(),
                rayType.getLength(),
                rayType.getThickness(),
                this::getLifetime,
                rayType.hasContinuousDamage());
    }

    @Override
    protected Keyword getElement() {
        return rayType.getElement();
    }

    @Override
    protected Keyword getReach() {
        return Keyword.DISTANCE;
    }

    @Override
    protected Set<Keyword> getShapes() {
        return Set.of(Keyword.RAYON);
    }

    @Override
    protected boolean isContinuous() {
        return rayType.hasContinuousDamage();
    }
}
