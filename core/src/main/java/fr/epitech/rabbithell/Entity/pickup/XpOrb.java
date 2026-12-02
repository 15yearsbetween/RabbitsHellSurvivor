package fr.epitech.rabbithell.Entity.pickup;

import com.badlogic.gdx.graphics.g2d.TextureRegion;

import fr.epitech.rabbithell.Entity.combat.Trainer;

public class XpOrb extends Pickup {
    private int xpValue;

    public XpOrb(float positionX, float positionY, double size, TextureRegion sprite, int xpValue){
        super(positionX , positionY, size , sprite);
        this.xpValue = xpValue;
    }

    @Override 
    public void apply(Trainer trainer) {
        trainer.addXp(this.xpValue);
    }





}