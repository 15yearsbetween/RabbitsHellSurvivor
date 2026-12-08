package fr.epitech.rabbithell.Entity.combat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import fr.epitech.rabbithell.Entity.LivingEntity;
import fr.epitech.rabbithell.Entity.combat.skill.SkillAttack;
import fr.epitech.rabbithell.collision.CollisionManager;
import fr.epitech.rabbithell.graphics.SpriteSheet;

public class Trainer extends LivingEntity {
    private final List<FusionAttack> fusions = new ArrayList<>();
    private final List<Attack> combos = new ArrayList<>();
    private int xp;
    private int level = 1;
    private int xpToNextLevel = 5;
    private int pendingLevelUps = 0;
    private ArrayList<Integer> passive;
    private ArrayList<Companion> team;
    private SpriteSheet spriteSheet;
    private TextureRegion sprite;
    private float remainingMovementX = 0;
    private float remainingMovementY = 0;
    private int compteur = 0;
    private float animationTimer = 0;
    private CollisionManager collisions;
    private Direction lookingDirection;

    public Trainer(float positionX, float positionY, double size, int hp, int speed, int xp, ArrayList<Integer> passive,
        ArrayList<Companion> team, String name, String spritePath, CollisionManager collisions) {
        super(positionX, positionY, size, hp, speed, name);
        this.xp = xp;
        this.passive = new ArrayList<>(passive);
        this.team = new ArrayList<>(team);
        this.spriteSheet = new SpriteSheet(spritePath);
        this.sprite = spriteSheet.getSprite(0, 1);
        this.collisions = collisions;
        this.lookingDirection = Direction.DOWN;
    }

    public int getxp() {
        return xp;
    }

    public void addXp(int amount) {
        this.xp = this.xp + amount;
        while (this.xp >= this.xpToNextLevel) {
            this.xp = this.xp - this.xpToNextLevel;
            this.level = this.level + 1;
            this.xpToNextLevel = this.xpToNextLevel + 5;
            this.pendingLevelUps = this.pendingLevelUps + 1;
        }

    }

    public int getLevel() {
        return this.level;
    }

    public int getXpToNextLevel() {
        return this.xpToNextLevel;
    }

    public boolean hasPendingLevelUp() {
        return this.pendingLevelUps > 0;
    }

    public void consumeLevelUp() {
        this.pendingLevelUps = this.pendingLevelUps - 1;
    }

    public TextureRegion getSprite() {
        return this.sprite;
    }

    public Direction getLookingDirection() {
        return this.lookingDirection;
    }

    public void move(float delta) {
        float horizontalDirection = 0;
        float verticalDirection = 0;

        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            verticalDirection++;
            this.sprite = this.spriteSheet.getSprite(3, compteur);
            this.lookingDirection = Direction.UP;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            verticalDirection--;
            this.sprite = this.spriteSheet.getSprite(0, compteur);
            this.lookingDirection = Direction.DOWN;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            horizontalDirection--;
            this.sprite = this.spriteSheet.getSprite(1, compteur);
            this.lookingDirection = Direction.LEFT;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            horizontalDirection++;
            this.sprite = this.spriteSheet.getSprite(2, compteur);
            this.lookingDirection = Direction.RIGHT;
        }
        if (horizontalDirection == 0 && verticalDirection == 0)
            return;

        float movementSpeed = getSpeed();

        if (horizontalDirection != 0 && verticalDirection != 0)
            movementSpeed *= 0.70710678f;

        float horizontalMovement = horizontalDirection * movementSpeed * delta + remainingMovementX;
        float verticalMovement = verticalDirection * movementSpeed * delta + remainingMovementY;

        float horizontalDisplacement = horizontalMovement;
        float verticalDisplacement = verticalMovement;

        remainingMovementX = horizontalMovement - horizontalDisplacement;
        remainingMovementY = verticalMovement - verticalDisplacement;

        setPositionX(collisions.limitX(getPositionX() + horizontalDisplacement, (float) getSize()));
        setPositionY(collisions.limitY(getPositionY() + verticalDisplacement, (float) getSize()));

        animationTimer += delta;
        if (animationTimer >= 0.12f) {
            compteur += 1;
            animationTimer -= 0.12f;
        }

        if (compteur == 4) {
            compteur = 0;
        }
    }

    public void addCompanion(Companion companion) {
        this.team.add(companion);
    }

    public ArrayList<Companion> getTeam() {
        return this.team;
    }

    public void companion_placement(float delta) {
        for (int i = 0; i < team.size(); i++) {
            Companion companion = team.get(i);
            if (i == 0) {
                companion.update(delta, this.getPositionX() + 30, this.getPositionY() + 30);

            }
            if (i == 1) {
                companion.update(delta, this.getPositionX() - 30, this.getPositionY() + 30);

            }
            if (i == 2) {
                companion.update(delta, this.getPositionX() - 30, this.getPositionY() - 30);

            }
            if (i == 3) {
                companion.update(delta, this.getPositionX() + 30, this.getPositionY() - 30);

            }
        }

    }

    /** Same rule for fusions and combos: two different team members at max level that never joined before. */
    private boolean canJoin(Companion first, Companion second) {
        return first != second && team.contains(first) && team.contains(second)
                && first.getLevel() == Companion.MAX_LEVEL && second.getLevel() == Companion.MAX_LEVEL
                && !first.hasFused() && !second.hasFused();
    }

    FusionType eligibleFusion(Companion first, Companion second) {
        return canJoin(first, second) ? FusionType.between(first, second) : null;
    }

    ComboType eligibleCombo(Companion first, Companion second) {
        return canJoin(first, second) ? ComboType.between(first, second) : null;
    }

    void combine(Companion first, Companion second) {
        ComboType kind = eligibleCombo(first, second);
        if (kind != null) {
            combos.add(new SkillAttack(kind.skill, this, first.getAttackEnemies()));
            first.markFused();
            second.markFused();
        }
    }

    /** Permanent attacks unlocked by combos. */
    public List<Attack> getCombos() {
        return Collections.unmodifiableList(combos);
    }

    void fuse(Companion first, Companion second) {
        FusionType kind = eligibleFusion(first, second);
        if (kind != null) {
            fusions.add(new FusionAttack(kind, this));
            first.markFused();
            second.markFused();
        }
    }

    public List<FusionAttack> getFusions() {
        return Collections.unmodifiableList(fusions);
    }

    public void dispose() {
        for (FusionAttack fusion : fusions) {
            fusion.dispose();
        }
        fusions.clear();
        for (Attack combo : combos) {
            combo.dispose();
        }
        combos.clear();
        for (Companion companion : this.team) {
            companion.dispose();
        }
        this.team.clear();
        this.spriteSheet.dispose();
    }
}