package fr.epitech.rabbithell.Entity;

public abstract class Entity{
    private float positionX;
    private float positionY;
    private double size;

    public Entity(float positionX, float positionY, double size) {

        this.positionX = positionX;
        this.positionY = positionY;
        this.size = size;
    }
  
    public float getPositionX(){
        return this.positionX;
    }

    public float getPositionY(){
        return this.positionY;
    }

    public void setPositionX(float X){
        this.positionX = X;

    }

    public void setPositionY(float Y){
        this.positionY = Y;
    }


    public double getSize(){
        return this.size;
    }
}
