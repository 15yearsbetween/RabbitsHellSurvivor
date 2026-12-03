package fr.epitech.rabbithell.Entity.combat;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

import fr.epitech.rabbithell.Entity.enemy.Enemy;

/** The signature attack for each supported species; does not implement evolution. */
public enum CompanionAttack {
    TISONNET(MeleeType.COUP_DE_TISON),
    FOURNAILLE(RayType.SOUFFLE_DE_FORGE),
    HAUTFOURNEAU(ProjectileType.BOMBE_DE_SCORIES),
    CROCABULLE(ProjectileType.CRACHAT_DE_BULLES),
    SCAPHACROC(ProjectileType.TORPILLE_D_EAU),
    CROQUAMIRAL(RayType.BORDEE),
    CROQUEPOUSSE(MeleeType.RACINE_FOUET),
    MACHRONCE(ProjectileType.SEMIS_TRANCHANT),
    DEVORARBRE(RayType.RAYON_CHLOROPHYLLE),
    VOLFAUCON(RayType.PLUME_FOUDRE),
    TONNERDUC(ProjectileType.ORBE_D_ORAGE),
    GRILLOT(MeleeType.PINCE_A_GRILL),
    BARBECROC(ProjectileType.BRAISE_VOLANTE),
    ROTISSOIRE(RayType.TOURNEBROCHE),
    CENDRELLE(MeleeType.MORSURE_DE_CENDRE),
    MAGMABOA(RayType.CRACHAT_DE_LAVE),
    VOLCANACONDA(ProjectileType.ERUPTION),
    MOUSSELIN(MeleeType.GRIFFE_MOUSSUE),
    LICHELYNX(ProjectileType.FEUILLES_RASOIRS),
    SYLVALYNX(RayType.LUMIERE_SYLVESTRE),
    TONDINET(ProjectileType.BRINS_TRANCHANTS),
    DEBROUSSOR(MeleeType.FIL_DEBROUSSAILLEUR),
    MOISSONATOR(RayType.GRAND_FAUCHAGE),
    RUISSOT(ProjectileType.ECLABOUSSURE),
    TORRENVISON(ProjectileType.COURANT_VIF),
    CASCAVISON(RayType.CASCADE),
    SPINETTE(ProjectileType.DARD_DE_BULLES),
    SPINOFLOT(RayType.SILLAGE),
    SPINOMAREE(ProjectileType.RAZ_DE_MAREE),
    BOBINOU(ProjectileType.ETINCELLE),
    TESLABOT(RayType.ARC_DE_TESLA),
    TESLARQUE(ProjectileType.TEMPETE_TESLA),
    VOLTINET(RayType.CROCS_STATIQUES),
    RENARDYNAMO(ProjectileType.BOULE_DYNAMO),
    FOUDRENARD(RayType.FOUDRE_FAUVE);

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
        throw new IllegalStateException("Unsupported attack type: " + attackType);
    }
}
