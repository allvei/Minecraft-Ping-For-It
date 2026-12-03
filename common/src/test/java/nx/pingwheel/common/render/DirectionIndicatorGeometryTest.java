package nx.pingwheel.common.render;

import net.minecraft.world.phys.Vec2;
import nx.pingwheel.common.math.ScreenPos;
import org.jetbrains.annotations.NotNullByDefault;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * CPU geometry checks for off-screen marker bearings and safe-rectangle
 * landings. The behind-camera samples are produced by a real perspective
 * projection, so their negative depth and mirrored screen position exercise
 * the same input contract as the overlay renderer.
 */
@NotNullByDefault
class DirectionIndicatorGeometryTest {

	private static final float GUI_WIDTH = 427f;
	private static final float GUI_HEIGHT = 240f;
	private static final float FOV_DEGREES = 70f;
	private static final Vec2 VIEW_CENTER = new Vec2(213.5f, 120f);
	private static final Vec2 DEFAULT_SAFE_TOP_LEFT = new Vec2(5f, 5f);
	private static final Vec2 DEFAULT_SAFE_BOTTOM_RIGHT = new Vec2(422f, 180f);

	@Test
	void behindBelowLandsOnTheBottomEdgeOfTheDefaultAsymmetricSafeZone() {
		var projected = project(0f, -1f, 10f);

		assertTrue(projected.isBehindCamera());
		assertEquals(102.862f, projected.y, 0.001f);
		assertLanding(projected, DEFAULT_SAFE_TOP_LEFT, DEFAULT_SAFE_BOTTOM_RIGHT,
			(float)(Math.PI / 2.0), 213.5f, 180f);
	}

	@Test
	void behindAboveLandsOnTheTopEdgeOfTheDefaultAsymmetricSafeZone() {
		var projected = project(0f, 1f, 10f);

		assertTrue(projected.isBehindCamera());
		assertEquals(137.138f, projected.y, 0.001f);
		assertLanding(projected, DEFAULT_SAFE_TOP_LEFT, DEFAULT_SAFE_BOTTOM_RIGHT,
			(float)(-Math.PI / 2.0), 213.5f, 5f);
	}

	@Test
	void behindHorizontalTargetsMirrorAroundTheViewCenterWithAsymmetricSideInsets() {
		var safeTopLeft = new Vec2(40f, 5f);
		var safeBottomRight = new Vec2(422f, 180f);

		var behindRight = project(1f, 0f, 10f);
		assertTrue(behindRight.isBehindCamera());
		assertEquals(196.362f, behindRight.x, 0.001f);
		assertLanding(behindRight, safeTopLeft, safeBottomRight, 0f, 422f, 120f);

		var behindLeft = project(-1f, 0f, 10f);
		assertTrue(behindLeft.isBehindCamera());
		assertLanding(behindLeft, safeTopLeft, safeBottomRight, (float)Math.PI, 40f, 120f);
	}

	@Test
	void behindRightAboveKeepsItsDiagonalBearingOnTheTopEdge() {
		var projected = project(1f, 1f, 10f);

		assertTrue(projected.isBehindCamera());
		assertLanding(projected, new Vec2(40f, 5f), new Vec2(422f, 180f),
			(float)(-Math.PI / 4.0), 328.5f, 5f);
	}

	@Test
	void forwardOffscreenTargetsFollowTheRayFromTheViewCenter() {
		assertLanding(new ScreenPos(500f, -500f, 1f, VIEW_CENTER), DEFAULT_SAFE_TOP_LEFT, DEFAULT_SAFE_BOTTOM_RIGHT,
			-1.1379284f, 266.64113f, 5f);
		assertLanding(new ScreenPos(500f, 120f, 1f, VIEW_CENTER), DEFAULT_SAFE_TOP_LEFT, DEFAULT_SAFE_BOTTOM_RIGHT,
			0f, 422f, 120f);
		assertLanding(new ScreenPos(213.5f, 260f, 1f, VIEW_CENTER), DEFAULT_SAFE_TOP_LEFT, DEFAULT_SAFE_BOTTOM_RIGHT,
			(float)(Math.PI / 2.0), 213.5f, 180f);
	}

	@Test
	void viewCenterCanDifferFromTheScreenAndSafeAreaCenters() {
		var viewCenter = new Vec2(180f, 130f);

		assertLanding(new ScreenPos(500f, -500f, 1f, viewCenter), DEFAULT_SAFE_TOP_LEFT, DEFAULT_SAFE_BOTTOM_RIGHT,
			-1.1008197f, 243.49207f, 5f);
		assertLanding(new ScreenPos(20f, 300f, 1f, viewCenter), DEFAULT_SAFE_TOP_LEFT, DEFAULT_SAFE_BOTTOM_RIGHT,
			2.3259008f, 132.94118f, 180f);
	}

	@Test
	void behindTargetsMirrorAroundTheSameViewCenter() {
		var viewCenter = new Vec2(180f, 130f);

		assertLanding(new ScreenPos(150f, 100f, -1f, viewCenter), DEFAULT_SAFE_TOP_LEFT, DEFAULT_SAFE_BOTTOM_RIGHT,
			(float)(Math.PI / 4.0), 230f, 180f);
	}

	@Test
	void directlyBehindTargetsKeepADeterministicRightBearing() {
		assertLanding(new ScreenPos(180f, 130f, -1f, new Vec2(180f, 130f)),
			DEFAULT_SAFE_TOP_LEFT, DEFAULT_SAFE_BOTTOM_RIGHT, 0f, 422f, 130f);
	}

	@Test
	void visualMarginMovesTheWholeIndicatorInsideTheSafeArea() {
		assertLanding(new ScreenPos(500f, 120f, 1f, VIEW_CENTER), DEFAULT_SAFE_TOP_LEFT, DEFAULT_SAFE_BOTTOM_RIGHT,
			0f, 414f, 120f, 8f);
		assertLanding(new ScreenPos(213.5f, -500f, 1f, VIEW_CENTER), DEFAULT_SAFE_TOP_LEFT, DEFAULT_SAFE_BOTTOM_RIGHT,
			(float)(-Math.PI / 2.0), 213.5f, 13f, 8f);
	}

	@Test
	void arrowAnchorPlacesItsBaseOutsideTheLocatorRadius() {
		float radius = 4f;
		float pingSize = 1f;
		float localAnchor = DirectionIndicatorRenderer.arrowAnchorOffset(radius, pingSize);
		float scale = 0.25f * pingSize;

		assertEquals(radius + 1f, (localAnchor - 5f) * scale, 1e-5);
		assertEquals(radius + 1f + DirectionIndicatorRenderer.arrowLength(pingSize), (localAnchor + 5f) * scale, 1e-5);
	}

	private static void assertLanding(ScreenPos screenPos, Vec2 safeTopLeft, Vec2 safeBottomRight,
		float expectedAngle, float expectedX, float expectedY) {
		assertLanding(screenPos, safeTopLeft, safeBottomRight, expectedAngle, expectedX, expectedY, 0f);
	}


	private static void assertLanding(ScreenPos screenPos, Vec2 safeTopLeft, Vec2 safeBottomRight,
		float expectedAngle, float expectedX, float expectedY, float visualMargin) {
		var placement = DirectionIndicatorGeometry.place(screenPos, safeTopLeft, safeBottomRight, visualMargin);

		assertEquals(expectedAngle, placement.angle(), 1e-5f);
		assertEquals(expectedX, placement.edgePosition().x, 1e-3f);
		assertEquals(expectedY, placement.edgePosition().y, 1e-3f);
	}

	private static ScreenPos project(float x, float y, float z) {
		var projection = new Matrix4f().perspective((float)Math.toRadians(FOV_DEGREES),
			GUI_WIDTH / GUI_HEIGHT, 0.05f, 512f);
		var clip = projection.transform(new Vector4f(x, y, z, 1f));
		var depth = clip.w;

		if (depth != 0f) {
			clip.div(depth);
		}

		return new ScreenPos(
			GUI_WIDTH * (0.5f + clip.x * 0.5f),
			GUI_HEIGHT * (0.5f - clip.y * 0.5f),
			depth,
			VIEW_CENTER);
	}
}
