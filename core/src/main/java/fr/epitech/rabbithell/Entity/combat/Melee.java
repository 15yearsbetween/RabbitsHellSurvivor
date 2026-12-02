package fr.epitech.rabbithell.Entity.combat;

public class Melee extends Attack {
    private final MeleeType meleeType;

    public Melee(MeleeType meleeType, Trainer trainer) {
        super(meleeType.getDamage(), meleeType.getLifetime(), meleeType.getCdr(), meleeType.getPierce(), trainer,
                meleeType.getImagePath(), meleeType.getHitSize(), meleeType.getHitFrame());
        this.meleeType = meleeType;
    }

    @Override
    protected AttackHit createAttackHit() {
        return new MeleeHit(getTrainer(), getSpriteSheet(), getHitSize(), meleeType.getHitDistance(), getLifetime(),
                getHitFrame());
    }

}
