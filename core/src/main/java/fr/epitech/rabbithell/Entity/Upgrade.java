package fr.epitech.rabbithell.Entity;

import fr.epitech.rabbithell.Entity.combat.Trainer;

public abstract class Upgrade {
    private final String title;
    private final String description;

    public Upgrade(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public String getTitle() {
        return this.title;
    }

    public String getDescription() {
        return this.description;
    }

    public abstract void apply(Trainer trainer);
}