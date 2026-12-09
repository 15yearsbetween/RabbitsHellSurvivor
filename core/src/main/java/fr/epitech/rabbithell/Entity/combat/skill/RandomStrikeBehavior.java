package fr.epitech.rabbithell.Entity.combat.skill;

import java.util.Set;
import fr.epitech.rabbithell.Entity.combat.keyword.Keyword;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.math.MathUtils;

import fr.epitech.rabbithell.Entity.combat.AttackHit;
import fr.epitech.rabbithell.Entity.enemy.Enemy;

/** Strikes falling on random enemies around the trainer, one after the other. Range = search distance. */
public class RandomStrikeBehavior implements SkillBehavior {
    private static final float DELAY_BETWEEN_STRIKES = 0.12f;

    private final int count;

    public RandomStrikeBehavior(int count) {
        this.count = count;
    }

    @Override
    public List<AttackHit> cast(SkillAttack attack) {
        SkillSpec spec = attack.spec();
        List<Enemy> candidates = new ArrayList<>();
        float rangeSquared = spec.range * spec.range;
        for (Enemy enemy : attack.enemies()) {
            float dx = SkillAttack.centerX(enemy) - attack.trainerX();
            float dy = SkillAttack.centerY(enemy) - attack.trainerY();
            if (!enemy.isDead() && dx * dx + dy * dy <= rangeSquared) {
                candidates.add(enemy);
            }
        }
        List<AttackHit> hits = new ArrayList<>();
        for (int i = 0; i < count && !candidates.isEmpty(); i++) {
            Enemy target = candidates.remove(MathUtils.random(candidates.size() - 1));
            float x = SkillAttack.centerX(target);
            float y = SkillAttack.centerY(target);
            float delay = i * DELAY_BETWEEN_STRIKES;
            AreaHit strike = new AreaHit(attack.sheet(), AreaHit.Shape.CIRCLE, AreaHit.DamageMode.ONCE, spec.damage,
                    spec.duration, spec.duration + delay, (age, out) -> out.set(x, y),
                    age -> spec.size / 2f, age -> 0f);
            strike.delay(delay).armAfter(spec.duration * spec.impactAt).picture(spec.pictureScale, spec.pictureShiftY);
            hits.add(strike);
            // a skill with a follow-up leaves it where the strike lands (a lava puddle, for instance)
            attack.spawnFollowUp(x, y, delay + spec.duration * spec.impactAt);
        }
        return hits;
    }

    @Override
    public Keyword reach() {
        return Keyword.DISTANCE;
    }

    /** Strikes falling from the sky count as Orbitale. */
    @Override
    public Set<Keyword> shapes() {
        return Set.of(Keyword.ORBITALE);
    }

    @Override
    public boolean continuous() {
        return false;
    }
}
