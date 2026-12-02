package fr.epitech.rabbithell.Entity.combat;

import fr.epitech.rabbithell.graphics.SpriteSheet;

public class MeleeHit extends AttackHit {
    private final Trainer trainer;
    private final float distance;

    public MeleeHit(Trainer trainer, SpriteSheet spriteSheet, double size, float distance, float lifetime, int hitFrame) {
        super(trainer.getPositionX(), trainer.getPositionY(), spriteSheet, size, lifetime, hitFrame);
        this.trainer = trainer;
        this.distance = distance;
        followTrainer();
    }

    @Override
    protected void updatePosition(float delta) {
        followTrainer();
    }

    @Override
    protected float getRotation() {
        return trainer.getLookingDirection().getAngle();
    }

    private void followTrainer() {
        float centerX = trainer.getPositionX() + (float) trainer.getSize() / 2;
        float centerY = trainer.getPositionY() + (float) trainer.getSize() / 2;

        switch (trainer.getLookingDirection()) {
            case UP:
                centerY += distance;
                break;
            case DOWN:
                centerY -= distance;
                break;
            case LEFT:
                centerX -= distance;
                break;
            case RIGHT:
                centerX += distance;
                break;
        }

        setPositionX(centerX - (float) getSize() / 2);
        setPositionY(centerY - (float) getSize() / 2);
    }
}