package fr.epitech.rabbithell.Entity;

public abstract class LivingEntity extends Entity {
    private int hp;
    private int speed;
    private String name;
    private float hp_act;

    public LivingEntity(float positionX, float positionY, double size, int hp, int speed, String name) {

        super(positionX, positionY, size);
        this.hp = hp;
        this.speed = speed;
        this.name = name;
        this.hp_act = hp;

    }

    public int getHp() {
        return this.hp;
    }

    public int getSpeed() {
        return this.speed;
    }

    public String getName() {
        return this.name;
    }

    public float getHp_act() {
        return this.hp_act;
    }

    public void takeDamage(int damage, float delta) {
        this.hp_act = this.hp_act - damage * delta;

    }

    public void takeDamage(int damage) {
        this.hp_act = Math.max(0, this.hp_act - damage);
    }

    public boolean isDead() {
        return this.hp_act <= 0;
    }

    public void increaseSpeed(int amount) {
        this.speed = this.speed + amount;
    }

    public void increaseMaxHp(int amount) {
        this.hp = this.hp + amount;
        this.hp_act = this.hp_act + amount;
    }

    public void heal(float amount) {
        this.hp_act = this.hp_act + amount;
        if (this.hp_act > this.hp) {
            this.hp_act = this.hp;
        }
    }
}
