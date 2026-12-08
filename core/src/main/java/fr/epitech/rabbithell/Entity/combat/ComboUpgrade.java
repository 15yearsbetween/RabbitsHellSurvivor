package fr.epitech.rabbithell.Entity.combat;

import java.util.ArrayList;
import java.util.List;

import fr.epitech.rabbithell.Entity.Upgrade;

/** Level-up choice joining two predators of the same element into a combo. */
public final class ComboUpgrade extends Upgrade {
    private final Companion first;
    private final Companion second;

    private ComboUpgrade(Companion first, Companion second, ComboType kind) {
        super(kind.title + "\n\n" + first.getName() + "\n+ " + second.getName(), kind.description);
        this.first = first;
        this.second = second;
    }

    public static List<ComboUpgrade> available(Trainer trainer) {
        List<ComboUpgrade> choices = new ArrayList<>();
        List<Companion> team = trainer.getTeam();
        for (int i = 0; i < team.size(); i++) {
            for (int j = i + 1; j < team.size(); j++) {
                Companion first = team.get(i);
                Companion second = team.get(j);
                ComboType kind = trainer.eligibleCombo(first, second);
                if (kind != null) {
                    choices.add(new ComboUpgrade(first, second, kind));
                }
            }
        }
        return choices;
    }

    @Override
    public void apply(Trainer trainer) {
        trainer.combine(first, second);
    }
}
