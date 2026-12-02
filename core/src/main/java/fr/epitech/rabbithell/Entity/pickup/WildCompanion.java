package fr.epitech.rabbithell.Entity.pickup;

import fr.epitech.rabbithell.Entity.combat.Companion;
import fr.epitech.rabbithell.Entity.combat.Trainer;

public class WildCompanion extends Pickup {
    private final Companion companion;

    public WildCompanion(float positionX, float positionY, Companion companion) {
        super(positionX, positionY, companion.getSize(), companion.getSprite());
        this.companion = companion;
    }

    @Override
    public void apply(Trainer trainer) {
        trainer.addCompanion(companion);
    }


    @Override
    public void dispose() {
        companion.dispose();
    }
}

