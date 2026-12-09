package fr.epitech.rabbithell.Entity.combat.skill;

import fr.epitech.rabbithell.Entity.combat.AttackEffect;
import fr.epitech.rabbithell.Entity.combat.keyword.Keyword;

/**
 * Every skill built on a {@link SkillBehavior}: one line = one attack (Type Object pattern).
 * To create a new attack, add a constant here with an existing behaviour and its numbers,
 * then give it to a species in {@code CompanionAttack}.
 * The combos of two predators of one element are also skills (see ComboType).
 * The classic attacks (melee, simple projectile, ray, chain lightning) stay in MeleeType,
 * ProjectileType and RayType.
 */
public enum Skill {
    // ---------------------------------------------------------------- follow-ups (left behind by other skills)
    FLAQUE_DE_LAVE(new GroundZoneBehavior(GroundZoneBehavior.Placement.TRAINER),
            SkillSpec.image("attack/skill/flaque_de_lave.png").element(Keyword.FEU).damage(22).duration(2.5f).size(90f).tick(0.5f)
                    .effect(AttackEffect.BURN, 6f).loop(6, 0.12f)),
    // pounce of the lynx at the end of PIEGE_DE_LA_JUNGLE (only used as a follow-up, never cast alone)
    BOND_DU_LYNX(new TrapBehavior(),
            SkillSpec.image("attack/coup_de_tison.png").element(Keyword.NEUTRE).damage(130).duration(0.35f).size(80f)
                    .tint(0.55f, 1f, 0.45f, 1f)),

    // ---------------------------------------------------------------- Feu
    CHARBONS_TOURNANTS(new OrbitalBehavior(3, 0.6f),
            SkillSpec.image("attack/bombe_de_scories.png").element(Keyword.FEU).damage(12).cooldown(5f).duration(4f).size(50f)
                    .range(70f).tick(0.4f).effect(AttackEffect.BURN, 4f)),
    GRIL_BRULANT(new GroundZoneBehavior(GroundZoneBehavior.Placement.NEAREST_ENEMY),
            SkillSpec.image("attack/skill/gril_brulant.png").element(Keyword.FEU).damage(30).cooldown(3.5f).duration(3.5f).size(120f)
                    .range(320f).tick(0.5f).effect(AttackEffect.BURN, 8f).loop(6, 0.1f)),
    FOURNAISE(new AuraBehavior(),
            SkillSpec.image("attack/skill/aura_feu.png").element(Keyword.FEU).damage(40).cooldown(6f).duration(5.5f).range(105f)
                    .tick(0.5f).pierce(100).effect(AttackEffect.BURN, 12f).loop(6, 0.08f)),
    CRACHAT_DE_LAVE(new ProjectileBehavior(MovingHit.Motion.STRAIGHT, 1, 0f, false),
            SkillSpec.image("attack/bombe_de_scories.png").element(Keyword.FEU).damage(55).cooldown(1.8f).duration(1.4f).size(48f)
                    .range(380f).speed(300f).followUp(FLAQUE_DE_LAVE)),
    COULEE_DE_LAVE(new GroundZoneBehavior(GroundZoneBehavior.Placement.TRAINER),
            SkillSpec.image("attack/skill/flaque_de_lave.png").element(Keyword.FEU).damage(40).cooldown(0.35f).duration(3f).size(70f)
                    .tick(0.5f).pierce(100).effect(AttackEffect.BURN, 14f).loop(6, 0.12f)),

    // ---------------------------------------------------------------- Eau
    TORPILLE_D_EAU(new ProjectileBehavior(MovingHit.Motion.HOMING, 1, 0f, false),
            SkillSpec.image("attack/torpille_d_eau.png").element(Keyword.EAU).damage(40).cooldown(1.4f).duration(3f).size(56f)
                    .range(400f).speed(260f)),
    BORDEE(new ProjectileBehavior(MovingHit.Motion.STRAIGHT, 5, 60f, false),
            SkillSpec.image("attack/torpille_d_eau.png").element(Keyword.EAU).damage(48).cooldown(2.4f).duration(1.3f).size(60f)
                    .range(400f).speed(340f).pierce(2)),
    COURANT_VIF(new WhipBehavior(),
            SkillSpec.image("attack/bordee.png").element(Keyword.EAU).damage(38).cooldown(1.4f).duration(0.35f).size(40f)
                    .range(170f).pierce(100)),
    CASCADE(new WaveBehavior(),
            SkillSpec.image("attack/fusion/tsunami-electrique.png").element(Keyword.EAU).damage(120).cooldown(2.6f).duration(1.2f)
                    .size(70f).range(240f).speed(330f).pierce(100).effect(AttackEffect.KNOCKBACK, 160f)
                    .loop(6, 0.08f)),
    DARD_DE_BULLES(new ProjectileBehavior(MovingHit.Motion.STRAIGHT, 1, 0f, false),
            SkillSpec.image("attack/crachat_de_bulles.png").element(Keyword.EAU).damage(14).cooldown(1.1f).duration(2.4f).size(40f)
                    .range(360f).speed(160f).pierce(2).effect(AttackEffect.SLOW, 0.5f)),
    SILLAGE(new GroundZoneBehavior(GroundZoneBehavior.Placement.NEAREST_ENEMY),
            SkillSpec.image("attack/fusion/tourbillon-nenuphar.png").element(Keyword.EAU).damage(26).cooldown(3f).duration(3.5f)
                    .size(130f).range(320f).tick(0.5f).pierce(100).effect(AttackEffect.SLOW, 0.45f).loop(3, 0.1f)),
    RAZ_DE_MAREE(new ShockwaveBehavior(),
            SkillSpec.image("attack/skill/onde.png").element(Keyword.EAU).damage(115).cooldown(2.8f).duration(0.6f).range(160f)
                    .pierce(100).effect(AttackEffect.KNOCKBACK, 220f).tint(0.45f, 0.75f, 1f, 0.9f)),

    // ---------------------------------------------------------------- Plante
    RACINE_FOUET(new WhipBehavior(),
            SkillSpec.image("attack/racine_fouet.png").element(Keyword.PLANTE).damage(14).cooldown(1.5f).duration(0.4f).size(36f)
                    .range(150f).pierce(100)),
    SEMIS_TRANCHANT(new ProjectileBehavior(MovingHit.Motion.BOOMERANG, 1, 0f, true),
            SkillSpec.image("attack/skill/lame_feuille.png").element(Keyword.PLANTE).damage(36).cooldown(1.6f).duration(3f).size(46f)
                    .range(230f).speed(300f).loop(6, 0.05f)),
    FEUILLES_RASOIRS(new ProjectileBehavior(MovingHit.Motion.STRAIGHT, 3, 30f, true),
            SkillSpec.image("attack/skill/lame_feuille.png").element(Keyword.PLANTE).damage(30).cooldown(1.3f).duration(1.4f).size(34f)
                    .range(380f).speed(380f).pierce(2).loop(6, 0.05f)),
    BRINS_TRANCHANTS(new OrbitalBehavior(3, 0.9f),
            SkillSpec.image("attack/skill/lame_feuille.png").element(Keyword.PLANTE).damage(10).cooldown(4.5f).duration(4f).size(44f)
                    .range(62f).tick(0.4f).loop(6, 0.05f)),
    FIL_DEBROUSSAILLEUR(new AuraBehavior(),
            SkillSpec.image("attack/fusion/anneau-ronces-electriques.png").element(Keyword.PLANTE).damage(38).cooldown(5.5f).duration(5f)
                    .range(95f).tick(0.45f).pierce(100).loop(6, 0.08f)),
    RECOLTE(new GroundZoneBehavior(GroundZoneBehavior.Placement.TRAINER),
            SkillSpec.image("attack/skill/champ_de_soin.png").element(Keyword.PLANTE).damage(30).cooldown(7f).duration(5f).size(170f)
                    .tick(0.5f).pierce(100).heal(2f).loop(6, 0.12f)),

    // ---------------------------------------------------------------- Électrik
    FOUDRE_CELESTE(new RandomStrikeBehavior(4),
            SkillSpec.image("attack/fusion/ororage-ascendant.png").element(Keyword.ELECTRIK).damage(95).cooldown(2.4f).duration(0.6f)
                    .size(70f).range(420f).pierce(100).picture(2.6f, 0.26f)),
    CAGE_DE_TESLA(new GroundZoneBehavior(GroundZoneBehavior.Placement.NEAREST_ENEMY),
            SkillSpec.image("attack/skill/cage_tesla.png").element(Keyword.ELECTRIK).damage(24).cooldown(3.2f).duration(3f).size(120f)
                    .range(320f).tick(0.5f).pierce(100).effect(AttackEffect.STUN, 0.35f).loop(6, 0.08f)),
    QUEUE_DYNAMO(new OrbitalBehavior(4, 0.8f),
            SkillSpec.image("attack/orbe_d_orage.png").element(Keyword.ELECTRIK).damage(22).cooldown(4.5f).duration(4f).size(42f)
                    .range(72f).tick(0.4f).effect(AttackEffect.STUN, 0.15f)),
    FOUDRE_FAUVE(new ShockwaveBehavior(),
            SkillSpec.image("attack/skill/onde.png").element(Keyword.ELECTRIK).damage(105).cooldown(2.6f).duration(0.55f).range(150f)
                    .pierce(100).effect(AttackEffect.STUN, 0.6f).tint(1f, 0.95f, 0.45f, 0.95f)),

    // ---------------------------------------------------------------- combos (two predators of one element)
    BARBECUE_VOLCANIQUE(new RandomStrikeBehavior(5),
            SkillSpec.image("attack/skill/meteore_braise.png").element(Keyword.FEU).damage(80).cooldown(2.6f).duration(0.8f).size(70f)
                    .range(420f).pierce(100).impactAt(0.45f).picture(2f, 0f).effect(AttackEffect.BURN, 10f)
                    .followUp(FLAQUE_DE_LAVE)),
    DELUGE(new AuraBehavior(),
            SkillSpec.image("attack/skill/deluge.png").element(Keyword.EAU).damage(20).cooldown(6f).duration(6f).range(175f).tick(0.5f)
                    .pierce(100).effect(AttackEffect.SLOW, 0.3f).loop(6, 0.07f)),
    PIEGE_DE_LA_JUNGLE(new TrapBehavior(),
            SkillSpec.image("attack/skill/racines_piege.png").element(Keyword.PLANTE).damage(25).cooldown(3.5f).duration(1.6f).size(160f)
                    .range(350f).pierce(100).effect(AttackEffect.STUN, 1.6f).followUp(BOND_DU_LYNX)),
    SURCHARGE(new SurchargeBehavior(16, 0.3f),
            SkillSpec.image("attack/skill/decharge.png").element(Keyword.ELECTRIK).damage(75).cooldown(3f).duration(0.45f).size(110f)
                    .range(330f).pierce(100).effect(AttackEffect.STUN, 1f));

    private final SkillBehavior behavior;
    private final SkillSpec spec;

    Skill(SkillBehavior behavior, SkillSpec spec) {
        this.behavior = behavior;
        this.spec = spec;
    }

    public SkillBehavior behavior() {
        return behavior;
    }

    public SkillSpec spec() {
        return spec;
    }

    /** Skill left behind when this skill's projectile disappears, or null. */
    public Skill followUp() {
        return spec.followUp;
    }
}
