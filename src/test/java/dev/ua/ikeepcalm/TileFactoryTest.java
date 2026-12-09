package dev.ua.ikeepcalm;

import dev.ua.ikeepcalm.level.TileFactory;
import dev.ua.ikeepcalm.level.tile.AirTile;
import dev.ua.ikeepcalm.level.tile.ExitTile;
import dev.ua.ikeepcalm.level.tile.FlowerTile;
import dev.ua.ikeepcalm.level.tile.SpikeTile;
import dev.ua.ikeepcalm.level.tile.WallTile;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TileFactoryTest {

    private final TileFactory factory = new TileFactory();

    @Test
    @DisplayName("Test de excepție: un simbol necunoscut în hartă aruncă IllegalArgumentException")
    void unknownSymbolThrows() {
        assertThrows(IllegalArgumentException.class, () -> factory.createTile('X'));
    }

    @Test
    @DisplayName("Test unitar: fiecare simbol din hartă creează celula potrivită")
    void eachSymbolCreatesItsTile() {
        assertInstanceOf(AirTile.class, factory.createTile('O'));
        assertInstanceOf(AirTile.class, factory.createTile('P'));
        assertInstanceOf(WallTile.class, factory.createTile('W'));
        assertInstanceOf(SpikeTile.class, factory.createTile('S'));
        assertInstanceOf(FlowerTile.class, factory.createTile('F'));
        assertInstanceOf(ExitTile.class, factory.createTile('E'));
    }
}
