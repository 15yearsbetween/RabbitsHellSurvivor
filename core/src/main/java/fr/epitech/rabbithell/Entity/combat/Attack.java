package fr.epitech.rabbithell.Entity.combat;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import fr.epitech.rabbithell.Entity.combat.keyword.Keyword;
import fr.epitech.rabbithell.Entity.enemy.Enemy;
import fr.epitech.rabbithell.graphics.SpriteSheet;

public abstract class Attack {
    private static final int ATTACK_FRAME_COUNT = 6;
    private final int damage;
    private final float lifetime;
    private final float cdr;
    private final int pierce;
    private float counter;

    private final Trainer trainer;
    private final double hitSize;
    private final ArrayList<AttackHit> hits;
    private final ArrayList<AttackHit> pendingHits = new ArrayList<>();
    private final SpriteSheet spriteSheet;
    private final int hitFrame;

    /** Compatibility constructor for attacks without a configured hit frame. */
    protected Attack(int damage, float lifetime, float cdr, int pierce, Trainer trainer,
            String imagePath, double hitSize) {
        this(damage, lifetime, cdr, pierce, trainer, imagePath, hitSize, 0);
    }

    protected Attack(int damage, float lifetime, float cdr, int pierce, Trainer trainer,
            String imagePath, double hitSize, int hitFrame) {
        this(damage, lifetime, cdr, pierce, trainer, imagePath, hitSize, hitFrame, ATTACK_FRAME_COUNT);
    }

    protected Attack(int damage, float lifetime, float cdr, int pierce, Trainer trainer,
            String imagePath, double hitSize, int hitFrame, int frameCount) {
        this.damage = damage;
        this.lifetime = lifetime;
        this.cdr = cdr;
        this.pierce = pierce;
        this.counter = 0;
        this.trainer = trainer;
        this.hitSize = hitSize;
        this.hits = new ArrayList<>();
        this.spriteSheet = SpriteSheet.verticalStrip(imagePath, frameCount);
        this.hitFrame = hitFrame;
        if ((hitFrame < 0) || (hitFrame >= spriteSheet.getRowCount())) {
            throw new IllegalArgumentException(hitFrame + " is not valid for " + imagePath
                    + ", please select one between 0 and " + (spriteSheet.getRowCount() - 1));
        }
    }

    /**
     * Returns null when no shot can be fired; the cooldown is only reset after a
     * shot.
     */
    protected abstract AttackHit createAttackHit();

    /**
     * Hits created when the cooldown is over. Most attacks create a single hit; behaviours such as
     * orbitals or fans override this to create several. An empty list means nothing could be fired.
     */
    protected List<AttackHit> createAttackHits() {
        AttackHit hit = createAttackHit();
        return hit == null ? List.of() : List.of(hit);
    }

    /** Adds a hit outside of the cooldown cycle (e.g. a puddle left by a projectile). */
    protected void addHit(AttackHit hit) {
        pendingHits.add(hit);
    }

    public void applyHits(List<Enemy> enemies) {
        for (AttackHit hit : hits) {
            hit.applyDamage(enemies, damage, pierce);
        }
    }

    public void applyHits(List<Enemy> enemies, float delta) {
        for (AttackHit hit : hits) {
            hit.applyDamage(enemies, damage, pierce, delta);
        }
    }

    protected SpriteSheet getSpriteSheet() {
        return this.spriteSheet;
    }

    protected double getHitSize() {
        return this.hitSize;
    }

    protected Trainer getTrainer() {
        return this.trainer;
    }

    /**
     * Keywords of this attack (element, reach, shape, rhythm, effects), for passive bonuses.
     * Only the element is written by hand; the rest comes from the attack's numbers and behaviour,
     * so the keywords stay right when an attack is rebalanced.
     */
    public final Set<Keyword> getKeywords() {
        Set<Keyword> keywords = EnumSet.noneOf(Keyword.class);
        keywords.add(getElement());
        keywords.add(getReach());
        keywords.addAll(getShapes());
        Keyword rhythm = Keyword.rhythm(getDamage(), getCdr(), isContinuous());
        if (rhythm != null) {
            keywords.add(rhythm);
        }
        keywords.addAll(getEffectKeywords());
        return keywords;
    }

    public final boolean hasKeyword(Keyword keyword) {
        return getKeywords().contains(keyword);
    }

    /** Element of the attack (Neutre for purely physical attacks). */
    protected abstract Keyword getElement();

    /** Corps à corps, Distance or Autour de soi. */
    protected abstract Keyword getReach();

    /** Projectile, Rayon, Zone... (empty for a plain melee strike). */
    protected abstract Set<Keyword> getShapes();

    /** True when the attack hurts by intervals (rays, auras, zones...). */
    protected abstract boolean isContinuous();

    /** Status effects the attack applies (empty by default). */
    protected Set<Keyword> getEffectKeywords() {
        return Set.of();
    }

    public int getDamage() {
        return this.damage;
    }

    public float getLifetime() {
        return this.lifetime;
    }

    public float getCdr() {
        return this.cdr;
    }

    public int getPierce() {
        return this.pierce;
    }

    public float getCounter() {
        return this.counter;
    }

    protected int getHitFrame() {
        return this.hitFrame;
    }

    public void update(float deltaTime) {
        Iterator<AttackHit> iterator = hits.iterator();
        while (iterator.hasNext()) {
            AttackHit hit = iterator.next();
            hit.update(deltaTime);
            if (hit.isFinished()) {
                iterator.remove();
            }
        }

        this.counter = this.counter - deltaTime;
        if (this.counter <= 0) {
            List<AttackHit> created = this.createAttackHits();
            if (!created.isEmpty()) {
                hits.addAll(created);
                this.counter = this.cdr;
            }
        }
        hits.addAll(pendingHits);
        pendingHits.clear();
    }

    /** Draws the hits that stand above the ground (projectiles, slashes...). */
    public void draw(Batch batch) {
        for (AttackHit hit : hits) {
            if (!hit.isOnGround()) {
                hit.draw(batch);
            }
        }
    }

    /** Draws the hits lying on the ground, before the entities so they appear underneath. */
    public void drawGround(Batch batch) {
        for (AttackHit hit : hits) {
            if (hit.isOnGround()) {
                hit.draw(batch);
            }
        }
    }

    public void dispose() {
        hits.clear();
        spriteSheet.dispose();
    }

    public void drawHitboxes(ShapeRenderer renderer) {
        for (AttackHit hit : hits) {
            hit.drawHitbox(renderer);
        }
    }
}
