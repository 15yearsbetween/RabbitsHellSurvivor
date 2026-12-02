package fr.epitech.rabbithell.Entity.combat;

public enum Direction {
    UP(90f),
    DOWN(270f),
    LEFT(180f),
    RIGHT(0f);

    private final float angle;

    Direction(float angle) {
        this.angle = angle;
    }

    public float getAngle() {
        return angle;
    }
}