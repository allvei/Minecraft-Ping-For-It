package nx.pingwheel.common.client.marker;

import nx.pingwheel.common.math.ScreenPos;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Unmodifiable;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@NotNullByDefault
class DroppedItemOutlineProjectionTest {
	@Test
	void largerProjectedSpanUsesTheLargerHorizontalOrVerticalExtent() {
		ScreenPos @Unmodifiable [] corners = {
			new ScreenPos(10f, 20f, 1f),
			new ScreenPos(25f, 32f, 1f),
			new ScreenPos(40f, 27f, 1f),
			new ScreenPos(18f, 22f, 1f)
		};
		assertEquals(30f, MarkerView.largerProjectedSpan(corners));
	}

	@Test
	void behindCameraCornersHaveNoMeasuredOutline() {
		ScreenPos @Unmodifiable [] corners = {
			new ScreenPos(10f, 20f, 1f),
			new ScreenPos(40f, 32f, 0f)
		};
		assertEquals(0f, MarkerView.largerProjectedSpan(corners));
	}
}
