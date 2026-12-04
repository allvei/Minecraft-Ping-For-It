package nx.pingwheel.common.render;

import org.jetbrains.annotations.NotNullByDefault;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@NotNullByDefault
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
	@Test void defaultLocatorComparisonUsesItsPaintedOuterDiameter() {
		assertEquals((float)(7.0 * Math.sqrt(2.0)), PingLocationRenderer.locatorScreenSize(1f), 1e-5);
	}
}
