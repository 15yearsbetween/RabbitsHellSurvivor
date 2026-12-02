package fr.epitech.rabbithell.Entity.combat;

public enum MeleeType {
    COUP_DE_TISON(16, 0.2f, 1.2f, 1, "attack/coup_de_tison.png", 100, 100f, 3),
    RACINE_FOUET(12, 0.4f, 1.5f, 2, "attack/racine_fouet.png", 180, 90f, 3);

    private final int damage;
    private final float lifetime;
    private final float cdr;
    private final int pierce;
    private final String imagePath;
    private final double hitSize;
    private final float hitDistance;
    private final int hitFrame;

    MeleeType(int damage, float lifetime, float cdr, int pierce, String imagePath,
            double hitSize, float hitDistance, int hitFrame) {
        this.damage = damage;
        this.lifetime = lifetime;
        this.cdr = cdr;
        this.pierce = pierce;
        this.imagePath = imagePath;
        this.hitSize = hitSize;
        this.hitDistance = hitDistance;
        this.hitFrame = hitFrame;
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

    public double getHitSize() {
        return hitSize;
    }

    public float getHitDistance() {
        return hitDistance;
    }

    public int getHitFrame() {
        return hitFrame;
    }
}