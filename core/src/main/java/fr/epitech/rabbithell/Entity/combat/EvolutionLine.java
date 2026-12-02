package fr.epitech.rabbithell.Entity.combat;

public enum EvolutionLine {
    TISONNET("Feu",
            new String[] { "Tisonnet", "Fournaille", "Hautfourneau" },
            new String[] { "team/tisonnet.png", "team/fournaille.png", "team/hautfourneau.png" }),
    CROQUEPOUSSE("Plante",
            new String[] { "Croquepousse", "Mâchronce", "Dévorarbre" },
            new String[] { "team/croquepousse.png", "team/machronce.png", "team/devorarbre.png" }),
    CROCABULLE("Eau",
            new String[] { "Crocabulle", "Scaphacroc", "Croquamiral" },
            new String[] { "team/crocabulle.png", "team/scaphacroc.png", "team/croquamiral.png" }),
    VOLFAUCON("Electrique",
            new String[] { "Volfaucon", "Tonnerduc" },
            new String[] { "team/volfaucon.png", "team/tonnerduc.png" });

    private final String type;
    private final String[] names;
    private final String[] spritePaths;

    EvolutionLine(String type, String[] names, String[] spritePaths) {
        this.type = type;
        this.names = names;
        this.spritePaths = spritePaths;
    }

    public String getType() {
        return type;
    }

    public String getName(int stage) {
        return names[stage];
    }

    public String getSpritePath(int stage) {
        return spritePaths[stage];
    }

    public int getStageCount() {
        return names.length;
    }
}