package fr.epitech.rabbithell.Entity.enemy;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import java.util.Locale;
import fr.epitech.rabbithell.Entity.LivingEntity;
import fr.epitech.rabbithell.Entity.combat.Trainer;
import fr.epitech.rabbithell.graphics.SpriteSheet;

public class Enemy extends LivingEntity {
    private final boolean boss;
    private float hitboxWidthRatio;
    private float hitboxHeightRatio;
    private float hitboxOffsetXRatio;
    private float hitboxOffsetYRatio;
    private final Rectangle hitbox = new Rectangle();
    private SpriteSheet spriteSheet;
    private TextureRegion sprite;
    private int contactdamage;
    private Trainer target;
    private int frame = 0;
    private float animationTimer = 0;
    private int direction = 0;

    // Status effects applied by attacks (see AttackEffect). Bosses resist stun and knockback.
    private static final float BOSS_MIN_SLOW = 0.75f;
    private static final float KNOCKBACK_DECAY = 8f;
    private static final Color BURN_TINT = new Color(1f, 0.62f, 0.45f, 1f);
    private static final Color SLOW_TINT = new Color(0.62f, 0.8f, 1f, 1f);
    private static final Color STUN_TINT = new Color(1f, 1f, 0.45f, 1f);
    private float burnDamagePerSecond;
    private float burnTime;
    private float slowFactor = 1f;
    private float slowTime;
    private float stunTime;
    private float knockbackX;
    private float knockbackY;

    public Enemy(int positionX, int positionY, double size, int hp, int speed, String name, int contactdamage, Trainer target, SpriteSheet spriteSheet){
        this(positionX, positionY, size, hp, speed, name, contactdamage, target, spriteSheet, false);
    }

    public Enemy(int positionX, int positionY, double size, int hp, int speed, String name, int contactdamage,
            Trainer target, SpriteSheet spriteSheet, boolean boss) {
        super(positionX, positionY, size, hp, speed, name);
        this.boss = boss;
        switch (name.toLowerCase(Locale.ROOT)) {
            case "lapereau":
                setHitboxRatios(0.52f, 0.53f, 0.25f, 0.09f);
                break;
            case "lapin à crocs":
                setHitboxRatios(0.57f, 0.60f, 0.24f, 0.04f);
                break;
            case "lièvre enragé":
                setHitboxRatios(0.54f, 0.64f, 0.27f, 0.03f);
                break;
            case "lapin-tonneau":
                setHitboxRatios(0.73f, 0.63f, 0.12f, 0.01f);
                break;
            case "comte lapinou":
                setHitboxRatios(0.68f, 0.65f, 0.18f, 0.01f);
                break;
            case "lapin cuirassé":
                setHitboxRatios(0.71f, 0.64f, 0.15f, 0.01f);
                break;
            case "reine des garennes":
                setHitboxRatios(0.68f, 0.65f, 0.21f, 0.01f);
                break;
            default:
                setHitboxRatios(1f, 1f, 0f, 0f);
                break;
        }
        this.contactdamage = contactdamage;
        this.target = target;
        this.spriteSheet = spriteSheet;
        this.sprite = spriteSheet.getSprite(0, 1);
   }

    /** Burns the enemy: {@code damagePerSecond} for {@code duration} seconds (the strongest burn wins). */
    public void applyBurn(float damagePerSecond, float duration) {
        burnDamagePerSecond = burnTime > 0 ? Math.max(burnDamagePerSecond, damagePerSecond) : damagePerSecond;
        burnTime = Math.max(burnTime, duration);
    }

    /** Multiplies the enemy's speed by {@code factor} for {@code duration} seconds. */
    public void applySlow(float factor, float duration) {
        float effective = boss ? Math.max(factor, BOSS_MIN_SLOW) : factor;
        slowFactor = slowTime > 0 ? Math.min(slowFactor, effective) : effective;
        slowTime = Math.max(slowTime, duration);
    }

    /** Stops the enemy for {@code duration} seconds. Bosses are immune. */
    public void applyStun(float duration) {
        if (!boss) {
            stunTime = Math.max(stunTime, duration);
        }
    }

    /** Pushes the enemy along (dx, dy) at {@code strength} units per second, slowing down quickly. Bosses are immune. */
    public void applyKnockback(float dx, float dy, float strength) {
        float length = (float) Math.sqrt(dx * dx + dy * dy);
        if (boss || length == 0) {
            return;
        }
        knockbackX = dx / length * strength;
        knockbackY = dy / length * strength;
    }

    /** Colour to draw the enemy with while an effect is active, or null. */
    public Color getStatusTint() {
        if (stunTime > 0) {
            return STUN_TINT;
        }
        if (burnTime > 0) {
            return BURN_TINT;
        }
        if (slowTime > 0) {
            return SLOW_TINT;
        }
        return null;
    }

    private float currentSpeedFactor() {
        if (stunTime > 0) {
            return 0f;
        }
        return slowTime > 0 ? slowFactor : 1f;
    }

    private void updateStatus(float delta) {
        if (burnTime > 0) {
            takeDamage(Math.round(burnDamagePerSecond), Math.min(delta, burnTime));
            burnTime -= delta;
        }
        slowTime = Math.max(0, slowTime - delta);
        stunTime = Math.max(0, stunTime - delta);
        if (knockbackX != 0 || knockbackY != 0) {
            setPositionX(getPositionX() + knockbackX * delta);
            setPositionY(getPositionY() + knockbackY * delta);
            float decay = (float) Math.exp(-KNOCKBACK_DECAY * delta);
            knockbackX *= decay;
            knockbackY *= decay;
            if (Math.abs(knockbackX) < 1f && Math.abs(knockbackY) < 1f) {
                knockbackX = 0;
                knockbackY = 0;
            }
        }
    }

    public boolean isBoss() {
        return boss;
    }

    public int getcontactDamage(){
        return this.contactdamage;
    }

    public TextureRegion getSprite(){
        return this.sprite;
    }

    private void setHitboxRatios(float width, float height, float offsetX, float offsetY) {
        hitboxWidthRatio = width;
        hitboxHeightRatio = height;
        hitboxOffsetXRatio = offsetX;
        hitboxOffsetYRatio = offsetY;
    }

    public Rectangle getHitbox() {
        float size = (float) getSize();
        float offsetX = hitboxOffsetXRatio;
        if (direction == 1) {
            offsetX = 1f - hitboxOffsetXRatio - hitboxWidthRatio;
        }
        float hitboxX = getPositionX() + offsetX * size;
        float hitboxY = getPositionY() + hitboxOffsetYRatio * size;
        float hitboxWidth = hitboxWidthRatio * size;
        float hitboxHeight = hitboxHeightRatio * size;
        return hitbox.set(hitboxX, hitboxY, hitboxWidth, hitboxHeight);
    }

    public boolean overlapsHitbox(float x, float y, float width, float height) {
        Rectangle bounds = getHitbox();
        return x < bounds.x + bounds.width && x + width > bounds.x
                && y < bounds.y + bounds.height && y + height > bounds.y;
    }

    public void update(float deltaTime){
        updateStatus(deltaTime);
        float horizontal = target.getPositionX() - getPositionX();
        float vertical = target.getPositionY() - getPositionY();
        float distance = (float) Math.sqrt(horizontal * horizontal + vertical * vertical);
        float speed = getSpeed() * currentSpeedFactor();
        if (distance > 0) {
            setPositionX(getPositionX()+ horizontal / distance * speed * deltaTime);
            setPositionY(getPositionY() + vertical / distance * speed * deltaTime);
            animationTimer += deltaTime;
            if (animationTimer >= 0.20f){
                frame += 1;
                animationTimer -= 0.20f;
            }
            if (frame == 2){
                frame = 0;
            }

            if (Math.abs(horizontal) > Math.abs(vertical)) {
                if (horizontal > 0){
                    direction = 1;
                } else {
                    direction = 0;
                }

            }   
            this.sprite = spriteSheet.getSprite(direction, frame); 
        }
    }



}
