package fr.epitech.rabbithell.Entity.combat.skill;

import java.util.List;

import fr.epitech.rabbithell.Entity.combat.AttackHit;
import fr.epitech.rabbithell.Entity.enemy.Enemy;
import fr.epitech.rabbithell.graphics.SpriteSheet;

/**
 * A zone left on the ground that hurts (and maybe slows, stuns, heals...) for its whole duration.
 * Size = diameter. The zone is placed under the nearest enemy, or under the trainer
 * (which, with a short cooldown, leaves a trail behind them).
 */
public class GroundZoneBehavior implements SkillBehavior {
    public enum Placement { NEAREST_ENEMY, TRAINER }

    private final Placement placement;

    public GroundZoneBehavior(Placement placement) {
        this.placement = placement;
    }

    @Override
    public List<AttackHit> cast(SkillAttack attack) {
        float x;
        float y;
        if (placement == Placement.NEAREST_ENEMY) {
            Enemy target = attack.nearestEnemy(attack.spec().range);
            if (target == null) {
                return List.of();
            }
            x = SkillAttack.centerX(target);
            y = SkillAttack.centerY(target);
        } else {
            x = attack.trainerX();
            y = attack.trainerY() - (float) attack.trainer().getSize() * 0.3f;
        }
        return List.of(zoneAt(attack, attack.spec(), attack.sheet(), x, y));
    }

    /** A still zone at (x, y) described by {@code spec}; also used for the puddles left by projectiles. */
    static AreaHit zoneAt(SkillAttack attack, SkillSpec spec, SpriteSheet sheet, float x, float y) {
        AreaHit zone = new AreaHit(sheet, AreaHit.Shape.CIRCLE, AreaHit.DamageMode.TICK, spec.damage, spec.tick,
                spec.duration, (age, out) -> out.set(x, y), age -> spec.size / 2f, age -> 0f);
        zone.loop(spec.loopFrames > 0 ? spec.loopFrames : sheet.getRowCount(), spec.frameTime);
        zone.setOnGround(true);
        if (spec.heal > 0) {
            zone.heals(attack.trainer(), spec.heal);
        }
        return zone;
    }
}
