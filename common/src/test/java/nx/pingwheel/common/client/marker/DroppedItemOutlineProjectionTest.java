package nx.pingwheel.common.client.marker;

import nx.pingwheel.common.math.ScreenPos;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DroppedItemOutlineProjectionTest {
	@Test
	void largerProjectedSpanUsesTheLargerHorizontalOrVerticalExtent() {
		assertEquals(30f, MarkerView.largerProjectedSpan(new ScreenPos[] {
			new ScreenPos(10f, 20f, 1f),
			new ScreenPos(25f, 32f, 1f),
			new ScreenPos(40f, 27f, 1f),
			new ScreenPos(18f, 22f, 1f)
		}));
	}

	@Test
	void behindCameraCornersHaveNoMeasuredOutline() {
		assertEquals(0f, MarkerView.largerProjectedSpan(new ScreenPos[] {
			new ScreenPos(10f, 20f, 1f),
			new ScreenPos(40f, 32f, 0f)
		}));
	}
}
