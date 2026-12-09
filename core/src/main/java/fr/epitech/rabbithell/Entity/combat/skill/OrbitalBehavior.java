package fr.epitech.rabbithell.Entity.combat.skill;

import java.util.Set;
import fr.epitech.rabbithell.Entity.combat.keyword.Keyword;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.math.MathUtils;

import fr.epitech.rabbithell.Entity.combat.AttackHit;

/** Objects circling around the trainer, hurting the enemies they cross. Range = orbit radius. */
public class OrbitalBehavior implements SkillBehavior {
    private final int count;
    private final float turnsPerSecond;

    public OrbitalBehavior(int count, float turnsPerSecond) {
        this.count = count;
        this.turnsPerSecond = turnsPerSecond;
    }

    @Override
    public List<AttackHit> cast(SkillAttack attack) {
        SkillSpec spec = attack.spec();
        List<AttackHit> hits = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            float start = MathUtils.PI2 * i / count;
            AreaHit orb = new AreaHit(attack.sheet(), AreaHit.Shape.CIRCLE, AreaHit.DamageMode.TICK, spec.damage,
                    spec.tick, spec.duration,
                    (age, out) -> {
                        float angle = start + MathUtils.PI2 * turnsPerSecond * age;
                        out.set(attack.trainerX() + MathUtils.cos(angle) * spec.range,
                                attack.trainerY() + MathUtils.sin(angle) * spec.range);
                    },
                    age -> spec.size / 2f, age -> spec.size / 2f);
            orb.loop(spec.loopFrames > 0 ? spec.loopFrames : 3, spec.frameTime);
            hits.add(orb);
        }
        return hits;
    }

    @Override
    public Keyword reach() {
        return Keyword.AUTOUR_DE_SOI;
    }

    @Override
    public Set<Keyword> shapes() {
        return Set.of(Keyword.ORBITALE);
    }

    @Override
    public boolean continuous() {
        return true;
    }
}
