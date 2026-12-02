package fr.epitech.rabbithell.Entity.factory;

import java.util.EnumMap;
import java.util.Locale;

import fr.epitech.rabbithell.Entity.enemy.Enemy;
import fr.epitech.rabbithell.Entity.combat.Trainer;
import fr.epitech.rabbithell.graphics.SpriteSheet;

public class EnemyFactory {
    public enum EnemyType {
        LAPEREAU("Lapereau", 50, 10, 90, 1, false),
        LAPIN_A_CROCS("Lapin à crocs", 50, 24, 100, 2, false),
        LIEVRE_ENRAGE("Lièvre enragé", 50, 56, 120, 4, false),
        LAPIN_TONNEAU("Lapin-tonneau", 50, 120, 80, 8, false),
        COMTE_LAPINOU("Comte Lapinou", 95, 750, 140, 10, true),
        LAPIN_CUIRASSE("Lapin cuirassé", 115, 1400, 80, 20, true),
        REINE_DES_GARENNES("Reine des Garennes", 120, 100000, 180, 1000, true);

        private final String name;
        private final int size;
        private final int hp;
        private final int speed;
        private final int contactDamage;
        private final boolean boss;

        EnemyType(String name, int size, int hp, int speed, int contactDamage, boolean boss) {
            this.name = name;
            this.size = size;
            this.hp = hp;
            this.speed = speed;
            this.contactDamage = contactDamage;
            this.boss = boss;
        }

        public int getSize() {
            return size;
        }
    }

    private final EnumMap<EnemyType, SpriteSheet> sprites = new EnumMap<>(EnemyType.class);

    public EnemyFactory() {
        for (EnemyType type : EnemyType.values()) {
            String path = "enemy/" + type.name().toLowerCase(Locale.ROOT) + ".png";
            sprites.put(type, new SpriteSheet(path));
        }
    }

    public Enemy create(EnemyType type, int x, int y, Trainer target) {
        return new Enemy(x, y, type.size, type.hp, type.speed, type.name,
                type.contactDamage, target, sprites.get(type), type.boss);
    }

    public void dispose() {
        for (SpriteSheet sprite : sprites.values()) {
            sprite.dispose();
        }
        sprites.clear();
    }
}
