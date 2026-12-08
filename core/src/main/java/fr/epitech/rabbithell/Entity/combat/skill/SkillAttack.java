package fr.epitech.rabbithell.Entity.combat.skill;

import java.util.List;

import fr.epitech.rabbithell.Entity.combat.Attack;
import fr.epitech.rabbithell.Entity.combat.AttackHit;
import fr.epitech.rabbithell.Entity.combat.Trainer;
import fr.epitech.rabbithell.Entity.enemy.Enemy;
import fr.epitech.rabbithell.graphics.SpriteSheet;

/** An attack whose way of hitting is delegated to the {@link SkillBehavior} of its {@link Skill}. */
public class SkillAttack extends Attack {
    private final Skill skill;
    private final List<Enemy> enemies;
    private final SpriteSheet followUpSheet;

    public SkillAttack(Skill skill, Trainer trainer, List<Enemy> enemies) {
        super(skill.spec().damage, skill.spec().duration, skill.spec().cooldown, skill.spec().pierce, trainer,
                skill.spec().image, skill.spec().size, 0, skill.spec().frames);
        this.skill = skill;
        this.enemies = enemies;
        Skill followUp = skill.followUp();
        this.followUpSheet = followUp == null ? null
                : SpriteSheet.verticalStrip(followUp.spec().image, followUp.spec().frames);
    }

    @Override
    protected AttackHit createAttackHit() {
        return null;
    }

    @Override
    protected List<AttackHit> createAttackHits() {
        List<AttackHit> hits = skill.behavior().cast(this);
        for (AttackHit hit : hits) {
            dress(hit, skill.spec());
        }
        return hits;
    }

    /** Gives a hit the effect and tint of a spec. */
    static void dress(AttackHit hit, SkillSpec spec) {
        hit.setEffect(spec.effect, spec.effectPower);
        hit.setTint(spec.tint);
    }

    /** Leaves the follow-up skill (a puddle, for instance) at the given point. */
    void spawnFollowUp(float x, float y) {
        spawnFollowUp(x, y, 0f);
    }

    /** Leaves the follow-up zone at the given point after {@code delay} seconds. */
    void spawnFollowUp(float x, float y, float delay) {
        Skill followUp = skill.followUp();
        if (followUp == null) {
            return;
        }
        spawn(GroundZoneBehavior.zoneAt(this, followUp.spec(), followUpSheet, x, y, delay), followUp.spec());
    }

    /** Adds a hit created during the fight (not at cast time), with the effect and tint of {@code spec}. */
    void spawn(AttackHit hit, SkillSpec spec) {
        dress(hit, spec);
        addHit(hit);
    }

    /** Picture of the follow-up skill, or null. */
    SpriteSheet followUpSheet() {
        return followUpSheet;
    }

    public Skill getSkill() {
        return skill;
    }

    public SkillSpec spec() {
        return skill.spec();
    }

    public SpriteSheet sheet() {
        return getSpriteSheet();
    }

    public List<Enemy> enemies() {
        return enemies;
    }

    public Trainer trainer() {
        return getTrainer();
    }

    public float trainerX() {
        return getTrainer().getPositionX() + (float) getTrainer().getSize() / 2f;
    }

    public float trainerY() {
        return getTrainer().getPositionY() + (float) getTrainer().getSize() / 2f;
    }

    /** Closest living enemy within {@code range} of the trainer, or null. */
    public Enemy nearestEnemy(float range) {
        Enemy best = null;
        float bestDistance = range * range;
        for (Enemy enemy : enemies) {
            if (enemy.isDead()) {
                continue;
            }
            float dx = centerX(enemy) - trainerX();
            float dy = centerY(enemy) - trainerY();
            float distance = dx * dx + dy * dy;
            if (distance <= bestDistance) {
                bestDistance = distance;
                best = enemy;
            }
        }
        return best;
    }

    public static float centerX(Enemy enemy) {
        return enemy.getPositionX() + (float) enemy.getSize() / 2f;
    }

    public static float centerY(Enemy enemy) {
        return enemy.getPositionY() + (float) enemy.getSize() / 2f;
    }

    @Override
    public void dispose() {
        super.dispose();
        if (followUpSheet != null) {
            followUpSheet.dispose();
        }
    }
}
