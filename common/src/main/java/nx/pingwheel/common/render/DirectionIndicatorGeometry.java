package nx.pingwheel.common.render;

import net.minecraft.world.phys.Vec2;
import nx.pingwheel.common.math.MathUtils;
import nx.pingwheel.common.math.ScreenPos;
import org.jetbrains.annotations.NotNullByDefault;

/**
 * Headless bearing and safe-rectangle landing for an off-screen marker. The
 * ray starts at the projection view center and passes through the projected
 * target; a behind-camera target is mirrored around that center first so its
 * bearing uses the same forward-facing ray rule.
 */
@NotNullByDefault
final class DirectionIndicatorGeometry {
	private DirectionIndicatorGeometry() {}

	static Placement place(ScreenPos screenPos, Vec2 safeZoneTopLeft, Vec2 safeZoneBottomRight, float visualMargin) {
		final var margin = Math.max(0f, visualMargin);
		final var inset = new Vec2(margin, margin);
		safeZoneTopLeft = safeZoneTopLeft.add(inset);
		safeZoneBottomRight = new Vec2(safeZoneBottomRight.x - inset.x, safeZoneBottomRight.y - inset.y);
		final var viewCenter = screenPos.viewCenter;
		final var targetX = screenPos.isBehindCamera()
			? 2f * viewCenter.x - screenPos.x
			: screenPos.x;
		final var targetY = screenPos.isBehindCamera()
			? 2f * viewCenter.y - screenPos.y
			: screenPos.y;
		final var direction = new Vec2(targetX - viewCenter.x, targetY - viewCenter.y);
		final var angle = (float)Math.atan2(direction.y, direction.x);
		final var edgePosition = direction.lengthSquared() < 1e-12f
			? new Vec2(safeZoneBottomRight.x, Math.clamp(viewCenter.y, safeZoneTopLeft.y, safeZoneBottomRight.y))
			: MathUtils.calculateRayRectIntersection(viewCenter, direction, safeZoneTopLeft, safeZoneBottomRight);

		return new Placement(angle, edgePosition);
	}

	@NotNullByDefault
	record Placement(float angle, Vec2 edgePosition) {}
}
