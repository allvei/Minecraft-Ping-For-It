package nx.pingwheel.common.math;

import org.joml.Matrix4f;
import org.jetbrains.annotations.NotNullByDefault;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@NotNullByDefault
class MathUtilsTest {
	@Test
	void projectionViewCenterFollowsAnOffCenterProjection() {
		var projection = new Matrix4f().perspective((float)Math.toRadians(70f), 427f / 240f, 0.05f, 512f);
		projection.m20(0.2f);
		projection.m21(-0.1f);

		var viewCenter = MathUtils.projectionViewCenter(projection, 427f, 240f);

		assertEquals(170.8f, viewCenter.x, 1e-3f);
		assertEquals(108f, viewCenter.y, 1e-3f);
	}

	@Test
	void projectionViewCenterUsesTheScreenCenterForAZeroWidthProjection() {
		var projection = new Matrix4f().zero();

		var viewCenter = MathUtils.projectionViewCenter(projection, 427f, 240f);

		assertEquals(213.5f, viewCenter.x, 1e-3f);
		assertEquals(120f, viewCenter.y, 1e-3f);
	}
}
