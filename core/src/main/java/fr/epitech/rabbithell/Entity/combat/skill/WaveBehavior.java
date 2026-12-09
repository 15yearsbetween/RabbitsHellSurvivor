package fr.epitech.rabbithell.Entity.combat.skill;

import java.util.Set;
import fr.epitech.rabbithell.Entity.combat.keyword.Keyword;

import java.util.List;

import com.badlogic.gdx.math.MathUtils;

import fr.epitech.rabbithell.Entity.combat.AttackHit;
import fr.epitech.rabbithell.Entity.combat.Direction;

/**
 * A wall of water rushing from the trainer in the direction they face, hitting each enemy once.
 * Range = length of the wall, size = its thickness, speed = how fast it travels.
 */
public class WaveBehavior implements SkillBehavior {
    @Override
    public List<AttackHit> cast(SkillAttack attack) {
        SkillSpec spec = attack.spec();
        Direction facing = attack.trainer().getLookingDirection();
        float angle = facing == null ? 0f : facing.getAngle();
        float dirX = MathUtils.cosDeg(angle);
        float dirY = MathUtils.sinDeg(angle);
        boolean horizontal = Math.abs(dirX) > Math.abs(dirY);
        float startX = attack.trainerX();
        float startY = attack.trainerY();
        AreaHit wave = new AreaHit(attack.sheet(), AreaHit.Shape.RECTANGLE, AreaHit.DamageMode.ONCE, spec.damage,
                spec.duration, spec.duration,
                (age, out) -> out.set(startX + dirX * spec.speed * age, startY + dirY * spec.speed * age),
                age -> horizontal ? spec.size : spec.range, age -> horizontal ? spec.range : spec.size);
        // The picture is an upright wall rolling to the left, in the middle of a frame twice as wide as tall:
        // it is drawn at that shape and turned to roll the way the trainer faces.
        wave.pictureSize(2f * spec.range, spec.range).rotation(angle + 180f);
        if (spec.loopFrames > 0) {
            wave.loop(spec.loopFrames, spec.frameTime);
        }
        return List.of(wave);
    }

    @Override
    public Keyword reach() {
        return Keyword.DISTANCE;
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
