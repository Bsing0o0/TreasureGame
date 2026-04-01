package main;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JPanel;

import entities.character;

public class gamepanel  extends JPanel implements Runnable{
	
	//screen settings
	final int orignalTileSize = 16; // 16 * 16 tiles
	final int scale  = 3;
	
	// pixel sizes
	public final int tileSize = orignalTileSize*scale;  // 48 tiles
	public final int maxScreenCol = 16;
	public final int maxScreenRow = 12;
	public final int screenWidth = tileSize*maxScreenCol; // 768 pixels
	public final int screenHeight = tileSize * maxScreenRow; // 576 pixels

	// world settings
	public final int maxWorldCol = 50;
	public final int maxWorldRow = 30;
	
	
	//FPS
	public final int FPS = 60;
	
	public KeyHandler keyH = new KeyHandler();
	Thread gameThread;
	public TileManager tileM = new TileManager(this);
	public CollisionChecker cChecker = new CollisionChecker(this);
	public NpcManager npcM = new NpcManager(this);
	public EncounterSystem encounterSystem = new EncounterSystem(this);
	public BattleSystem battleSystem = new BattleSystem(this);
	public GameState gameState = GameState.OVERWORLD;
	character Character = new character(this, keyH);// Starts the game class;

	private String topMessage = "";
	private int topMessageFrames = 0;
	private int trainerSightCooldown = 0;
	
	public gamepanel() {
		
		this.setPreferredSize( new Dimension(screenWidth, screenHeight));
		this.setBackground(new Color(22, 30, 38));
		this.setDoubleBuffered(true);
		this.addKeyListener(keyH);
		this.setFocusable(true);
		
	}
	
	public void startGameThread() {
		gameThread = new Thread(this);
		gameThread.start();
	}
// Sleep method
	@Override
/*	public void run() {
		
		double drawInterval = 1000000000/FPS;
		double nextDrawTime = System.nanoTime()+ drawInterval;
		while(gameThread !=  null) {			
			
			
			update();
			
			
			
			repaint();
			
			double remainingTime = nextDrawTime - System.nanoTime();
			remainingTime  =  remainingTime/1000000;
			
			if(remainingTime < 0) {
				
				remainingTime = 0;
			}
			try {
				Thread.sleep((long) remainingTime);
				
				nextDrawTime += drawInterval;
			
				
			} catch (InterruptedException e) {
				
				
				e.printStackTrace();
			}
			
		}
	}*/
	
	//  Delta method//
	public void run() {
		
		double drawInterval = 1000000000/FPS;
		double delta = 0;
		long lastTime = System.nanoTime();
		long currentTime;
		long timer = 0;
		int drawCount = 0;
		
		while(gameThread !=  null) {
			
			currentTime = System.nanoTime();
			delta += (currentTime - lastTime ) / drawInterval;
			timer += (currentTime - lastTime);
			lastTime = currentTime;
			
			if(delta >= 1) {
				
			
			update();
			
			
			repaint();
			delta--;
			drawCount++;
			}
			
			if (timer>= 1000000000) {
				
				System.out.println("FPS: "+ drawCount );
				drawCount = 0;
				timer = 0;
			}
		}
		
	}
	public void update() {
		if(topMessageFrames > 0) {
			topMessageFrames--;
			if(topMessageFrames == 0) {
				topMessage = "";
			}
		}

		if(trainerSightCooldown > 0) {
			trainerSightCooldown--;
		}

		if(keyH.consumeMapTogglePress() && gameState == GameState.OVERWORLD) {
			tileM.toggleMap();
			showTopMessage(tileM.isTownMap() ? "Entered town map" : "Entered route map");
		}

		if(gameState == GameState.OVERWORLD) {
			Character.update();

			if(trainerSightCooldown == 0) {
				entities.TrainerNpc spottingTrainer = npcM.getTrainerWhoSpottedPlayer(Character);
				if(spottingTrainer != null) {
					battleSystem.startTrainerBattle(spottingTrainer);
					gameState = GameState.BATTLE;
					trainerSightCooldown = FPS;
					return;
				}
			}

			Monster wild = encounterSystem.tryTriggerWildEncounter(Character, Character.didMoveThisFrame);
			if(wild != null) {
				battleSystem.startWildBattle(wild);
				gameState = GameState.BATTLE;
			}
		}
		else if(gameState == GameState.BATTLE) {
			battleSystem.update();
			if(battleSystem.shouldReturnToOverworld()) {
				if(battleSystem.isTrainerBattle() && battleSystem.wasPlayerVictory() && battleSystem.getTrainer() != null) {
					battleSystem.getTrainer().defeated = true;
					showTopMessage(battleSystem.getTrainer().name + " was defeated.");
				}
				gameState = GameState.OVERWORLD;
			}
		}
	}
	public void paintComponent(Graphics g) {
		
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D)g;

		if(gameState == GameState.OVERWORLD) {
			tileM.draw(g2, Character);
			npcM.draw(g2, Character);
			Character.draw(g2);

			g2.setColor(new Color(0, 0, 0, 170));
			g2.fillRoundRect(12, 12, 360, 86, 16, 16);
			g2.setColor(Color.WHITE);
			g2.setFont(new Font("SansSerif", Font.BOLD, 14));
			g2.drawString("Move: WASD/Arrows  Confirm: Enter", 24, 36);
			g2.drawString("Grass = wild battles | Red NPC = trainer", 24, 56);
			g2.drawString("Press M to swap Route/Town maps", 24, 76);

			if(!topMessage.isEmpty()) {
				g2.setColor(new Color(26, 47, 74, 220));
				g2.fillRoundRect(140, screenHeight - 84, screenWidth - 280, 50, 14, 14);
				g2.setColor(Color.WHITE);
				g2.setFont(new Font("SansSerif", Font.BOLD, 18));
				g2.drawString(topMessage, 160, screenHeight - 52);
			}
		}
		else if(gameState == GameState.BATTLE) {
			battleSystem.draw(g2);
		}

		g2.dispose();
	}

	public void showTopMessage(String message) {
		topMessage = message;
		topMessageFrames = FPS * 2;
	}
}