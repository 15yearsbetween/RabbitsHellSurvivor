package fr.epitech.rabbithell.Entity.pickup;

import com.badlogic.gdx.graphics.g2d.TextureRegion;

import fr.epitech.rabbithell.Entity.Entity;
import fr.epitech.rabbithell.Entity.combat.Trainer;

public abstract class Pickup extends Entity {
    private TextureRegion sprite;

    public Pickup(float positionX, float positionY, double size, TextureRegion sprite) {
        super(positionX, positionY, size);
        this.sprite = sprite;
    }

    public TextureRegion getSprite() {
        return this.sprite;
    }

    public abstract void apply(Trainer trainer);

    

    public void dispose() {

    }

}
