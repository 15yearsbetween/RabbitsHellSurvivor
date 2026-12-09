package fr.epitech.rabbithell.Entity.combat.skill;

import java.util.Set;
import fr.epitech.rabbithell.Entity.combat.keyword.Keyword;

import java.util.List;

import com.badlogic.gdx.math.MathUtils;

import fr.epitech.rabbithell.Entity.combat.AttackHit;

/** A circle that follows the trainer and keeps hurting the enemies inside. Range = radius. */
public class AuraBehavior implements SkillBehavior {
    @Override
    public List<AttackHit> cast(SkillAttack attack) {
        SkillSpec spec = attack.spec();
        AreaHit aura = new AreaHit(attack.sheet(), AreaHit.Shape.CIRCLE, AreaHit.DamageMode.TICK, spec.damage,
                spec.tick, spec.duration,
                (age, out) -> out.set(attack.trainerX(), attack.trainerY()),
                // a slight pulse makes the aura feel alive
                age -> spec.range * (1f + 0.04f * MathUtils.sin(age * 6f)), age -> 0f);
        if (spec.loopFrames > 0) {
            aura.loop(spec.loopFrames, spec.frameTime);
        }
        return List.of(aura);
    }

    @Override
    public Keyword reach() {
        return Keyword.AUTOUR_DE_SOI;
    }

    @Override
    public Set<Keyword> shapes() {
        return Set.of(Keyword.AURA);
    }

    @Override
    public boolean continuous() {
        return true;
    }
}
