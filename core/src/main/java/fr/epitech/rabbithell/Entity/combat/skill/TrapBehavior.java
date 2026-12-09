package fr.epitech.rabbithell.Entity.combat.skill;

import java.util.Set;
import fr.epitech.rabbithell.Entity.combat.keyword.Keyword;

import java.util.List;

import fr.epitech.rabbithell.Entity.combat.AttackHit;
import fr.epitech.rabbithell.Entity.enemy.Enemy;

/**
 * A trap in two steps: a zone appears under the nearest enemy and catches everyone inside
 * (the spec's effect, usually a stun), then the follow-up skill strikes each caught enemy.
 * Size = diameter of the trap, range = how far the trap can be set.
 */
public class TrapBehavior implements SkillBehavior {
    private static final float STRIKE_DELAY = 0.6f;
    private static final int MAX_STRIKES = 8;

    @Override
    public List<AttackHit> cast(SkillAttack attack) {
        SkillSpec spec = attack.spec();
        Enemy target = attack.nearestEnemy(spec.range);
        if (target == null) {
            return List.of();
        }
        float x = SkillAttack.centerX(target);
        float y = SkillAttack.centerY(target);
        Skill strike = attack.getSkill().followUp();
        int[] strikes = { 0 };
        AreaHit trap = new AreaHit(attack.sheet(), AreaHit.Shape.CIRCLE, AreaHit.DamageMode.ONCE, spec.damage,
                spec.duration, spec.duration, (age, out) -> out.set(x, y), age -> spec.size / 2f, age -> 0f) {
            @Override
            protected void onEnemyHit(Enemy enemy) {
                super.onEnemyHit(enemy);
                if (strike != null && strikes[0] < MAX_STRIKES) {
                    strikes[0]++;
                    attack.spawn(strikeAt(attack, strike.spec(), SkillAttack.centerX(enemy), SkillAttack.centerY(enemy)),
                            strike.spec());
                }
            }
        };
        trap.setOnGround(true);
        return List.of(trap);
    }

    private static AreaHit strikeAt(SkillAttack attack, SkillSpec spec, float x, float y) {
        AreaHit hit = new AreaHit(attack.followUpSheet(), AreaHit.Shape.CIRCLE, AreaHit.DamageMode.ONCE, spec.damage,
                spec.duration, STRIKE_DELAY + spec.duration, (age, out) -> out.set(x, y),
                age -> spec.size / 2f, age -> 0f);
        return hit.delay(STRIKE_DELAY);
    }

    @Override
    public Keyword reach() {
        return Keyword.DISTANCE;
    }

    @Override
    public Set<Keyword> shapes() {
        return Set.of(Keyword.ZONE);
    }

    @Override
    public boolean continuous() {
        return false;
    }
}
