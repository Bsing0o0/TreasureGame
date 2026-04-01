package main;

import java.awt.Color;
import java.awt.Graphics2D;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

import entities.character;

public class TileManager {

    public static final int TILE_FLOOR = 0;
    public static final int TILE_WALL = 1;
    public static final int TILE_GRASS = 2;

    private final gamepanel gp;
    private final int[][] worldMap;
    private String currentMapPath = "/maps/route01.txt";

    public TileManager(gamepanel gp) {
        this.gp = gp;
        this.worldMap = new int[gp.maxWorldCol][gp.maxWorldRow];
        loadMap(currentMapPath);
    }

    private void clearWorld() {
        for (int col = 0; col < gp.maxWorldCol; col++) {
            for (int row = 0; row < gp.maxWorldRow; row++) {
                if (col == 0 || row == 0 || col == gp.maxWorldCol - 1 || row == gp.maxWorldRow - 1) {
                    worldMap[col][row] = TILE_WALL;
                } else {
                    worldMap[col][row] = TILE_FLOOR;
                }
            }
        }
    }

    public void loadMap(String mapPath) {
        clearWorld();

        InputStream input = getClass().getResourceAsStream(mapPath);
        if (input == null) {
            // Keep fallback world if file cannot be found.
            currentMapPath = mapPath;
            return;
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input))) {
            String line;
            int row = 0;
            while ((line = reader.readLine()) != null && row < gp.maxWorldRow) {
                for (int col = 0; col < line.length() && col < gp.maxWorldCol; col++) {
                    char ch = line.charAt(col);
                    if (ch == '#') {
                        worldMap[col][row] = TILE_WALL;
                    } else if (ch == 'G') {
                        worldMap[col][row] = TILE_GRASS;
                    } else {
                        worldMap[col][row] = TILE_FLOOR;
                    }
                }
                row++;
            }
            currentMapPath = mapPath;
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void toggleMap() {
        if ("/maps/route01.txt".equals(currentMapPath)) {
            loadMap("/maps/town01.txt");
        } else {
            loadMap("/maps/route01.txt");
        }
    }

    public boolean isTownMap() {
        return "/maps/town01.txt".equals(currentMapPath);
    }

    public int getTileAtWorld(int worldX, int worldY) {
        int col = worldX / gp.tileSize;
        int row = worldY / gp.tileSize;

        if (col < 0 || row < 0 || col >= gp.maxWorldCol || row >= gp.maxWorldRow) {
            return TILE_WALL;
        }

        return worldMap[col][row];
    }

    public int getTileAtTile(int col, int row) {
        if (col < 0 || row < 0 || col >= gp.maxWorldCol || row >= gp.maxWorldRow) {
            return TILE_WALL;
        }
        return worldMap[col][row];
    }

    public boolean isBlockedTile(int tileId) {
        return tileId == TILE_WALL;
    }

    public boolean isGrassTile(int tileId) {
        return tileId == TILE_GRASS;
    }

    public void draw(Graphics2D g2, character player) {
        for (int col = 0; col < gp.maxWorldCol; col++) {
            for (int row = 0; row < gp.maxWorldRow; row++) {
                int worldX = col * gp.tileSize;
                int worldY = row * gp.tileSize;

                int screenX = worldX - player.worldX + player.screenX;
                int screenY = worldY - player.worldY + player.screenY;

                if (screenX < -gp.tileSize || screenY < -gp.tileSize
                        || screenX > gp.screenWidth || screenY > gp.screenHeight) {
                    continue;
                }

                int tileId = worldMap[col][row];
                if (tileId == TILE_WALL) {
                    g2.setColor(new Color(48, 66, 84));
                } else if (tileId == TILE_GRASS) {
                    g2.setColor(new Color(79, 153, 70));
                } else {
                    g2.setColor(new Color(198, 182, 130));
                }

                g2.fillRect(screenX, screenY, gp.tileSize, gp.tileSize);
            }
        }
    }
}
