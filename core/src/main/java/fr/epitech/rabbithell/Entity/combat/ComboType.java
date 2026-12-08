package fr.epitech.rabbithell.Entity.combat;

import fr.epitech.rabbithell.Entity.combat.skill.Skill;

/**
 * Combos: two predators of the same element at max level join their strength once, like a fusion,
 * and unlock a permanent attack. One combo per element.
 */
public enum ComboType {
    FEU("Feu", "Barbecue volcanique",
            "Une pluie de braises s'abat sur les lapins et laisse des flaques de lave.", Skill.BARBECUE_VOLCANIQUE),
    EAU("Eau", "Déluge",
            "Une pluie battante autour de toi noie et ralentit fortement les lapins.", Skill.DELUGE),
    PLANTE("Plante", "Piège de la jungle",
            "Des racines immobilisent les lapins, puis le lynx bondit sur chacun d'eux.", Skill.PIEGE_DE_LA_JUNGLE),
    ELECTRIQUE("Electrique", "Surcharge",
            "Les lapins étourdis se chargent et explosent en chaîne sur leurs voisins.", Skill.SURCHARGE);

    final String type;
    final String title;
    final String description;
    final Skill skill;

    ComboType(String type, String title, String description, Skill skill) {
        this.type = type;
        this.title = title;
        this.description = description;
        this.skill = skill;
    }

    /** Combo of two companions of the same element, or null when their elements differ. */
    static ComboType between(Companion first, Companion second) {
        if (!first.getType().equals(second.getType())) {
            return null;
        }
        for (ComboType kind : values()) {
            if (kind.type.equals(first.getType())) {
                return kind;
            }
        }
        return null;
    }

    public String getTitle() {
        return title;
    }

    public Skill getSkill() {
        return skill;
    }
}
