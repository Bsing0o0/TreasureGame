package main;

import entities.character;

public class CollisionChecker {

    private final gamepanel gp;

    public CollisionChecker(gamepanel gp) {
        this.gp = gp;
    }

    public void checkTile(character player) {
        int leftWorldX = player.worldX + player.solidArea.x;
        int rightWorldX = player.worldX + player.solidArea.x + player.solidArea.width;
        int topWorldY = player.worldY + player.solidArea.y;
        int bottomWorldY = player.worldY + player.solidArea.y + player.solidArea.height;

        int nextLeftX = leftWorldX;
        int nextRightX = rightWorldX;
        int nextTopY = topWorldY;
        int nextBottomY = bottomWorldY;

        if ("up".equals(player.direction)) {
            nextTopY -= player.speed;
        } else if ("down".equals(player.direction)) {
            nextBottomY += player.speed;
        } else if ("left".equals(player.direction)) {
            nextLeftX -= player.speed;
        } else if ("right".equals(player.direction)) {
            nextRightX += player.speed;
        }

        int tile1 = gp.tileM.getTileAtWorld(nextLeftX, nextTopY);
        int tile2 = gp.tileM.getTileAtWorld(nextRightX, nextTopY);
        int tile3 = gp.tileM.getTileAtWorld(nextLeftX, nextBottomY);
        int tile4 = gp.tileM.getTileAtWorld(nextRightX, nextBottomY);

        player.collisionOn = gp.tileM.isBlockedTile(tile1)
                || gp.tileM.isBlockedTile(tile2)
                || gp.tileM.isBlockedTile(tile3)
                || gp.tileM.isBlockedTile(tile4);
    }
}
