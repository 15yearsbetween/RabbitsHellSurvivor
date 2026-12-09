package fr.epitech.rabbithell.Entity.upgrade;

import fr.epitech.rabbithell.Entity.combat.Companion;
import fr.epitech.rabbithell.Entity.combat.Trainer;
import fr.epitech.rabbithell.Entity.Upgrade;

public class CompanionLevelUpgrade extends Upgrade {
    private final Companion companion;

    public CompanionLevelUpgrade(Companion companion) {
        super(companion.getName() + " niv. +1", "Passe au niveau " + (companion.getLevel() + 1)
                + (companion.evolvesAtNextLevel() ? "\n\nIl pourra évoluer !" : ""));
        this.companion = companion;
    }

    @Override
    public void apply(Trainer trainer) {
        companion.levelUp();
    }
}