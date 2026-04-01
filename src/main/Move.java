package main;

public class Move {

    public enum ElementType {
        NORMAL,
        GRASS,
        FIRE,
        WATER,
        ELECTRIC,
        ROCK,
        AIR
    }

    public final String name;
    public final int power;
    public final ElementType type;
    public final String description;

    public Move(String name, int power) {
        this(name, power, ElementType.NORMAL, "");
    }

    public Move(String name, int power, ElementType type, String description) {
        this.name = name;
        this.power = power;
        this.type = type;
        this.description = description;
    }
}
