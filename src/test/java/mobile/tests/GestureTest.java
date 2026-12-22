package mobile.tests;

import mobile.screens.DragScreen;
import mobile.screens.SwipeScreen;
import mobile.screens.TabBar;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class GestureTest extends BaseTest {

    @Test(groups = "mobile")
    public void carouselMovesOneCard() {
        SwipeScreen swipe = new TabBar().swipe();
        assertEquals(swipe.currentTitle(), "FULLY OPEN SOURCE");
        swipe.swipeLeft();
        assertEquals(swipe.currentTitle(), "GREAT COMMUNITY");
    }

    @Test(groups = "mobile")
    public void somethingIsHiddenBelow() {
        assertEquals(new TabBar().swipe().findHidden(), "You found me!!!");
    }

    @Test(groups = "mobile")
    public void puzzleSolvesAndResets() {
        long t0 = System.nanoTime();
        DragScreen drag = new TabBar().drag().solve();
        System.out.printf("nine drags in %d ms%n", (System.nanoTime() - t0) / 1_000_000);
        assertTrue(drag.solved());
        drag.retry();
        assertEquals(drag.piecesLeft(), 9);
        assertFalse(drag.solved());
    }

    @Test(groups = "mobile")
    public void wrongPlaceSendsThePieceBack() {
        DragScreen drag = new TabBar().drag().drag("l1", "r3");
        assertEquals(drag.piecesLeft(), 9);
    }
}
