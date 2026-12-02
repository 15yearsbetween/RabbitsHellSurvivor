package fr.epitech.rabbithell.Entity.enemy;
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
        float horizontal = target.getPositionX() - getPositionX();
        float vertical = target.getPositionY() - getPositionY();
        float distance = (float) Math.sqrt(horizontal * horizontal + vertical * vertical);
        if (distance > 0) {
            setPositionX(getPositionX()+ horizontal / distance * getSpeed() * deltaTime);
            setPositionY(getPositionY() + vertical / distance * getSpeed() * deltaTime);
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
