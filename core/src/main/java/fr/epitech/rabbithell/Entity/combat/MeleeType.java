package fr.epitech.rabbithell.Entity.combat;

import fr.epitech.rabbithell.Entity.combat.keyword.Keyword;

import com.badlogic.gdx.graphics.Color;

public enum MeleeType {
    COUP_DE_TISON(Keyword.FEU, 16, 0.2f, 1.2f, 1, "attack/coup_de_tison.png", 100, 100f, 3),
    MORSURE_DE_CENDRE(Keyword.FEU, 14, 0.3f, 1.1f, 2, "attack/coup_de_tison.png", 120, 90f, 3,
            AttackEffect.BURN, 6f, new Color(1f, 0.65f, 0.35f, 1f)),
    MORSURE_DU_VISON(Keyword.NEUTRE, 13, 0.2f, 0.7f, 1, "attack/coup_de_tison.png", 90, 80f, 3,
            AttackEffect.NONE, 0f, new Color(0.55f, 0.85f, 1f, 1f)),
    GRIFFE_MOUSSUE(Keyword.NEUTRE, 14, 0.3f, 1.3f, 2, "attack/coup_de_tison.png", 140, 90f, 3,
            AttackEffect.NONE, 0f, new Color(0.6f, 1f, 0.5f, 1f)),
    BOND_SYLVESTRE(Keyword.NEUTRE, 80, 0.3f, 2f, 6, "attack/coup_de_tison.png", 220, 110f, 3,
            AttackEffect.KNOCKBACK, 200f, new Color(0.55f, 1f, 0.45f, 1f)),
    CROCS_STATIQUES(Keyword.ELECTRIK, 14, 0.2f, 1.2f, 2, "attack/coup_de_tison.png", 110, 90f, 3,
            AttackEffect.STUN, 0.5f, new Color(1f, 1f, 0.45f, 1f));

    private final int damage;
    private final float lifetime;
    private final float cdr;
    private final int pierce;
    private final String imagePath;
    private final double hitSize;
    private final float hitDistance;
    private final int hitFrame;
    private final Keyword element;
    private final AttackEffect effect;
    private final float effectPower;
    private final Color tint;

    MeleeType(Keyword element, int damage, float lifetime, float cdr, int pierce, String imagePath,
            double hitSize, float hitDistance, int hitFrame) {
        this(element, damage, lifetime, cdr, pierce, imagePath, hitSize, hitDistance, hitFrame, AttackEffect.NONE, 0f, null);
    }

    MeleeType(Keyword element, int damage, float lifetime, float cdr, int pierce, String imagePath,
            double hitSize, float hitDistance, int hitFrame, AttackEffect effect, float effectPower, Color tint) {
        this.element = element;
        this.effect = effect;
        this.effectPower = effectPower;
        this.tint = tint;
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

    public AttackEffect getEffect() {
        return effect;
    }

    public float getEffectPower() {
        return effectPower;
    }

    public Color getTint() {
        return tint;
    }

    /** Element keyword, written by hand (Neutre for purely physical attacks). */
    public Keyword getElement() {
        return element;
    }
}
