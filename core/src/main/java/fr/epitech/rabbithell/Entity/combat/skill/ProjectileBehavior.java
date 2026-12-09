package fr.epitech.rabbithell.Entity.combat.skill;

import java.util.Set;
import fr.epitech.rabbithell.Entity.combat.keyword.Keyword;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.math.MathUtils;

import fr.epitech.rabbithell.Entity.combat.AttackHit;
import fr.epitech.rabbithell.Entity.enemy.Enemy;

/**
 * Projectiles fired toward the nearest enemy: one or several in a fan, flying straight,
 * homing on their target or coming back like a boomerang. Range = targeting distance
 * (and how far a boomerang goes before coming back).
 */
public class ProjectileBehavior implements SkillBehavior {
    private final MovingHit.Motion motion;
    private final int count;
    private final float spreadDegrees;
    private final boolean spinning;

    public ProjectileBehavior(MovingHit.Motion motion, int count, float spreadDegrees, boolean spinning) {
        this.motion = motion;
        this.count = count;
        this.spreadDegrees = spreadDegrees;
        this.spinning = spinning;
    }

    @Override
    public List<AttackHit> cast(SkillAttack attack) {
        SkillSpec spec = attack.spec();
        Enemy target = attack.nearestEnemy(spec.range);
        if (target == null) {
            return List.of();
        }
        float baseAngle = MathUtils.atan2(SkillAttack.centerY(target) - attack.trainerY(),
                SkillAttack.centerX(target) - attack.trainerX()) * MathUtils.radiansToDegrees;
        List<AttackHit> hits = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            float offset = count == 1 ? 0f : spreadDegrees * ((float) i / (count - 1) - 0.5f);
            float angle = baseAngle + offset;
            MovingHit hit = new MovingHit(attack.sheet(), motion, spec.damage, spec.pierce, spec.size, spec.speed,
                    spec.duration, attack.trainerX(), attack.trainerY(),
                    MathUtils.cosDeg(angle), MathUtils.sinDeg(angle), spec.range, target, attack.enemies(),
                    attack.trainer());
            if (spinning) {
                hit.spinning();
            }
            if (spec.loopFrames > 0) {
                hit.loop(spec.loopFrames);
            }
            if (attack.getSkill().followUp() != null) {
                hit.onEnd(() -> attack.spawnFollowUp(hit.getPositionX(), hit.getPositionY()));
            }
            hits.add(hit);
        }
        return hits;
    }

    @Override
    public Keyword reach() {
        return Keyword.DISTANCE;
    }

    @Override
    public Set<Keyword> shapes() {
        return Set.of(Keyword.PROJECTILE);
    }

    @Override
    public boolean continuous() {
        return false;
    }
}
