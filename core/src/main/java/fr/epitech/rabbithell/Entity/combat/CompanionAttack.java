package fr.epitech.rabbithell.Entity.combat;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

import fr.epitech.rabbithell.Entity.combat.skill.Skill;
import fr.epitech.rabbithell.Entity.combat.skill.SkillAttack;
import fr.epitech.rabbithell.Entity.enemy.Enemy;

/** The signature attack for each supported species; does not implement evolution. */
public enum CompanionAttack {
    // Feu
    TISONNET(MeleeType.COUP_DE_TISON),
    FOURNAILLE(ProjectileType.BOMBE_DE_SCORIES),
    HAUTFOURNEAU(RayType.SOUFFLE_DE_FORGE),
    GRILLOT(Skill.CHARBONS_TOURNANTS),
    BARBECROC(Skill.GRIL_BRULANT),
    ROTISSOIRE(Skill.FOURNAISE),
    CENDRELLE(MeleeType.MORSURE_DE_CENDRE),
    MAGMABOA(Skill.CRACHAT_DE_LAVE),
    VOLCANACONDA(Skill.COULEE_DE_LAVE),
    // Eau
    CROCABULLE(ProjectileType.CRACHAT_DE_BULLES),
    SCAPHACROC(Skill.TORPILLE_D_EAU),
    CROQUAMIRAL(Skill.BORDEE),
    RUISSOT(MeleeType.MORSURE_DU_VISON),
    TORRENVISON(Skill.COURANT_VIF),
    CASCAVISON(Skill.CASCADE),
    SPINETTE(Skill.DARD_DE_BULLES),
    SPINOFLOT(Skill.SILLAGE),
    SPINOMAREE(Skill.RAZ_DE_MAREE),
    // Plante
    CROQUEPOUSSE(Skill.RACINE_FOUET),
    MACHRONCE(Skill.SEMIS_TRANCHANT),
    DEVORARBRE(RayType.RAYON_CHLOROPHYLLE),
    MOUSSELIN(MeleeType.GRIFFE_MOUSSUE),
    LICHELYNX(Skill.FEUILLES_RASOIRS),
    SYLVALYNX(MeleeType.BOND_SYLVESTRE),
    TONDINET(Skill.BRINS_TRANCHANTS),
    DEBROUSSOR(Skill.FIL_DEBROUSSAILLEUR),
    MOISSONATOR(Skill.RECOLTE),
    // Électrik
    VOLFAUCON(RayType.PLUME_FOUDRE),
    TONNERDUC(ProjectileType.ORBE_D_ORAGE),
    ARCHIDUC(Skill.FOUDRE_CELESTE),
    BOBINOU(ProjectileType.ETINCELLE),
    TESLABOT(Skill.CAGE_DE_TESLA),
    TESLARQUE(RayType.TEMPETE_TESLA),
    VOLTINET(MeleeType.CROCS_STATIQUES),
    RENARDYNAMO(Skill.QUEUE_DYNAMO),
    FOUDRENARD(Skill.FOUDRE_FAUVE);

    private final Enum<?> attackType;

    CompanionAttack(Enum<?> attackType) {
        this.attackType = attackType;
    }

    public Enum<?> getAttackType() {
        return attackType;
    }

    public static CompanionAttack forSpecies(String name) {
        String normalized = Normalizer.normalize(name, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT);
        return valueOf(normalized);
    }

    public Attack create(Trainer trainer, List<Enemy> enemies) {
        if (attackType instanceof MeleeType meleeType) {
            return new Melee(meleeType, trainer);
        }
        if (attackType instanceof RayType rayType) {
            if (rayType.isChainLightning()) {
                return new ChainLightning(rayType, trainer, enemies);
            }
            return new Ray(rayType, trainer);
        }
        if (attackType instanceof ProjectileType projectileType) {
            return new Projectile(projectileType, trainer, enemies);
        }
        if (attackType instanceof Skill skill) {
            return new SkillAttack(skill, trainer, enemies);
        }
        throw new IllegalStateException("Unsupported attack type: " + attackType);
    }
}
