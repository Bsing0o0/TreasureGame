package entities;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class Entity {
	
	public int worldX, worldY;
	public int screenX, screenY;
	public int speed;
	public Rectangle solidArea = new Rectangle(8, 16, 32, 32);
	public boolean collisionOn = false;

	
	public BufferedImage up1, up2, down1, down2, left1, left2, right1, right2;
	public String direction;
	
	public int spritecounter = 0;
	public int spritenum = 1;
}
