package nx.pingwheel.common.render;

import org.jetbrains.annotations.NotNullByDefault;

/** Exact centered vector shapes used by the built-in locator and direction arrow. */
@NotNullByDefault
final class LocatorVectorGeometry {
	static final float ARROW_HALF_SIZE = 5f;
	static final float ARROW_OUTLINE_WIDTH = 1f;
	static final double PING_OUTER_RADIUS = 7.0 / Math.sqrt(2.0);
	static final double PING_INNER_RADIUS = 5.0 / Math.sqrt(2.0);

	private LocatorVectorGeometry() {}

	static float[][] diamond(double radius) {
		float r = (float) radius;
		return new float[][] {
			{ 0f, -r },
			{ r, 0f },
			{ 0f, r },
			{ -r, 0f }
		};
	}

	/** Right-pointing isosceles triangle centered in a ten-by-ten GUI square. */
	static float[][] arrow(double inset) {
		float i = (float) inset;
		float left = -ARROW_HALF_SIZE + i;
		float tip = ARROW_HALF_SIZE - (float) Math.sqrt(5.0) * i;
		float halfHeight = ARROW_HALF_SIZE - (float) ((1.0 + Math.sqrt(5.0)) / 2.0) * i;
		return new float[][] {
			{ left, -halfHeight },
			{ tip, 0f },
			{ left, halfHeight }
		};
	}
}
