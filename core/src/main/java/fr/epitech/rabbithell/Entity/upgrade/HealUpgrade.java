package fr.epitech.rabbithell.Entity.upgrade;

import fr.epitech.rabbithell.Entity.combat.Trainer;
import fr.epitech.rabbithell.Entity.Upgrade;

public class HealUpgrade extends Upgrade {
    private static final int HEAL_AMOUNT = 30;

    public HealUpgrade() {
        super("Baie Oran", "Rend " + HEAL_AMOUNT + " PV");
    }

    @Override
    public void apply(Trainer trainer) {
        trainer.heal(HEAL_AMOUNT);
    }
}
