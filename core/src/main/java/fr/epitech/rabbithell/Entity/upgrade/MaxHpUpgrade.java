package fr.epitech.rabbithell.Entity.upgrade;

import fr.epitech.rabbithell.Entity.combat.Trainer;
import fr.epitech.rabbithell.Entity.Upgrade;

public class MaxHpUpgrade extends Upgrade {
    private static final int MAX_HP_BONUS = 20;

    public MaxHpUpgrade() {
        super("Coeur robuste", "+" + MAX_HP_BONUS + " PV max");
    }

    @Override
    public void apply(Trainer trainer) {
        trainer.increaseMaxHp(MAX_HP_BONUS);
    }
}
