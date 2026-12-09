package fr.epitech.rabbithell.Entity.combat;

import fr.epitech.rabbithell.Entity.combat.keyword.Keyword;

import fr.epitech.rabbithell.Entity.enemy.Enemy;

/**
 * Secondary effect applied to an enemy each time an attack touches it.
 * The meaning of {@code power} depends on the effect (see each constant).
 */
public enum AttackEffect {
    /** No secondary effect. */
    NONE {
        @Override
        public void apply(Enemy enemy, float power, float sourceX, float sourceY) {
        }
    },
    /** Damage over time; power = damage per second. */
    BURN {
        @Override
        public void apply(Enemy enemy, float power, float sourceX, float sourceY) {
            enemy.applyBurn(power, BURN_DURATION);
        }
    },
    /** Slower movement; power = speed multiplier (0.5 = half speed). */
    SLOW {
        @Override
        public void apply(Enemy enemy, float power, float sourceX, float sourceY) {
            enemy.applySlow(power, SLOW_DURATION);
        }
    },
    /** The enemy cannot move; power = duration in seconds. */
    STUN {
        @Override
        public void apply(Enemy enemy, float power, float sourceX, float sourceY) {
            enemy.applyStun(power);
        }
    },
    /** Pushes the enemy away from the source; power = push speed. */
    KNOCKBACK {
        @Override
        public void apply(Enemy enemy, float power, float sourceX, float sourceY) {
            float enemyX = enemy.getPositionX() + (float) enemy.getSize() / 2f;
            float enemyY = enemy.getPositionY() + (float) enemy.getSize() / 2f;
            enemy.applyKnockback(enemyX - sourceX, enemyY - sourceY, power);
        }
    };

    public static final float BURN_DURATION = 3f;
    public static final float SLOW_DURATION = 2f;

    /** Keyword of the effect, or null for NONE. */
    public Keyword keyword() {
        switch (this) {
            case BURN:
                return Keyword.BRULURE;
            case SLOW:
                return Keyword.RALENTISSEMENT;
            case STUN:
                return Keyword.ETOURDISSEMENT;
            case KNOCKBACK:
                return Keyword.RECUL;
            default:
                return null;
        }
    }

    public abstract void apply(Enemy enemy, float power, float sourceX, float sourceY);
}
