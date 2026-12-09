package fr.epitech.rabbithell.Entity.combat.skill;

import java.util.Set;
import fr.epitech.rabbithell.Entity.combat.keyword.Keyword;

import java.util.List;

import fr.epitech.rabbithell.Entity.combat.AttackHit;

/** A horizontal band lashing both sides of the trainer at once. Range = reach on each side, size = thickness. */
public class WhipBehavior implements SkillBehavior {
    @Override
    public List<AttackHit> cast(SkillAttack attack) {
        SkillSpec spec = attack.spec();
        AreaHit whip = new AreaHit(attack.sheet(), AreaHit.Shape.RECTANGLE, AreaHit.DamageMode.ONCE, spec.damage,
                spec.duration, spec.duration,
                (age, out) -> out.set(attack.trainerX(), attack.trainerY()),
                age -> 2f * spec.range, age -> spec.size);
        return List.of(whip);
    }

    @Override
    public Keyword reach() {
        return Keyword.CORPS_A_CORPS;
    }

    @Override
    public Set<Keyword> shapes() {
        return Set.of();
    }

    @Override
    public boolean continuous() {
        return false;
    }
}
