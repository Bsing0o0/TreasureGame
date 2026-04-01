package entities;

import main.Monster;

public class TrainerNpc extends Entity {

    public final String name;
    public final String introText;
    public final int viewDistanceTiles;
    public final Monster partner;
    public boolean defeated;

    public TrainerNpc(String name, String introText, int worldX, int worldY, String direction, int viewDistanceTiles,
            Monster partner) {
        this.name = name;
        this.introText = introText;
        this.worldX = worldX;
        this.worldY = worldY;
        this.direction = direction;
        this.viewDistanceTiles = viewDistanceTiles;
        this.partner = partner;
        this.defeated = false;
    }
}
