package main;

import java.util.Random;

public class MonsterFactory {

    private static final Random RANDOM = new Random();

    public static Monster createStarter() {
        return new Monster(
            "LEAF_PUP",
            "Leaf Pup",
            Move.ElementType.GRASS,
            5,
            48,
            12,
            8,
            9,
            24,
            new Move[] {
                new Move("Vine Tap", 9, Move.ElementType.GRASS, "A quick grassy strike."),
                new Move("Bark Bite", 12, Move.ElementType.NORMAL, "A heavy bite with solid impact.")
            });
        }

        public static Monster[] createStarterParty() {
        return new Monster[] {
            createStarter(),
            new Monster(
                "TIDE_KIT",
                "Tide Kit",
                Move.ElementType.WATER,
                4,
                42,
                10,
                9,
                8,
                22,
                new Move[] {
                    new Move("Splash Jab", 8, Move.ElementType.WATER, "A focused burst of water."),
                    new Move("Tail Slap", 9, Move.ElementType.NORMAL, "A quick tail combo.")
                }),
            new Monster(
                "SPARK_FINCH",
                "Spark Finch",
                Move.ElementType.ELECTRIC,
                4,
                38,
                11,
                7,
                12,
                22,
                new Move[] {
                    new Move("Static Peck", 8, Move.ElementType.ELECTRIC, "A peck charged with static."),
                    new Move("Gust Nip", 7, Move.ElementType.AIR, "A slicing burst of wind.")
                })
        };
    }

    public static Monster createRandomWild() {
        int roll = RANDOM.nextInt(4);
        if (roll == 0) {
            return new Monster("SLIMELET", "Slimelet", Move.ElementType.WATER, 3, 30, 8, 5, 6, 16,
                new Move[] { new Move("Blob Toss", 8, Move.ElementType.WATER, "A sticky water blob.") });
        }
        if (roll == 1) {
            return new Monster("CAVE_BAT", "Cave Bat", Move.ElementType.AIR, 3, 28, 9, 4, 11, 16,
                new Move[] { new Move("Wing Flick", 7, Move.ElementType.AIR, "A fast wing slice.") });
        }
        if (roll == 2) {
            return new Monster("EMBER_FOX", "Ember Fox", Move.ElementType.FIRE, 4, 34, 11, 6, 10, 20,
                new Move[] {
                    new Move("Spark Nibble", 9, Move.ElementType.FIRE, "A hot, biting snap."),
                    new Move("Pounce", 8, Move.ElementType.NORMAL, "A fast body tackle.")
                });
        }
        return new Monster("PEBBLE_CUB", "Pebble Cub", Move.ElementType.ROCK, 4, 40, 10, 9, 5, 20,
            new Move[] { new Move("Stone Nudge", 8, Move.ElementType.ROCK, "A blunt rocky shove.") });
    }

    public static Monster createTrainerMon(int index) {
        if (index % 2 == 0) {
            return new Monster("VOLT_FINCH", "Volt Finch", Move.ElementType.ELECTRIC, 6, 42, 12, 7, 12, 34,
                new Move[] {
                    new Move("Static Peck", 10, Move.ElementType.ELECTRIC, "A charged peck strike."),
                    new Move("Quick Dash", 8, Move.ElementType.AIR, "A swift aerial dash.")
                });
        }
        return new Monster("MOSS_TURTLE", "Moss Turtle", Move.ElementType.GRASS, 6, 52, 10, 12, 5, 34,
            new Move[] {
                new Move("Shell Slam", 9, Move.ElementType.ROCK, "A crushing shell ram."),
                new Move("Root Grip", 8, Move.ElementType.GRASS, "Entangling roots hit hard.")
            });
        }

        public static Move getLevelUpMove(Monster monster) {
        if ("LEAF_PUP".equals(monster.species) && monster.level == 7) {
            return new Move("Leaf Blade", 13, Move.ElementType.GRASS, "A sharp-edged grass slash.");
        }
        if ("LEAF_PUP".equals(monster.species) && monster.level == 10) {
            return new Move("Nature Burst", 16, Move.ElementType.GRASS, "A concentrated burst of nature.");
        }
        if ("TIDE_KIT".equals(monster.species) && monster.level == 7) {
            return new Move("Wave Spin", 12, Move.ElementType.WATER, "A spinning wave attack.");
        }
        if ("SPARK_FINCH".equals(monster.species) && monster.level == 7) {
            return new Move("Thunder Zip", 12, Move.ElementType.ELECTRIC, "A high-speed electric strike.");
        }
        return null;
    }
}
