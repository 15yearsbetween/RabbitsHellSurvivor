package fr.epitech.rabbithell.Entity.combat;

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
                rayType == RayType.SOUFFLE_DE_FORGE || rayType == RayType.BORDEE
                        || rayType == RayType.RAYON_CHLOROPHYLLE);
    }
}
