package fr.epitech.rabbithell.Entity.combat;

import java.util.ArrayList;
import java.util.List;

import fr.epitech.rabbithell.Entity.Upgrade;

public final class FusionUpgrade extends Upgrade {
    private final Companion first;
    private final Companion second;

    private FusionUpgrade(Companion first, Companion second, FusionType kind) {
        super(kind.title + "\n\n" + first.getName() + "\n+ " + second.getName(), kind.description);
        this.first = first;
        this.second = second;
    }

    public static List<FusionUpgrade> available(Trainer trainer) {
        List<FusionUpgrade> choices = new ArrayList<>();
        List<Companion> team = trainer.getTeam();
        for (int i = 0; i < team.size(); i++) {
            for (int j = i + 1; j < team.size(); j++) {
                Companion first = team.get(i);
                Companion second = team.get(j);
                FusionType kind = trainer.eligibleFusion(first, second);
                if (kind != null) {
                    choices.add(new FusionUpgrade(first, second, kind));
                }
            }
        }
        return choices;
    }

    @Override
    public void apply(Trainer trainer) {
        trainer.fuse(first, second);
    }
}
