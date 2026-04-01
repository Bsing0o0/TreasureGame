package main;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import entities.TrainerNpc;

public class BattleSystem {

    private enum MenuState {
        ACTION,
        MOVE_SELECT
    }

    private final gamepanel gp;
    private final Random random = new Random();

    private final Monster[] playerParty;
    private int activePartyIndex = 0;
    private Monster enemyMonster;
    private boolean trainerBattle;
    private TrainerNpc trainer;

    private int menuIndex = 0;
    private String battleText = "";
    private boolean battleOver = false;
    private boolean playerWon = false;
    private boolean returnToOverworld = false;
    private MenuState menuState = MenuState.ACTION;
    private int selectedMoveIndex = 0;

    public BattleSystem(gamepanel gp) {
        this.gp = gp;
        this.playerParty = MonsterFactory.createStarterParty();
    }

    public void startWildBattle(Monster wildMonster) {
        trainerBattle = false;
        trainer = null;
        enemyMonster = wildMonster;
        beginBattle("A wild " + enemyMonster.name + " appeared!");
    }

    public void startTrainerBattle(TrainerNpc npc) {
        trainerBattle = true;
        trainer = npc;
        enemyMonster = npc.partner;
        enemyMonster.healFull();
        beginBattle(npc.name + " challenges you!\n" + npc.introText);
    }

    private void beginBattle(String introText) {
        for (Monster partyMon : playerParty) {
            partyMon.healFull();
        }
        activePartyIndex = getFirstHealthyPartyIndex();
        battleText = introText;
        battleOver = false;
        playerWon = false;
        returnToOverworld = false;
        menuIndex = 0;
        selectedMoveIndex = 0;
        menuState = MenuState.ACTION;
    }

    public void update() {
        if (battleOver) {
            if (gp.keyH.consumeConfirmPress()) {
                returnToOverworld = true;
            }
            return;
        }

        if (menuState == MenuState.ACTION) {
            if (gp.keyH.consumeUpPress() || gp.keyH.consumeDownPress()) {
                menuIndex = 1 - menuIndex;
            }

            if (gp.keyH.consumeConfirmPress()) {
                if (menuIndex == 0) {
                    menuState = MenuState.MOVE_SELECT;
                    selectedMoveIndex = 0;
                    battleText = "Choose a move.";
                } else {
                    attemptRun();
                }
            }
            return;
        }

        if (menuState == MenuState.MOVE_SELECT) {
            Monster playerMonster = getActivePlayerMonster();
            if (gp.keyH.consumeUpPress()) {
                selectedMoveIndex = (selectedMoveIndex - 1 + playerMonster.moves.size()) % playerMonster.moves.size();
            }
            if (gp.keyH.consumeDownPress()) {
                selectedMoveIndex = (selectedMoveIndex + 1) % playerMonster.moves.size();
            }

            if (gp.keyH.consumeConfirmPress()) {
                runTurn(selectedMoveIndex);
                if (!battleOver) {
                    menuState = MenuState.ACTION;
                    menuIndex = 0;
                }
            }
        }
    }

    private void runTurn(int playerMoveIndex) {
        Monster playerMonster = getActivePlayerMonster();
        Monster first = playerMonster.speed >= enemyMonster.speed ? playerMonster : enemyMonster;
        Monster second = first == playerMonster ? enemyMonster : playerMonster;

        Move firstMove = chooseMove(first, first == playerMonster, playerMoveIndex);
        applyDamage(first, second, firstMove);

        if (second.isFainted()) {
            if (second == enemyMonster) {
                handleEnemyDefeat(first == playerMonster, second.name + " fainted!");
            } else {
                handlePlayerFaint(second.name + " fainted!");
            }
            return;
        }

        Monster currentPlayer = getActivePlayerMonster();
        Move secondMove = chooseMove(second, second == currentPlayer, playerMoveIndex);
        applyDamage(second, first, secondMove);

        if (first.isFainted()) {
            if (first == enemyMonster) {
                handleEnemyDefeat(second == getActivePlayerMonster(), first.name + " fainted!");
            } else {
                handlePlayerFaint(first.name + " fainted!");
            }
            return;
        }

        battleText += "\nChoose your action.";
    }

    private Move chooseMove(Monster monster, boolean playerTurn, int playerMoveIndex) {
        if (playerTurn) {
            int safeIndex = Math.max(0, Math.min(playerMoveIndex, monster.moves.size() - 1));
            return monster.moves.get(safeIndex);
        }
        return monster.moves.get(random.nextInt(monster.moves.size()));
    }

    private void applyDamage(Monster attacker, Monster defender, Move move) {
        int variance = random.nextInt(4);
        double effectiveness = getTypeEffectiveness(move.type, defender.primaryType);
        int baseDamage = Math.max(1, move.power + attacker.attack - (defender.defense / 2) + variance);
        int damage = Math.max(1, (int) Math.round(baseDamage * effectiveness));
        defender.hp = Math.max(0, defender.hp - damage);

        String effectivenessText = "";
        if (effectiveness >= 1.5) {
            effectivenessText = "\nIt's super effective!";
        } else if (effectiveness <= 0.6) {
            effectivenessText = "\nIt's not very effective...";
        }

        battleText = attacker.name + " used " + move.name + "!\n"
                + defender.name + " took " + damage + " damage." + effectivenessText;
    }

    private void attemptRun() {
        if (trainerBattle) {
            battleText = "You cannot run from a trainer battle!";
            enemyActionOnly();
            menuState = MenuState.ACTION;
            return;
        }

        if (random.nextInt(100) < 60) {
            battleText = "You escaped safely!";
            playerWon = false;
            returnToOverworld = true;
        } else {
            battleText = "Could not escape!";
            enemyActionOnly();
            menuState = MenuState.ACTION;
        }
    }

    private void enemyActionOnly() {
        Move enemyMove = chooseMove(enemyMonster, false, 0);
        applyDamage(enemyMonster, getActivePlayerMonster(), enemyMove);

        if (getActivePlayerMonster().isFainted()) {
            handlePlayerFaint(getActivePlayerMonster().name + " fainted!");
        }
    }

    private void handleEnemyDefeat(boolean wonByPlayerMonster, String endingLine) {
        if (!wonByPlayerMonster) {
            endBattle(false, endingLine);
            return;
        }

        Monster active = getActivePlayerMonster();
        int expGained = Math.max(10, enemyMonster.expYield + (enemyMonster.level * 3));
        List<String> rewardLines = new ArrayList<String>();
        rewardLines.add(endingLine);
        rewardLines.add(active.name + " gained " + expGained + " XP.");

        active.gainExperience(expGained);
        while (active.canLevelUp()) {
            active.levelUp();
            rewardLines.add(active.name + " reached Lv " + active.level + "!");

            Move learned = MonsterFactory.getLevelUpMove(active);
            if (learned != null) {
                String learnText = active.learnMove(learned);
                if (learnText != null) {
                    rewardLines.add(learnText);
                }
            }
        }

        rewardLines.add("You won the battle! Press Enter.");
        battleText = joinLines(rewardLines);
        battleOver = true;
        playerWon = true;
    }

    private void handlePlayerFaint(String faintText) {
        if (!hasHealthyPartyMonster()) {
            endBattle(false, faintText);
            return;
        }

        int nextIndex = getFirstHealthyPartyIndex();
        activePartyIndex = nextIndex;
        battleText = faintText + "\nGo, " + getActivePlayerMonster().name + "!\nChoose your action.";
        menuState = MenuState.ACTION;
        menuIndex = 0;
    }

    private void endBattle(boolean won, String endingLine) {
        battleOver = true;
        playerWon = won;
        if (won) {
            battleText = endingLine + "\nYou won the battle! Press Enter.";
        } else {
            battleText = endingLine + "\nYou lost the battle... Press Enter.";
        }
    }

    public void draw(Graphics2D g2) {
        g2.setColor(new Color(34, 70, 122));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        g2.setColor(new Color(241, 238, 225));
        g2.fillRoundRect(36, 48, gp.screenWidth - 72, 220, 24, 24);

        g2.setColor(new Color(28, 36, 44));
        g2.setFont(new Font("SansSerif", Font.BOLD, 22));
        g2.drawString(enemyMonster.name, 56, 84);
        drawHealthBar(g2, enemyMonster, 56, 96, 260);

        Monster playerMonster = getActivePlayerMonster();
        g2.drawString(playerMonster.name, gp.screenWidth - 330, 220);
        drawHealthBar(g2, playerMonster, gp.screenWidth - 330, 232, 260);

        g2.setColor(new Color(18, 24, 31, 220));
        g2.fillRoundRect(36, gp.screenHeight - 210, gp.screenWidth - 72, 170, 20, 20);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 20));
        drawMultiline(g2, battleText, 56, gp.screenHeight - 172, 28);

        if (!battleOver) {
            drawMenu(g2);
        }
    }

    private void drawMenu(Graphics2D g2) {
        g2.setFont(new Font("SansSerif", Font.BOLD, 20));
        Monster playerMonster = getActivePlayerMonster();

        if (menuState == MenuState.ACTION) {
            String fight = menuIndex == 0 ? "> Fight" : "  Fight";
            String run = menuIndex == 1 ? "> Run" : "  Run";

            g2.drawString(fight, gp.screenWidth - 240, gp.screenHeight - 98);
            g2.drawString(run, gp.screenWidth - 240, gp.screenHeight - 68);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
            g2.drawString("Use Up/Down + Enter", gp.screenWidth - 240, gp.screenHeight - 42);
            return;
        }

        int startX = gp.screenWidth - 300;
        int startY = gp.screenHeight - 120;
        for (int i = 0; i < playerMonster.moves.size(); i++) {
            String prefix = i == selectedMoveIndex ? "> " : "  ";
            Move move = playerMonster.moves.get(i);
            g2.drawString(prefix + move.name + " [" + move.type + "]", startX, startY + (i * 24));
        }

        if (!playerMonster.moves.isEmpty()) {
            Move selectedMove = playerMonster.moves.get(selectedMoveIndex);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
            g2.drawString("Power: " + selectedMove.power, startX, gp.screenHeight - 64);
            if (!selectedMove.description.isEmpty()) {
                g2.drawString(selectedMove.description, startX + 90, gp.screenHeight - 64);
            }

            double previewEffectiveness = getTypeEffectiveness(selectedMove.type, enemyMonster.primaryType);
            String effectivenessLabel = "Normal";
            if (previewEffectiveness >= 1.5) {
                effectivenessLabel = "Strong";
            } else if (previewEffectiveness <= 0.6) {
                effectivenessLabel = "Weak";
            }
            g2.drawString("Effectiveness: " + effectivenessLabel, startX, gp.screenHeight - 46);
        }

        g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g2.drawString("Choose move: Up/Down + Enter", startX, gp.screenHeight - 42);
    }

    private void drawMultiline(Graphics2D g2, String text, int x, int y, int lineHeight) {
        String[] lines = text.split("\\n");
        for (int i = 0; i < lines.length; i++) {
            g2.drawString(lines[i], x, y + (i * lineHeight));
        }
    }

    private void drawHealthBar(Graphics2D g2, Monster monster, int x, int y, int width) {
        g2.setColor(new Color(198, 198, 198));
        g2.fillRoundRect(x, y, width, 20, 10, 10);

        int hpWidth = (int) ((monster.hp / (double) monster.maxHp) * width);
        hpWidth = Math.max(0, hpWidth);

        Color hpColor = new Color(87, 181, 91);
        if (monster.hp < monster.maxHp * 0.3) {
            hpColor = new Color(223, 83, 72);
        } else if (monster.hp < monster.maxHp * 0.6) {
            hpColor = new Color(221, 170, 64);
        }

        g2.setColor(hpColor);
        g2.fillRoundRect(x, y, hpWidth, 20, 10, 10);

        g2.setColor(new Color(20, 25, 30));
        g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g2.drawString("Lv " + monster.level + "  " + monster.hp + " / " + monster.maxHp + " HP", x + 8, y + 15);
    }

    private double getTypeEffectiveness(Move.ElementType attackType, Move.ElementType defendType) {
        if (attackType == Move.ElementType.GRASS && defendType == Move.ElementType.WATER) {
            return 2.0;
        }
        if (attackType == Move.ElementType.WATER && defendType == Move.ElementType.FIRE) {
            return 2.0;
        }
        if (attackType == Move.ElementType.FIRE && defendType == Move.ElementType.GRASS) {
            return 2.0;
        }
        if (attackType == Move.ElementType.ELECTRIC && defendType == Move.ElementType.WATER) {
            return 2.0;
        }
        if (attackType == Move.ElementType.ROCK && defendType == Move.ElementType.AIR) {
            return 2.0;
        }
        if (attackType == Move.ElementType.AIR && defendType == Move.ElementType.GRASS) {
            return 2.0;
        }

        if (attackType == Move.ElementType.GRASS && defendType == Move.ElementType.FIRE) {
            return 0.5;
        }
        if (attackType == Move.ElementType.WATER && defendType == Move.ElementType.GRASS) {
            return 0.5;
        }
        if (attackType == Move.ElementType.FIRE && defendType == Move.ElementType.WATER) {
            return 0.5;
        }
        if (attackType == Move.ElementType.ELECTRIC && defendType == Move.ElementType.ROCK) {
            return 0.5;
        }
        return 1.0;
    }

    private boolean hasHealthyPartyMonster() {
        for (Monster partyMon : playerParty) {
            if (!partyMon.isFainted()) {
                return true;
            }
        }
        return false;
    }

    private int getFirstHealthyPartyIndex() {
        for (int i = 0; i < playerParty.length; i++) {
            if (!playerParty[i].isFainted()) {
                return i;
            }
        }
        return 0;
    }

    private Monster getActivePlayerMonster() {
        return playerParty[activePartyIndex];
    }

    private String joinLines(List<String> lines) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) {
                builder.append("\n");
            }
            builder.append(lines.get(i));
        }
        return builder.toString();
    }

    public boolean shouldReturnToOverworld() {
        return returnToOverworld;
    }

    public boolean wasPlayerVictory() {
        return playerWon;
    }

    public boolean isTrainerBattle() {
        return trainerBattle;
    }

    public TrainerNpc getTrainer() {
        return trainer;
    }
}
