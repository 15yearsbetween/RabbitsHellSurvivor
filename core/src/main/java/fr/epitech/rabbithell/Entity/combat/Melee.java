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
        MeleeHit hit = new MeleeHit(getTrainer(), getSpriteSheet(), getHitSize(), meleeType.getHitDistance(),
                getLifetime(), getHitFrame());
        hit.setEffect(meleeType.getEffect(), meleeType.getEffectPower());
        hit.setTint(meleeType.getTint());
        return hit;
    }

}
