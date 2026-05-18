package sarisarirush;
import java.awt.*;
public abstract class GameEntity {
    private int x, y, width, height;

    public GameEntity(int x, int y, int w, int h) {
        this.x=x; this.y=y; this.width=w; this.height=h;
    }
    public abstract void draw(Graphics2D g2d);
    public abstract void update();
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public void setX(int x) { this.x=x; }
    public void setY(int y) { this.y=y; }
    public java.awt.Rectangle getBounds() {
        return new java.awt.Rectangle(x,y,width,height); }
}