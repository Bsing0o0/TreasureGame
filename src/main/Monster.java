package main;

import java.util.ArrayList;
import java.util.List;

public class Monster {

    public final String species;
    public final String name;
    public int level;
    public int experience;
    public int experienceToNextLevel;
    public final int expYield;
    public int maxHp;
    public int hp;
    public int attack;
    public int defense;
    public int speed;
    public final Move.ElementType primaryType;
    public final List<Move> moves;

    public Monster(String species, String name, Move.ElementType primaryType, int level, int maxHp, int attack,
            int defense, int speed, int expYield, Move[] moves) {
        this.species = species;
        this.name = name;
        this.primaryType = primaryType;
        this.level = level;
        this.experience = 0;
        this.experienceToNextLevel = getRequiredExpForNextLevel();
        this.expYield = expYield;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.attack = attack;
        this.defense = defense;
        this.speed = speed;
        this.moves = new ArrayList<Move>();
        for (Move move : moves) {
            this.moves.add(move);
        }
    }

    public boolean isFainted() {
        return hp <= 0;
    }

    public void healFull() {
        hp = maxHp;
    }

    public void gainExperience(int amount) {
        experience += amount;
    }

    public boolean canLevelUp() {
        return experience >= experienceToNextLevel;
    }

    public void levelUp() {
        experience -= experienceToNextLevel;
        level++;
        maxHp += 5;
        attack += 2;
        defense += 2;
        speed += 1;
        hp = maxHp;
        experienceToNextLevel = getRequiredExpForNextLevel();
    }

    public boolean knowsMove(String moveName) {
        for (Move move : moves) {
            if (move.name.equals(moveName)) {
                return true;
            }
        }
        return false;
    }

    public String learnMove(Move move) {
        if (knowsMove(move.name)) {
            return null;
        }

        if (moves.size() < 4) {
            moves.add(move);
            return name + " learned " + move.name + "!";
        }

        Move forgotten = moves.remove(0);
        moves.add(move);
        return name + " forgot " + forgotten.name + " and learned " + move.name + "!";
    }

    private int getRequiredExpForNextLevel() {
        return 20 + (level * 12);
    }
}
