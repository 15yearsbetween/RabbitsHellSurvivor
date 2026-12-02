package fr.epitech.rabbithell.collision;

import fr.epitech.rabbithell.Entity.Entity;
import fr.epitech.rabbithell.Entity.enemy.Enemy;
import com.badlogic.gdx.math.Rectangle;

public class CollisionManager {
    private float mapSize;
    private float borderSize;

    
    private float hitboxReductionX = 25;
    private float hitboxReductionY = 10;

    public CollisionManager(){
        borderSize = 430;
        mapSize = 8192;
    }

    public float limitX(float WantedX, float width){
        if (WantedX < this.borderSize){
            return this.borderSize ;
        }
        else if (WantedX > this.mapSize - this.borderSize - width){
            return this.mapSize - this.borderSize - width ;
        }
        else{
            return WantedX;
        }
    }

    public float limitY(float WantedY, float height){
        if (WantedY < this.borderSize){
            return this.borderSize ;
        }
        else if (WantedY > this.mapSize - this.borderSize - height){
            return this.mapSize - this.borderSize - height ;
        }
        else{
            return WantedY;
        }
    }

    public boolean overlaps(Entity a, Entity b){
        if (a instanceof Enemy enemy) {
            Rectangle bounds = enemy.getHitbox();
            if (b instanceof Enemy otherEnemy) {
                return bounds.overlaps(otherEnemy.getHitbox());
            }
            return enemy.overlapsHitbox(b.getPositionX() + hitboxReductionX / 2f,
                    b.getPositionY() + hitboxReductionY / 2f,
                    (float) b.getSize() - hitboxReductionX, (float) b.getSize() - hitboxReductionY);
        }
        if (b instanceof Enemy enemy) {
            return enemy.overlapsHitbox(a.getPositionX() + hitboxReductionX / 2f,
                    a.getPositionY() + hitboxReductionY / 2f,
                    (float) a.getSize() - hitboxReductionX, (float) a.getSize() - hitboxReductionY);
        }
        if ((a.getPositionX()+hitboxReductionX/2<b.getPositionX()+b.getSize()) && (a.getPositionX()+a.getSize()-hitboxReductionX/2>b.getPositionX()) && (a.getPositionY()+hitboxReductionY/2<b.getPositionY()+b.getSize()) && (a.getPositionY()+a.getSize()-hitboxReductionY/2>b.getPositionY())){
            return true;
        }
        else{
            return false;
        }
    }
}

