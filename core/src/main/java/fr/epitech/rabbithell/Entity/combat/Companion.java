package fr.epitech.rabbithell.Entity.combat;

import java.util.ArrayList;
import java.util.List;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import fr.epitech.rabbithell.Entity.enemy.Enemy;
import fr.epitech.rabbithell.Entity.Entity;
import fr.epitech.rabbithell.graphics.SpriteSheet;

public class Companion extends Entity {
    public static final int MAX_LEVEL = 10;
    private boolean fused = false;
    private String type;
    private ArrayList<Attack> attack;
    private int level;
    private String name;
    private SpriteSheet spriteSheet;
    private TextureRegion sprite;
    private int frame = 0;
    private float animationTimer = 0;
    private int direction = 0;
    private static final int[] EVOLUTION_LEVELS = { 4, 8 };
    private EvolutionLine evolutionLine;
    private int stage = 0;
    private Trainer attackTrainer;
    private List<Enemy> attackEnemies;

    public Companion(String name, String type, int level, float positionX, float positionY, double size,
            String spritePath) {
        super(positionX, positionY, size);
        this.attack = new ArrayList<>();
        this.type = type;
        this.level = Math.min(level, MAX_LEVEL);
        this.name = name;
        this.spriteSheet = new SpriteSheet(spritePath);

        this.sprite = spriteSheet.getSprite(0, 0);
    }

    public static Companion fromEvolutionLine(EvolutionLine line, float positionX, float positionY, double size) {
        Companion companion = new Companion(line.getName(0), line.getType(), 1, positionX, positionY, size,
                line.getSpritePath(0));
        companion.setEvolutionLine(line);
        return companion;
    }

    public String getType() {
        return this.type;
    }

    public int getLevel() {
        return this.level;
    }

    public String getName() {
        return this.name;
    }

    public void setEvolutionLine(EvolutionLine evolutionLine) {
        this.evolutionLine = evolutionLine;
    }

    public boolean hasFused() {
        return fused;
    }

    void markFused() {
        fused = true;
    }

    public void levelUp() {
        if (this.level >= MAX_LEVEL) {
            return;
        }
        this.level = this.level + 1;
        if (evolutionLine == null) {
            return;
        }
        boolean hasNextForm = stage + 1 < evolutionLine.getStageCount();
        boolean hasNextLevel = stage < EVOLUTION_LEVELS.length;
        if (hasNextForm && hasNextLevel && level >= EVOLUTION_LEVELS[stage]) {
            evolve();
        }
    }

    private void evolve() {
        String oldName = this.name;
        this.stage = this.stage + 1;
        this.name = evolutionLine.getName(stage);

        this.spriteSheet.dispose();
        this.spriteSheet = new SpriteSheet(evolutionLine.getSpritePath(stage));
        this.sprite = spriteSheet.getSprite(direction, frame);

        if (attackTrainer != null) {
            equipSpeciesAttack(attackTrainer, attackEnemies);
        }

        System.out.println(oldName + " evolue en " + this.name + " !");

    }

    public void addAttack(Attack newAttack) {
        this.attack.add(newAttack);
    }

    public void equipSpeciesAttack(Trainer trainer, List<Enemy> enemies) {
        this.attackTrainer = trainer;
        this.attackEnemies = enemies;
        Attack signatureAttack = CompanionAttack.forSpecies(name).create(trainer, enemies);
        for (Attack currentAttack : attack) {
            currentAttack.dispose();
        }
        attack.clear();
        attack.add(signatureAttack);
    }

    /** Enemies list the companion's attacks aim at. */
    List<Enemy> getAttackEnemies() {
        return attackEnemies;
    }

    public void applyHits(List<Enemy> enemies) {
        for (Attack currentAttack : this.attack) {
            currentAttack.applyHits(enemies);
        }
    }

    public void applyHits(List<Enemy> enemies, float delta) {
        for (Attack currentAttack : attack) {
            currentAttack.applyHits(enemies, delta);
        }
    }

    public void update(float deltaTime, float positionX, float positionY) {
        float oldX = getPositionX();
        float oldY = getPositionY();

        setPositionX(positionX);
        setPositionY(positionY);

        float moveX = getPositionX() - oldX;
        float moveY = getPositionY() - oldY;

        if (moveX != 0 || moveY != 0) {
            animationTimer += deltaTime;

            if (animationTimer >= 0.12f) {
                frame += 1;
                animationTimer -= 0.12f;
            }

            if (frame == 4) {
                frame = 0;
            }

            if (moveX != 0) {
                if (moveX > 0) {
                    direction = 2;
                } else {
                    direction = 1;
                }
            } else {
                if (moveY > 0) {
                    direction = 3;
                } else {
                    direction = 0;
                }
            }
        }

        this.sprite = spriteSheet.getSprite(direction, frame);

        for (Attack currentAttack : this.attack) {
            currentAttack.update(deltaTime);
        }
    }

    public void drawGroundAttacks(Batch batch) {
        for (Attack currentAttack : this.attack) {
            currentAttack.drawGround(batch);
        }
    }

    public void drawAttacks(Batch batch) {
        for (Attack currentAttack : this.attack) {
            currentAttack.draw(batch);
        }
    }

    public TextureRegion getSprite() {
        return this.sprite;
    }

    public void drawAttackHitboxes(ShapeRenderer renderer) {
        for (Attack currentAttack : attack) {
            currentAttack.drawHitboxes(renderer);
        }
    }

    public void dispose() {
        for (Attack currentAttack : this.attack) {
            currentAttack.dispose();
        }
        this.attack.clear();
        this.spriteSheet.dispose();
    }
}
