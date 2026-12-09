package fr.epitech.rabbithell.Entity.combat.keyword;

/**
 * Keywords describing an attack, so passive bonuses can target a family of attacks
 * ("+20 % damage to Fire attacks", "Fast attacks recharge 10 % quicker"...).
 * The element is written by hand on each attack; the other categories are worked out
 * from the attack's numbers and behaviour (see Attack#getKeywords).
 */
public enum Keyword {
    // Élément: exactly one (two for fusions)
    FEU(Category.ELEMENT, "Feu"),
    EAU(Category.ELEMENT, "Eau"),
    PLANTE(Category.ELEMENT, "Plante"),
    ELECTRIK(Category.ELEMENT, "Électrik"),
    NEUTRE(Category.ELEMENT, "Neutre"),
    // Portée: exactly one
    CORPS_A_CORPS(Category.REACH, "Corps à corps"),
    DISTANCE(Category.REACH, "Distance"),
    AUTOUR_DE_SOI(Category.REACH, "Autour de soi"),
    // Forme: none for melee strikes, otherwise one or two
    PROJECTILE(Category.SHAPE, "Projectile"),
    RAYON(Category.SHAPE, "Rayon"),
    ZONE(Category.SHAPE, "Zone"),
    AURA(Category.SHAPE, "Aura"),
    ORBITALE(Category.SHAPE, "Orbitale"),
    ONDE(Category.SHAPE, "Onde"),
    // Rythme: at most one
    RAPIDE(Category.RHYTHM, "Rapide"),
    LOURD(Category.RHYTHM, "Lourd"),
    CONTINU(Category.RHYTHM, "Continu"),
    // Effet: zero or more
    BRULURE(Category.EFFECT, "Brûlure"),
    RALENTISSEMENT(Category.EFFECT, "Ralentissement"),
    ETOURDISSEMENT(Category.EFFECT, "Étourdissement"),
    RECUL(Category.EFFECT, "Recul"),
    SOIN(Category.EFFECT, "Soin");

    public enum Category { ELEMENT, REACH, SHAPE, RHYTHM, EFFECT }

    /** Rapide: recharges in this many seconds or less. */
    public static final float FAST_MAX_COOLDOWN = 1.3f;
    /** Lourd: hits at least this hard... */
    public static final int HEAVY_MIN_DAMAGE = 80;
    /** ...or recharges in at least this many seconds. */
    public static final float HEAVY_MIN_COOLDOWN = 2.2f;

    private final Category category;
    private final String label;

    Keyword(Category category, String label) {
        this.category = category;
        this.label = label;
    }

    public Category getCategory() {
        return category;
    }

    /** Name shown to the player. */
    public String getLabel() {
        return label;
    }

    /**
     * Rhythm of an attack, checked in this order: Continu if it hurts by intervals,
     * otherwise Lourd for a big or slow hit, otherwise Rapide for a quick one; null in between.
     */
    public static Keyword rhythm(int damage, float cooldown, boolean continuous) {
        if (continuous) {
            return CONTINU;
        }
        if (damage >= HEAVY_MIN_DAMAGE || cooldown >= HEAVY_MIN_COOLDOWN) {
            return LOURD;
        }
        if (cooldown <= FAST_MAX_COOLDOWN) {
            return RAPIDE;
        }
        return null;
    }

    /** Element keyword of a companion type ("Feu", "Eau", "Plante", "Electrique"). */
    public static Keyword ofType(String type) {
        switch (type) {
            case "Feu":
                return FEU;
            case "Eau":
                return EAU;
            case "Plante":
                return PLANTE;
            case "Electrique":
                return ELECTRIK;
            default:
                return NEUTRE;
        }
    }
}
