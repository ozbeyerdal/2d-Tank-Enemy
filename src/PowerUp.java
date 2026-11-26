import java.awt.Color;
import java.awt.Graphics;

public class PowerUp extends GameObject {
    private PowerUpType type;

    public PowerUp(int x, int y, PowerUpType type) {
        super(x, y, 28);
        this.type = type;
    }

    public PowerUpType getType() {
        return type;
    }

    public void draw(Graphics g) {
        if (type == PowerUpType.EXTRA_LIFE) {
            g.setColor(Color.GREEN);
            g.fillOval(x, y, size, size);
            g.setColor(Color.BLACK);
            g.drawString("1UP",x+10, y+20);
        }
        else if (type == PowerUpType.STAR) {
            g.setColor(Color.YELLOW);
            g.fillOval(x, y, size, size);
            g.setColor(Color.BLACK);
            g.drawString("*",x+10,y+20);
        }
        else if (type == PowerUpType.BOMB) {
            g.setColor(Color.ORANGE);
            g.fillOval(x, y, size, size);
            g.setColor(Color.BLACK);
            g.drawString("B",x+10, y+20);
        }
        else if (type == PowerUpType.CLOCK) {
            g.setColor(Color.CYAN);
            g.fillOval(x, y, size, size);
            g.setColor(Color.BLACK);
            g.drawString("C",x+10,y+20);
        }
        else if (type == PowerUpType.SHOVEL) {
            g.setColor(Color.LIGHT_GRAY);
            g.fillOval(x, y, size, size);
            g.setColor(Color.BLACK);
            g.drawString("S",x+10,y+20);
        }
        else if (type == PowerUpType.SHIELD) {
            g.setColor(Color.WHITE);
            g.fillOval(x, y, size, size);
            g.setColor(Color.BLACK);
            g.drawString("SH", x+10, y+20);
        }
    }
}
