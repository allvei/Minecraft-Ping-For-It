package nx.pingwheel.common.render;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LocatorVectorGeometryTest {
	@Test
	void arrowFillIsUniformlyInsetFromTheOutline() {
		var outer = LocatorVectorGeometry.arrow(0.0);
		var inner = LocatorVectorGeometry.arrow(LocatorVectorGeometry.ARROW_OUTLINE_WIDTH);

		assertEquals(1.0, inner[0][0] - outer[0][0], 1e-5);
		assertEquals(1.0, edgeDistance(outer[0], outer[1], inner[0]), 1e-5);
		assertEquals(1.0, edgeDistance(outer[2], outer[1], inner[2]), 1e-5);
	}

	@Test
	void arrowAndDiamondAreMirrorSymmetricAroundTheirHorizontalAxis() {
		var arrow = LocatorVectorGeometry.arrow(LocatorVectorGeometry.ARROW_OUTLINE_WIDTH);
		assertEquals(arrow[0][0], arrow[2][0], 1e-6);
		assertEquals(-arrow[0][1], arrow[2][1], 1e-6);
		assertEquals(0f, arrow[1][1], 1e-6);

		var diamond = LocatorVectorGeometry.diamond(LocatorVectorGeometry.PING_INNER_RADIUS);
		assertEquals(-diamond[0][1], diamond[2][1], 1e-6);
		assertEquals(-diamond[3][0], diamond[1][0], 1e-6);
		assertEquals(0f, diamond[0][0], 1e-6);
		assertEquals(0f, diamond[1][1], 1e-6);
	}

	private static double edgeDistance(float[] lineStart, float[] lineEnd, float[] point) {
		double dx = lineEnd[0] - lineStart[0];
		double dy = lineEnd[1] - lineStart[1];
		return Math.abs(dx * (lineStart[1] - point[1]) - (lineStart[0] - point[0]) * dy)
			/ Math.hypot(dx, dy);
	}
}
