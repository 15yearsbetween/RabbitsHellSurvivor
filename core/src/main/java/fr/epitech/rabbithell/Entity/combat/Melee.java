package fr.epitech.rabbithell.Entity.combat;

import java.util.Set;
import fr.epitech.rabbithell.Entity.combat.keyword.Keyword;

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

    @Override
    protected Keyword getElement() {
        return meleeType.getElement();
    }

    @Override
    protected Keyword getReach() {
        return Keyword.CORPS_A_CORPS;
    }

    @Override
    protected Set<Keyword> getShapes() {
        return Set.of();
    }

    @Override
    protected boolean isContinuous() {
        return false;
    }

    @Override
    protected Set<Keyword> getEffectKeywords() {
        Keyword effect = meleeType.getEffect().keyword();
        return effect == null ? Set.of() : Set.of(effect);
    }
}
