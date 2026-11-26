import java.awt.Graphics;
import java.awt.Rectangle;

public abstract class GameObject {
    protected int x;
    protected int y;
    protected int size;

    
    public GameObject(int x, int y, int size) {
        this.x = x;
        this.y = y;
        this.size = size;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, size, size);
    }
    public void setX(int x) {
    		this.x=x;
    }
    public void setY(int y) {
		this.y=y;
    }
    public void setSize(int size) {
		this.size=size;
    }
    
    
    public int getX() {
        return x;
    }
    public int getY() {
        return y;
    }
    public int getSize() {
        return size;
    }
    public abstract void draw(Graphics g);
}
