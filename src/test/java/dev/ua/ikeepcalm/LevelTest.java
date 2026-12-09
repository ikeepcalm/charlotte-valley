package dev.ua.ikeepcalm;

import dev.ua.ikeepcalm.level.Position;
import dev.ua.ikeepcalm.level.source.Direction;
import dev.ua.ikeepcalm.level.source.GameEvent;
import dev.ua.ikeepcalm.level.LevelManager;
import dev.ua.ikeepcalm.level.Levels;
import dev.ua.ikeepcalm.level.type.LevelObserver;
import dev.ua.ikeepcalm.level.state.OpenDoorState;
import dev.ua.ikeepcalm.level.state.RaisedSpikeState;
import dev.ua.ikeepcalm.level.tile.SpikeTile;
import dev.ua.ikeepcalm.move.MoveCommand;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static dev.ua.ikeepcalm.level.source.Direction.DOWN;
import static dev.ua.ikeepcalm.level.source.Direction.LEFT;
import static dev.ua.ikeepcalm.level.source.Direction.RIGHT;
import static dev.ua.ikeepcalm.level.source.Direction.UP;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LevelTest {

    private final List<GameEvent> events = new ArrayList<>();

    private LevelManager start(String... rows) {
        LevelManager manager = new LevelManager(List.of(rows, Levels.ALL.getFirst()));
        manager.subscribe((event, level) -> events.add(event));
        manager.start();
        return manager;
    }

    private void move(LevelManager manager, Direction... directions) {
        for (Direction direction : directions) {
            manager.execute(new MoveCommand(manager.getCurrent(), direction));
        }
    }

    @Test
    @DisplayName("Test de excepție: o hartă cu rânduri inegale sau fără floare este respinsă")
    void invalidMapIsRejected() {
        LevelManager manager = new LevelManager(Levels.ALL);
        assertThrows(IllegalArgumentException.class, () -> manager.build(new String[]{"PFE", "OO"}));
        assertThrows(IllegalArgumentException.class, () -> manager.build(new String[]{"POE"}));
        assertThrows(IllegalArgumentException.class, () -> manager.build(new String[]{"PFEP"}));
    }

    @Test
    @DisplayName("Test Command: zidul oprește mutarea și jucătorul rămâne pe loc")
    void wallBlocksMovement() {
        LevelManager manager = start("WWW", "WPF", "WWE");
        move(manager, UP);
        assertEquals(new Position(1, 1), manager.getCurrent().getPlayer());
        assertTrue(events.contains(GameEvent.PLAYER_BLOCKED));
    }

    @Test
    @DisplayName("Test State: poarta rămâne închisă până la ultima floare, apoi se deschide")
    void exitOpensAfterLastFlower() {
        LevelManager manager = start("POF", "OEO");
        move(manager, DOWN, RIGHT);
        assertEquals(new Position(1, 0), manager.getCurrent().getPlayer());
        move(manager, UP, RIGHT, RIGHT);
        assertInstanceOf(OpenDoorState.class, manager.getCurrent().getExit().getState());
    }

    @Test
    @DisplayName("Test State: țepușa se ridică după ce jucătorul pleacă și îl omoară la întoarcere")
    void raisedSpikeKillsAndRestarts() {
        LevelManager manager = start("PSOF", "OOOE");
        move(manager, RIGHT, RIGHT);
        SpikeTile spike = (SpikeTile) manager.getCurrent().tileAt(new Position(0, 1));
        assertInstanceOf(RaisedSpikeState.class, spike.getState());
        move(manager, LEFT);
        assertTrue(events.contains(GameEvent.PLAYER_DIED));
        assertEquals(new Position(0, 0), manager.getCurrent().getPlayer());
    }

    @Test
    @DisplayName("Test Observer: observatorii primesc evenimentele în ordine, iar după detach nu mai primesc nimic")
    void observersAreNotifiedUntilDetached() {
        LevelManager manager = start("PFE");
        move(manager, RIGHT);
        assertEquals(List.of(GameEvent.LEVEL_STARTED, GameEvent.PLAYER_MOVED, GameEvent.FLOWER_COLLECTED, GameEvent.EXIT_OPENED), events);

        List<GameEvent> detached = new ArrayList<>();
        LevelObserver observer = (event, level) -> detached.add(event);
        manager.getCurrent().attach(observer);
        manager.getCurrent().detach(observer);
        move(manager, LEFT);
        assertTrue(detached.isEmpty());
    }

    @Test
    @DisplayName("Test de sistem: soluția nivelului 1 deschide poarta și trece jocul la nivelul 2")
    void firstLevelSolutionReachesSecondLevel() {
        LevelManager manager = new LevelManager(Levels.ALL);
        manager.subscribe((event, level) -> events.add(event));
        manager.start();
        move(manager, LEFT, LEFT, RIGHT, RIGHT, RIGHT, RIGHT, UP, UP, LEFT);
        assertInstanceOf(OpenDoorState.class, manager.getCurrent().getExit().getState());
        assertEquals(0, manager.getIndex());
        move(manager, LEFT);
        assertTrue(events.contains(GameEvent.LEVEL_COMPLETED));
        assertEquals(1, manager.getIndex());
    }
}
