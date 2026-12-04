package fr.epitech.rabbithell.Entity.combat;

public enum ProjectileType {
    CRACHAT_DE_BULLES(14, 2f, 1f, 1, "attack/crachat_de_bulles.png", 72, 350f),
    BOMBE_DE_SCORIES(120, 2f, 2.15f, 4, "attack/bombe_de_scories.png", 100, 280f),
    ORBE_D_ORAGE(60, 2f, 1.25f, 1, "attack/orbe_d_orage.png", 80, 400f),
    ETINCELLE(14, 1.8f, 1.1f, 1, "attack/orbe_d_orage.png", 60, 380f);

    private final int damage;
    private float lifetime;
    private final float cdr;
    private final int pierce;
    private final String imagePath;
    private final double hitSize;
    private float speed;

    ProjectileType(int damage, float lifetime, float cdr, int pierce, String imagePath, double hitSize, float speed) {
        this.damage = damage;
        this.lifetime = lifetime;
        this.cdr = cdr;
        this.pierce = pierce;
        this.imagePath = imagePath;
        this.hitSize = hitSize;
        this.speed = speed;
    }

    /** Electric orbs zap nearby enemies with secondary lightning links. */
    public boolean isElectricBall() {
        return this == ORBE_D_ORAGE || this == ETINCELLE;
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

    public float getSpeed() {
        return speed;
    }

    public void setLifetime(float lifetime) {
        if (lifetime <= 0 || !Float.isFinite(lifetime)) {
            throw new IllegalArgumentException("La durée doit être un nombre positif et fini.");
        }
        this.lifetime = lifetime;
    }

    public void setSpeed(float speed) {
        if (speed <= 0 || !Float.isFinite(speed)) {
            throw new IllegalArgumentException("La vitesse doit être un nombre positif et fini.");
        }
        this.speed = speed;
    }
}