package dev.ua.ikeepcalm.level;

import dev.ua.ikeepcalm.level.tile.*;

public class TileFactory {

    public Tile createTile(char symbol) {
        return switch (symbol) {
            case 'O', 'P' -> new AirTile();
            case 'W' -> new WallTile();
            case 'S' -> new SpikeTile();
            case 'F' -> new FlowerTile();
            case 'E' -> new ExitTile();
            default -> throw new IllegalArgumentException("Unknown tile '" + symbol + "'");
        };
    }
}
