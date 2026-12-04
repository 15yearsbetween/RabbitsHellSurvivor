package fr.epitech.rabbithell.Entity.combat.skill;

import java.util.List;

import fr.epitech.rabbithell.Entity.combat.AttackHit;

/**
 * How a skill touches the enemies (Strategy pattern): orbiting objects, aura, ground zone, projectile...
 * A behaviour only decides the shape and movement of the hits; the numbers come from the skill's spec.
 * To add a new kind of attack, write a new class implementing this interface.
 */
public interface SkillBehavior {
    /**
     * Creates the hits of one cast. Returns an empty list when the skill cannot be cast right now
     * (for example no enemy in range): the cooldown is then not consumed.
     */
    List<AttackHit> cast(SkillAttack attack);
}
