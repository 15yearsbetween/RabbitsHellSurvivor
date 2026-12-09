
package fr.epitech.rabbithell.Entity.combat;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

import fr.epitech.rabbithell.Entity.combat.keyword.Keyword;

public enum FusionType {
    STORM("Feu", "Electrique", "Orage ascendant",
            "Marque les ennemis, puis foudre et explosion.",
            "ororage-ascendant", 4f, 0.14f, 0.36f, 256, 405),

    WAVE("Eau", "Electrique", "Tsunami électrique",
            "Une vague traverse l’écran et électrocute les ennemis proches.",
            "tsunami-electrique", 8f, 0.12f, 1f, 355, 181),

    STEAM("Feu", "Eau", "Éruption de vapeur",
            "Des fissures libèrent des geysers brûlants.",
            "eruption-vapeur", 4f, 0.13f, 0.48f, 255, 411),

    LOTUS("Plante", "Eau", "Nénuphar engloutissant",
            "Attire et engloutit les ennemis. Blesse les boss.",
            "tourbillon-nenuphar", 7f, 0.12f, 0.31f, 383, 380),

    VINE("Plante", "Feu", "Ronces infernales",
            "Une liane de feu tourne autour du dresseur.",
            "liane-feu-trainee", 2f, 0.12f, 0.31f, 35, 98),

    RING("Plante", "Electrique", "Anneau foudroyant",
            "Un anneau permanent foudroie les ennemis proches.",
            "anneau-ronces-electriques", 1f, 0.10f, 0.24f, 383, 385);

    // Animation
    static final int FRAME_COUNT = 6;
    static final float WARNING = 0.55f;
    static final float TARGET_RANGE = 350f;

    // Cibles
    static final int STORM_TARGETS = 4;
    static final int STEAM_TARGETS = 3;

    // Zones d'attaque
    static final float STORM_RADIUS = 58f;
    static final float STEAM_RADIUS = 52f;
    static final float BLAST_DEPTH = 0.65f;
    static final float BOLT_RADIUS = 38f;
    static final float BOLT_DEPTH = 0.90f;
    static final float BOLT_HEIGHT = 165f;
    static final float RING_RADIUS = 69f;

    // Orage ascendant
    static final int LIGHTNING_DAMAGE = 120;
    static final int EXPLOSION_DAMAGE = 150;

    // Éruption de vapeur
    static final int STEAM_DAMAGE = 150;
    static final int BURN_DAMAGE = 20;
    static final int BURN_TICKS = 3;
    static final float BURN_INTERVAL = 0.4f;

    // Tsunami électrique
    static final float WAVE_SPEED = 480f;
    static final float WAVE_MARGIN = 130f;
    static final int WAVE_DAMAGE = 100;
    static final float WAVE_ARC_RANGE = 100f;
    static final int WAVE_ARC_DAMAGE = 100;

    // Nénuphar engloutissant
    static final float LOTUS_WARNING = 0.24f;
    static final float LOTUS_PULL_TIME = 1.55f;
    static final float LOTUS_PULL_RADIUS = 125f;
    static final float LOTUS_PULL_SPEED = 150f;
    static final float LOTUS_CAPTURE_RADIUS = 65f;
    static final float GROUND_DEPTH = 0.40f;

    // Dégâts contre les boss
    static final int BOSS_DAMAGE_CAP = 150;
    static final float BOSS_DAMAGE_RATIO = 0.30f;
    static final float BOSS_PULL_RATIO = 0.25f;

    // Ronces infernales
    static final float VINE_DURATION = 2.6f;
    static final float VINE_ROTATIONS = 2f;
    static final float VINE_THICKNESS = 12f;
    static final float VINE_HIT_INTERVAL = 0.48f;
    static final int VINE_DAMAGE = 120;

    // Anneau foudroyant
    static final float RING_RANGE = 160f;
    static final int RING_TARGETS = 3;
    static final int RING_DAMAGE = 80;

    // Arcs électriques
    static final float ARC_DURATION = 0.18f;
    static final float ARC_THICKNESS = 16f;

    // Propriétés des fusions
    private final String firstType;
    private final String secondType;

    final String title;
    final String description;
    final String sprite;
    final float cooldown;
    final float frameTime;
    final float scale;
    final int pivotX;
    final int pivotY;

    FusionType(
            String firstType,
            String secondType,
            String title,
            String description,
            String sprite,
            float cooldown,
            float frameTime,
            float scale,
            int pivotX,
            int pivotY
    ) {
        this.firstType = firstType;
        this.secondType = secondType;
        this.title = title;
        this.description = description;
        this.sprite = "attack/fusion/" + sprite + ".png";
        this.cooldown = cooldown;
        this.frameTime = frameTime;
        this.scale = scale;
        this.pivotX = pivotX;
        this.pivotY = pivotY;
    }

    static FusionType between(Companion first, Companion second) {
        return Arrays.stream(values())
                .filter(kind ->
                        kind.matches(first.getType(), second.getType())
                        || kind.matches(second.getType(), first.getType())
                )
                .findFirst()
                .orElse(null);
    }

    private boolean matches(String first, String second) {
        return firstType.equals(first)
                && secondType.equals(second);
    }

    /**
     * Keywords of the fusion. The two elements come from the fused companions; the rest is written
     * by hand because each fusion has its own code in FusionAttack.
     */
    public Set<Keyword> getKeywords() {
        Set<Keyword> keywords = EnumSet.of(Keyword.ofType(firstType), Keyword.ofType(secondType));
        switch (this) {
            case STORM -> keywords.addAll(Set.of(Keyword.DISTANCE, Keyword.ORBITALE, Keyword.LOURD));
            case WAVE -> keywords.addAll(Set.of(Keyword.DISTANCE, Keyword.ONDE, Keyword.RAYON, Keyword.LOURD));
            case STEAM -> keywords.addAll(Set.of(Keyword.DISTANCE, Keyword.ZONE, Keyword.LOURD, Keyword.BRULURE));
            case LOTUS -> keywords.addAll(Set.of(Keyword.DISTANCE, Keyword.ZONE, Keyword.LOURD));
            case VINE -> keywords.addAll(Set.of(Keyword.AUTOUR_DE_SOI, Keyword.ORBITALE, Keyword.CONTINU));
            case RING -> keywords.addAll(Set.of(Keyword.AUTOUR_DE_SOI, Keyword.AURA, Keyword.CONTINU));
        }
        return keywords;
    }
}
