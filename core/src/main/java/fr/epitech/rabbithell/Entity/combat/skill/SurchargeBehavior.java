package fr.epitech.rabbithell.Entity.combat.skill;

import fr.epitech.rabbithell.Entity.combat.keyword.Keyword;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import fr.epitech.rabbithell.Entity.combat.AttackHit;
import fr.epitech.rabbithell.Entity.enemy.Enemy;

/**
 * Chain reaction: a discharge bursts on the nearest enemy; every enemy it touches gets charged
 * and bursts in turn a moment later, touching its own neighbours. Each enemy bursts at most once
 * per cast, and the number of bursts is capped. Size = diameter of one burst.
 */
public class SurchargeBehavior implements SkillBehavior {
    private final int maxBursts;
    private final float chainDelay;

    public SurchargeBehavior(int maxBursts, float chainDelay) {
        this.maxBursts = maxBursts;
        this.chainDelay = chainDelay;
    }

    @Override
    public List<AttackHit> cast(SkillAttack attack) {
        Enemy target = attack.nearestEnemy(attack.spec().range);
        if (target == null) {
            return List.of();
        }
        Set<Enemy> burst = new HashSet<>();
        burst.add(target);
        int[] count = { 0 };
        return List.of(burstAt(attack, SkillAttack.centerX(target), SkillAttack.centerY(target), 0f, burst, count));
    }

    private AreaHit burstAt(SkillAttack attack, float x, float y, float delay, Set<Enemy> burst, int[] count) {
        SkillSpec spec = attack.spec();
        count[0]++;
        AreaHit hit = new AreaHit(attack.sheet(), AreaHit.Shape.CIRCLE, AreaHit.DamageMode.ONCE, spec.damage,
                spec.duration, delay + spec.duration, (age, out) -> out.set(x, y), age -> spec.size / 2f, age -> 0f) {
            @Override
            protected void onEnemyHit(Enemy enemy) {
                super.onEnemyHit(enemy);
                // Set.add returns false when the enemy already burst: it is not charged twice
                if (count[0] < maxBursts && burst.add(enemy)) {
                    attack.spawn(burstAt(attack, SkillAttack.centerX(enemy), SkillAttack.centerY(enemy), chainDelay,
                            burst, count), spec);
                }
            }
        };
        return hit.delay(delay);
    }

    @Override
    public Keyword reach() {
        return Keyword.DISTANCE;
    }

    /** Chains count as rays. */
    @Override
    public Set<Keyword> shapes() {
        return Set.of(Keyword.RAYON);
    }

    @Override
    public boolean continuous() {
        return false;
    }
}
