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
            new String[] { "Volfaucon", "Tonnerduc", "Archiduc" },
            new String[] { "team/volfaucon.png", "team/tonnerduc.png", "team/archiduc.png" }),
    GRILLOT("Feu",
            new String[] { "Grillot", "Barbecroc", "Rôtissoire" },
            new String[] { "team/grillot.png", "team/barbecroc.png", "team/rotissoire.png" }),
    CENDRELLE("Feu",
            new String[] { "Cendrelle", "Magmaboa", "Volcanaconda" },
            new String[] { "team/cendrelle.png", "team/magmaboa.png", "team/volcanaconda.png" }),
    MOUSSELIN("Plante",
            new String[] { "Mousselin", "Lichelynx", "Sylvalynx" },
            new String[] { "team/mousselin.png", "team/lichelynx.png", "team/sylvalynx.png" }),
    TONDINET("Plante",
            new String[] { "Tondinet", "Débroussor", "Moissonator" },
            new String[] { "team/tondinet.png", "team/debroussor.png", "team/moissonator.png" }),
    RUISSOT("Eau",
            new String[] { "Ruissot", "Torrenvison", "Cascavison" },
            new String[] { "team/ruissot.png", "team/torrenvison.png", "team/cascavison.png" }),
    SPINETTE("Eau",
            new String[] { "Spinette", "Spinoflot", "Spinomarée" },
            new String[] { "team/spinette.png", "team/spinoflot.png", "team/spinomaree.png" }),
    BOBINOU("Electrique",
            new String[] { "Bobinou", "Teslabot", "Teslarque" },
            new String[] { "team/bobinou.png", "team/teslabot.png", "team/teslarque.png" }),
    VOLTINET("Electrique",
            new String[] { "Voltinet", "Renardynamo", "Foudrenard" },
            new String[] { "team/voltinet.png", "team/renardynamo.png", "team/foudrenard.png" });

    /** Lines the player can pick on the starter screen; every line can be met as a wild companion. */
    public static final EvolutionLine[] STARTERS = { TISONNET, CROQUEPOUSSE, CROCABULLE, VOLFAUCON };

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

    /** All the lines of one type ("Feu", "Plante", "Eau" or "Electrique"). */
    public static java.util.List<EvolutionLine> ofType(String type) {
        java.util.List<EvolutionLine> lines = new java.util.ArrayList<>();
        for (EvolutionLine line : values()) {
            if (line.type.equals(type)) {
                lines.add(line);
            }
        }
        return lines;
    }

    public int getStageCount() {
        return names.length;
    }
}