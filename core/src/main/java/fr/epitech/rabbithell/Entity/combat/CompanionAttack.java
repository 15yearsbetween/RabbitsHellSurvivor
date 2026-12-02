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
    TONNERDUC(ProjectileType.ORBE_D_ORAGE);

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
            if (rayType == RayType.PLUME_FOUDRE) {
                return new ChainLightning(trainer, enemies);
            }
            return new Ray(rayType, trainer);
        }
        if (attackType instanceof ProjectileType projectileType) {
            return new Projectile(projectileType, trainer, enemies);
        }
        throw new IllegalStateException("Unsupported attack type: " + attackType);
    }
}
