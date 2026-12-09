package fr.epitech.rabbithell.Entity.combat;

import fr.epitech.rabbithell.Entity.combat.keyword.Keyword;

public enum RayType {
    RAYON_CHLOROPHYLLE(Keyword.PLANTE, 110, 0.8f, 2.2f, 30, "attack/rayon_chlorophylle.png", 300, 50f),
    SOUFFLE_DE_FORGE(Keyword.FEU, 70, 1f, 1.8f, 10, "attack/souffle_de_forge.png", 280, 60f),
    PLUME_FOUDRE(Keyword.ELECTRIK, 12, 0.6f, 1.5f, 4, "attack/plume_foudre.png", 300, 45f),
    ARC_ELECTRIQUE(Keyword.ELECTRIK, 9, 0.8f, 2f, 2, "attack/arc_electrique.png", 250, 60f),
    TEMPETE_TESLA(Keyword.ELECTRIK, 120, 1f, 2.3f, 15, "attack/plume_foudre.png", 330, 60f);

    private final Keyword element;
    private final int damage;
    private float lifetime;
    private final float cdr;
    private final int pierce;
    private final String imagePath;
    private final double length;
    private final float thickness;

    RayType(Keyword element, int damage, float lifetime, float cdr, int pierce, String imagePath,
              double length, float thickness) {
        this.element = element;
        this.damage = damage;
        this.lifetime = lifetime;
        this.cdr = cdr;
        this.pierce = pierce;
        this.imagePath = imagePath;
        this.length = length;
        this.thickness = thickness;
    }

    public int getDamage() {
        return damage;
    }

    public float getLifetime() {
        return lifetime;
    }

    public float getCdr() {
        return cdr;
    }

    public int getPierce() {
        return pierce;
    }

    public String getImagePath() {
        return imagePath;
    }

    /** Lightning that jumps from enemy to enemy instead of a straight beam. */
    public boolean isChainLightning() {
        return this == PLUME_FOUDRE;
    }

    /** Beams keep hurting enemies for as long as they last. */
    public boolean hasContinuousDamage() {
        return !isChainLightning() && this != ARC_ELECTRIQUE;
    }

    public int getFrameCount() {
        return this == ARC_ELECTRIQUE ? 2 : 6;
    }

    public double getLength() {
        return length;
    }

    public float getThickness() {
        return thickness;
    }

    public void setLifetime(float lifetime) {
        if (lifetime <= 0 || !Float.isFinite(lifetime)) {
            throw new IllegalArgumentException("La durée doit être un nombre positif et fini.");
        }
        this.lifetime = lifetime;
    }

    /** Element keyword, written by hand (Neutre for purely physical attacks). */
    public Keyword getElement() {
        return element;
    }
}
