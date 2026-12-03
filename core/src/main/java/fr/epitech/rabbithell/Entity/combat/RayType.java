package fr.epitech.rabbithell.Entity.combat;

public enum RayType {
    RAYON_CHLOROPHYLLE(110, 0.8f, 2.2f, 30, "attack/rayon_chlorophylle.png", 300, 50f),
    SOUFFLE_DE_FORGE(70, 1f, 1.8f, 10, "attack/souffle_de_forge.png", 280, 60f),
    BORDEE(140, 1.2f, 2.6f, 15, "attack/bordee.png", 350, 70f),
    PLUME_FOUDRE(12, 0.6f, 1.5f, 4, "attack/plume_foudre.png", 300, 45f),
    ARC_ELECTRIQUE(9, 0.8f, 2f, 2, "attack/arc_electrique.png", 250, 60f),
    TOURNEBROCHE(120, 1.1f, 2.3f, 20, "attack/souffle_de_forge.png", 320, 70f),
    CRACHAT_DE_LAVE(65, 0.9f, 1.7f, 12, "attack/souffle_de_forge.png", 300, 55f),
    LUMIERE_SYLVESTRE(115, 0.9f, 2.3f, 30, "attack/rayon_chlorophylle.png", 320, 55f),
    GRAND_FAUCHAGE(130, 1f, 2.5f, 25, "attack/rayon_chlorophylle.png", 340, 65f),
    CASCADE(135, 1.1f, 2.5f, 15, "attack/bordee.png", 340, 70f),
    SILLAGE(70, 1f, 1.8f, 10, "attack/bordee.png", 300, 60f),
    ARC_DE_TESLA(40, 0.6f, 1.5f, 5, "attack/plume_foudre.png", 300, 45f),
    CROCS_STATIQUES(12, 0.6f, 1.4f, 3, "attack/plume_foudre.png", 280, 45f),
    FOUDRE_FAUVE(110, 0.6f, 2.2f, 6, "attack/plume_foudre.png", 320, 50f);

    private final int damage;
    private float lifetime;
    private final float cdr;
    private final int pierce;
    private final String imagePath;
    private final double length;
    private final float thickness;

    RayType(int damage, float lifetime, float cdr, int pierce, String imagePath,
              double length, float thickness) {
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
        return this == PLUME_FOUDRE || this == ARC_DE_TESLA || this == CROCS_STATIQUES || this == FOUDRE_FAUVE;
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
}
