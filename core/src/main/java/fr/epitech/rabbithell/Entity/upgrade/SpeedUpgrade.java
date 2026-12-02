package fr.epitech.rabbithell.Entity.upgrade;

import fr.epitech.rabbithell.Entity.combat.Trainer;
import fr.epitech.rabbithell.Entity.Upgrade;

public class SpeedUpgrade extends Upgrade {
    private static final int SPEED_BONUS = 20;

    public SpeedUpgrade() {
        super("Bottes de course", "+" + SPEED_BONUS + " de vitesse");
    }

    @Override
    public void apply(Trainer trainer) {
        trainer.increaseSpeed(SPEED_BONUS);
    }
}
