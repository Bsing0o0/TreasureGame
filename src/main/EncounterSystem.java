package main;

import java.util.Random;

import entities.character;

public class EncounterSystem {

    private final gamepanel gp;
    private final Random random = new Random();

    private int encounterCooldownFrames = 0;
    public EncounterSystem(gamepanel gp) {
        this.gp = gp;
    }

    public Monster tryTriggerWildEncounter(character player, boolean movedThisFrame) {
        if (encounterCooldownFrames > 0) {
            encounterCooldownFrames--;
        }

        if (!movedThisFrame || encounterCooldownFrames > 0) {
            return null;
        }

        int centerX = player.worldX + gp.tileSize / 2;
        int centerY = player.worldY + gp.tileSize / 2;
        int standingTile = gp.tileM.getTileAtWorld(centerX, centerY);

        if (!gp.tileM.isGrassTile(standingTile)) {
            return null;
        }

        // Around 2.5% chance per movement frame while in grass.
        if (random.nextInt(1000) < 25) {
            encounterCooldownFrames = gp.FPS * 3;
            return MonsterFactory.createRandomWild();
        }

        return null;
    }
}
