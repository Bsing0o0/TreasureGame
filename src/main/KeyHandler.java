package main;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KeyHandler implements KeyListener{
	
	public boolean upPressed, downPressed, leftPressed,rightPressed;
	private boolean upTyped, downTyped;
	private boolean confirmPressed, confirmTyped;
	private boolean mapTogglePressed, mapToggleTyped;

	@Override
	public void keyTyped(KeyEvent e) {	
	}

	@Override
	public void keyPressed(KeyEvent e) {
		
		int code = e.getKeyCode();
		if(code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
			if(!upPressed) {
				upTyped = true;
			}
			upPressed= true;
		}
		if(code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
			if(!downPressed) {
				downTyped = true;
			}
			downPressed = true;
		}
		if(code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) {
			leftPressed = true;
		}
		if(code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) {
			rightPressed = true;
		}
		if(code == KeyEvent.VK_ENTER || code == KeyEvent.VK_Z || code == KeyEvent.VK_SPACE) {
			if(!confirmPressed) {
				confirmTyped = true;
			}
			confirmPressed = true;
		}
		if(code == KeyEvent.VK_M) {
			if(!mapTogglePressed) {
				mapToggleTyped = true;
			}
			mapTogglePressed = true;
		}
		
	}

	@Override
	public void keyReleased(KeyEvent e) {
		
		int code = e.getKeyCode();
		if(code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
			upPressed= false;
		}
		if(code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
			downPressed = false;
		}
		if(code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) {
			leftPressed = false;
		}
		if(code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) {
			rightPressed = false;
		}
		if(code == KeyEvent.VK_ENTER || code == KeyEvent.VK_Z || code == KeyEvent.VK_SPACE) {
			confirmPressed = false;
		}
		if(code == KeyEvent.VK_M) {
			mapTogglePressed = false;
		}
		
		
	}

	public boolean consumeUpPress() {
		if(upTyped) {
			upTyped = false;
			return true;
		}
		return false;
	}

	public boolean consumeDownPress() {
		if(downTyped) {
			downTyped = false;
			return true;
		}
		return false;
	}

	public boolean consumeConfirmPress() {
		if(confirmTyped) {
			confirmTyped = false;
			return true;
		}
		return false;
	}

	public boolean consumeMapTogglePress() {
		if(mapToggleTyped) {
			mapToggleTyped = false;
			return true;
		}
		return false;
	}
	
	

}
