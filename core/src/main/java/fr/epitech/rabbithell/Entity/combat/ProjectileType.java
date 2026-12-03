package fr.epitech.rabbithell.Entity.combat;

public enum ProjectileType {
    CRACHAT_DE_BULLES(14, 2f, 1f, 1, "attack/crachat_de_bulles.png", 72, 350f),
    TORPILLE_D_EAU(36, 2.5f, 1.45f, 2, "attack/torpille_d_eau.png", 90, 300f),
    BOMBE_DE_SCORIES(120, 2f, 2.15f, 4, "attack/bombe_de_scories.png", 100, 280f),
    ORBE_D_ORAGE(60, 2f, 1.25f, 1, "attack/orbe_d_orage.png", 80, 400f),
    SEMIS_TRANCHANT(38, 2f, 1.35f, 50, "attack/semis_tranchant.png", 90, 380f),
    BRAISE_VOLANTE(40, 2f, 1.3f, 3, "attack/bombe_de_scories.png", 80, 340f),
    ERUPTION(130, 2f, 2.3f, 6, "attack/bombe_de_scories.png", 120, 260f),
    FEUILLES_RASOIRS(34, 2f, 1.2f, 40, "attack/semis_tranchant.png", 85, 400f),
    BRINS_TRANCHANTS(12, 1.6f, 0.9f, 3, "attack/semis_tranchant.png", 70, 360f),
    ECLABOUSSURE(15, 1.8f, 0.95f, 1, "attack/crachat_de_bulles.png", 72, 380f),
    COURANT_VIF(40, 2.3f, 1.4f, 3, "attack/torpille_d_eau.png", 90, 340f),
    DARD_DE_BULLES(13, 2f, 1f, 2, "attack/crachat_de_bulles.png", 70, 340f),
    RAZ_DE_MAREE(125, 2.5f, 2.3f, 8, "attack/torpille_d_eau.png", 120, 260f),
    ETINCELLE(14, 1.8f, 1.1f, 1, "attack/orbe_d_orage.png", 60, 380f),
    TEMPETE_TESLA(120, 2f, 2.2f, 3, "attack/orbe_d_orage.png", 110, 360f),
    BOULE_DYNAMO(55, 2f, 1.3f, 1, "attack/orbe_d_orage.png", 80, 400f);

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
        return this == ORBE_D_ORAGE || this == ETINCELLE || this == TEMPETE_TESLA || this == BOULE_DYNAMO;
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