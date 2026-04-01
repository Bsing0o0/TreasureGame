package main;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

import entities.TrainerNpc;
import entities.character;

public class NpcManager {

    private final gamepanel gp;
    private final List<TrainerNpc> trainers = new ArrayList<TrainerNpc>();

    public NpcManager(gamepanel gp) {
        this.gp = gp;
        loadTrainers();
    }

    private void loadTrainers() {
        trainers.add(new TrainerNpc(
                "Trainer Mia",
                "I train in these routes every day!",
                gp.tileSize * 11,
                gp.tileSize * 8,
                "down",
                6,
                MonsterFactory.createTrainerMon(0)));

        trainers.add(new TrainerNpc(
                "Scout Reno",
                "My partner can spot challengers from far away!",
                gp.tileSize * 27,
                gp.tileSize * 16,
                "left",
                7,
                MonsterFactory.createTrainerMon(1)));
    }

    public void checkPlayerCollision(character player) {
        Rectangle nextRect = getNextPlayerRect(player);
        for (TrainerNpc trainer : trainers) {
            if (trainer.defeated) {
                continue;
            }

            Rectangle trainerRect = new Rectangle(trainer.worldX + 8, trainer.worldY + 8,
                    gp.tileSize - 16, gp.tileSize - 16);
            if (nextRect.intersects(trainerRect)) {
                player.collisionOn = true;
                return;
            }
        }
    }

    private Rectangle getNextPlayerRect(character player) {
        int nextX = player.worldX;
        int nextY = player.worldY;

        if ("up".equals(player.direction)) {
            nextY -= player.speed;
        } else if ("down".equals(player.direction)) {
            nextY += player.speed;
        } else if ("left".equals(player.direction)) {
            nextX -= player.speed;
        } else if ("right".equals(player.direction)) {
            nextX += player.speed;
        }

        return new Rectangle(nextX + player.solidArea.x, nextY + player.solidArea.y,
                player.solidArea.width, player.solidArea.height);
    }

    public TrainerNpc getTrainerWhoSpottedPlayer(character player) {
        int playerCol = player.worldX / gp.tileSize;
        int playerRow = player.worldY / gp.tileSize;

        for (TrainerNpc trainer : trainers) {
            if (trainer.defeated) {
                continue;
            }

            int trainerCol = trainer.worldX / gp.tileSize;
            int trainerRow = trainer.worldY / gp.tileSize;

            if ("up".equals(trainer.direction) && playerCol == trainerCol && playerRow < trainerRow) {
                int distance = trainerRow - playerRow;
                if (distance <= trainer.viewDistanceTiles && hasLineOfSight(trainerCol, trainerRow, playerCol, playerRow)) {
                    return trainer;
                }
            }

            if ("down".equals(trainer.direction) && playerCol == trainerCol && playerRow > trainerRow) {
                int distance = playerRow - trainerRow;
                if (distance <= trainer.viewDistanceTiles && hasLineOfSight(trainerCol, trainerRow, playerCol, playerRow)) {
                    return trainer;
                }
            }

            if ("left".equals(trainer.direction) && playerRow == trainerRow && playerCol < trainerCol) {
                int distance = trainerCol - playerCol;
                if (distance <= trainer.viewDistanceTiles && hasLineOfSight(trainerCol, trainerRow, playerCol, playerRow)) {
                    return trainer;
                }
            }

            if ("right".equals(trainer.direction) && playerRow == trainerRow && playerCol > trainerCol) {
                int distance = playerCol - trainerCol;
                if (distance <= trainer.viewDistanceTiles && hasLineOfSight(trainerCol, trainerRow, playerCol, playerRow)) {
                    return trainer;
                }
            }
        }

        return null;
    }

    private boolean hasLineOfSight(int fromCol, int fromRow, int toCol, int toRow) {
        int stepCol = Integer.compare(toCol, fromCol);
        int stepRow = Integer.compare(toRow, fromRow);

        int col = fromCol + stepCol;
        int row = fromRow + stepRow;

        while (col != toCol || row != toRow) {
            int tileId = gp.tileM.getTileAtTile(col, row);
            if (gp.tileM.isBlockedTile(tileId)) {
                return false;
            }
            col += stepCol;
            row += stepRow;
        }

        return true;
    }

    public void draw(Graphics2D g2, character player) {
        for (TrainerNpc trainer : trainers) {
            int screenX = trainer.worldX - player.worldX + player.screenX;
            int screenY = trainer.worldY - player.worldY + player.screenY;

            if (screenX < -gp.tileSize || screenY < -gp.tileSize
                    || screenX > gp.screenWidth || screenY > gp.screenHeight) {
                continue;
            }

            if (trainer.defeated) {
                g2.setColor(new Color(120, 120, 120));
            } else {
                g2.setColor(new Color(219, 88, 72));
            }

            g2.fillRoundRect(screenX + 8, screenY + 4, gp.tileSize - 16, gp.tileSize - 8, 10, 10);
        }
    }
}
