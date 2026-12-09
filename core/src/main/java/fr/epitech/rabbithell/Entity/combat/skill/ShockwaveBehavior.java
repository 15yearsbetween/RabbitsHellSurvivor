package fr.epitech.rabbithell.Entity.combat.skill;

import java.util.Set;
import fr.epitech.rabbithell.Entity.combat.keyword.Keyword;

import java.util.List;

import fr.epitech.rabbithell.Entity.combat.AttackHit;

/** A ring growing from the trainer up to its range, hitting each enemy it reaches once. */
public class ShockwaveBehavior implements SkillBehavior {
    @Override
    public List<AttackHit> cast(SkillAttack attack) {
        SkillSpec spec = attack.spec();
        if (attack.nearestEnemy(spec.range) == null) {
            return List.of();
        }
        float x = attack.trainerX();
        float y = attack.trainerY();
        AreaHit wave = new AreaHit(attack.sheet(), AreaHit.Shape.CIRCLE, AreaHit.DamageMode.ONCE, spec.damage,
                spec.duration, spec.duration, (age, out) -> out.set(x, y),
                age -> spec.range * Math.min(1f, age / spec.duration), age -> 0f);
        return List.of(wave);
    }

    @Override
    public Keyword reach() {
        return Keyword.AUTOUR_DE_SOI;
    }

    @Override
    public Set<Keyword> shapes() {
        return Set.of(Keyword.ONDE);
    }

    @Override
    public boolean continuous() {
        return false;
    }
}
