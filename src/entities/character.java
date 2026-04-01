package entities;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import main.KeyHandler;
import main.gamepanel;

public class character extends Entity{
	
	gamepanel gp;
	KeyHandler KeyH;
	public boolean didMoveThisFrame;
	
	public character(gamepanel gp, KeyHandler KeyH) {
	
	this.gp = gp;
	this.KeyH = KeyH;
	
	setDefaultValue();
	getPlayerImage();
	}
	// giving player speed
	public void setDefaultValue() {
		
		worldX = gp.tileSize * 4;
		worldY = gp.tileSize * 4;
		screenX = gp.screenWidth / 2 - (gp.tileSize / 2);
		screenY = gp.screenHeight / 2 - (gp.tileSize / 2);
		speed = 4;
		direction = "down";
	}
	public void getPlayerImage() {
	    try {
	        down1 = ImageIO.read(getClass().getResourceAsStream("/Player/down1.png"));
	        down2 = ImageIO.read(getClass().getResourceAsStream("/Player/down2.png"));
	        up1 = ImageIO.read(getClass().getResourceAsStream("/Player/up1.png"));
	        up2 = ImageIO.read(getClass().getResourceAsStream("/Player/up2.png"));
	        left1 = ImageIO.read(getClass().getResourceAsStream("/Player/left1.png"));
	        left2 = ImageIO.read(getClass().getResourceAsStream("/Player/left2.png"));
	        right1 = ImageIO.read(getClass().getResourceAsStream("/Player/right1.png"));
	        right2 = ImageIO.read(getClass().getResourceAsStream("/Player/right2.png"));
	    } catch (IOException | IllegalArgumentException e) {
	        e.printStackTrace();
	    }
	}
	public void update() {
		didMoveThisFrame = false;
		collisionOn = false;

		if(KeyH.upPressed == true || KeyH.downPressed == true || KeyH.leftPressed == true || KeyH.rightPressed == true ) {
			
			if(KeyH.upPressed == true) {
				
				direction = "up";
			}
			else if(KeyH.downPressed == true) {
				
				direction = "down";
			}
			else if(KeyH.leftPressed == true) {
				
				direction = "left";
			}
			else if(KeyH.rightPressed == true) {
				
				direction = "right";
			}

			gp.cChecker.checkTile(this);
			gp.npcM.checkPlayerCollision(this);

			if(collisionOn == false) {
				if("up".equals(direction)) {
					worldY -= speed;
				}
				else if("down".equals(direction)) {
					worldY += speed;
				}
				else if("left".equals(direction)) {
					worldX -= speed;
				}
				else if("right".equals(direction)) {
					worldX += speed;
				}
				didMoveThisFrame = true;
			}

			spritecounter++;
			if (spritecounter  >  30 ) {
				if(spritenum == 1) {
					
					spritenum = 2;
				}
				else if (spritenum == 2) {
					
					spritenum = 1;
				}
				spritecounter = 0;
			}
		}
	}
	public void draw(Graphics2D g2) {

		BufferedImage image = null;
		
		switch (direction) {
		
	    case "up":
	    	
	    	if( spritenum == 1) {
	    		
	    		image = up1;
	    	}
	    	if( spritenum == 2) {
	    		
	    		image = up2;
	    	}
	        break;
	    case "down":
	    	
	    	if( spritenum == 1) {
	    		
	    		image = down1;
	    	}
	    	if( spritenum == 2) {
	    		
	    		image = down2;
	    	}
	        break;
	    case "left":
	    	
	    	if( spritenum == 1) {
	    		
	    		image = left1;
	    	}
	    	if( spritenum == 2) {
	    		
	    		image = left2;
	    	}
	        break;
	    case "right":
	    	
	    	if( spritenum == 1) {
	    		
	    		image = right1;
	    	}
	    	if( spritenum == 2) {
	    		
	    		image = right2;
	    	}
	        break;
	}
		
		if(image != null) {
			g2.drawImage(image, screenX, screenY, gp.tileSize, gp.tileSize, null);
		}
		else {
			g2.setColor(Color.CYAN);
			g2.fillRect(screenX, screenY, gp.tileSize, gp.tileSize);
		}
	}
}
