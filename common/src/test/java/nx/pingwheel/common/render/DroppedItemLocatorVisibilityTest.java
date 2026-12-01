package nx.pingwheel.common.render;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DroppedItemLocatorVisibilityTest {
	@Test void smallerMeasuredOutlineHidesLocatorUnlessExplicitlyOverdrawn() {
		assertFalse(DroppedItemLocatorVisibility.visible(false, 11.9f, 12f));
		assertTrue(DroppedItemLocatorVisibility.visible(true, 11.9f, 12f));
	}

	@Test void equalOrLargerOutlineAndInactiveOutlineKeepLocatorVisible() {
		assertTrue(DroppedItemLocatorVisibility.visible(false, 12f, 12f));
		assertTrue(DroppedItemLocatorVisibility.visible(false, 18f, 12f));
		assertTrue(DroppedItemLocatorVisibility.visible(false, 0f, 12f));
	}
}
