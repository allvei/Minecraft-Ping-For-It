package nx.pingwheel.common.render;

import net.minecraft.world.phys.Vec2;
import nx.pingwheel.common.client.marker.MarkerView;
import nx.pingwheel.common.config.ClientConfig;
import nx.pingwheel.common.math.MathUtils;
import nx.pingwheel.common.resource.ResourceReloadListener;

import static nx.pingwheel.common.CommonClient.Game;

public class DirectionIndicatorRenderer {
	private DirectionIndicatorRenderer() {}

	private static Vec2 safeZoneTopLeft;
	private static Vec2 safeZoneBottomRight;

	public static void prepareSafeZone() {
		final var wnd = Game.getWindow();
		final var config = ClientConfig.HANDLER.getConfig();
		final var screenSize = new Vec2(wnd.getGuiScaledWidth(), wnd.getGuiScaledHeight());

		safeZoneTopLeft = new Vec2(config.getSafeZoneLeft(), config.getSafeZoneTop());
		safeZoneBottomRight = new Vec2(screenSize.x - config.getSafeZoneRight(), screenSize.y - config.getSafeZoneBottom());
	}

	public static boolean isOffScreen(nx.pingwheel.common.math.ScreenPos screenPos, MarkerView ping) {
		return isOffScreen(screenPos, visualMargin(ping));
	}

	private static boolean isOffScreen(nx.pingwheel.common.math.ScreenPos screenPos, float visualMargin) {
		final var inset = new Vec2(visualMargin, visualMargin);
		final var bottomRight = new Vec2(safeZoneBottomRight.x - inset.x, safeZoneBottomRight.y - inset.y);
		return screenPos.isBehindCamera() || !screenPos.isInBounds(safeZoneTopLeft.add(inset), bottomRight);
	}

	/** Conservative half-extent of the indicator assembly, plus visible clearance. */
	private static float visualMargin(MarkerView ping) {
		final var config = ClientConfig.HANDLER.getConfig();
		final var showsItem = ping.getItemStack() != null && config.isItemIconVisible();
		final var iconMargin = (showsItem ? 8f : 6f) * ping.getScale() + 1f;
		final var arrowMargin = locatorRadius(ping) + arrowLength(config.getPingSize() / 100f) + 2f;
		return Math.max(iconMargin, arrowMargin);
	}

	static float locatorRadius(MarkerView ping) {
		final var config = ClientConfig.HANDLER.getConfig();
		final var showsItem = ping.getItemStack() != null && config.isItemIconVisible();
		final var halfSize = showsItem ? 8f : ResourceReloadListener.hasCustomTexture() ? 6f : (float)(2.5 * Math.sqrt(2.0));
		return halfSize * ping.getScale();
	}

	static float arrowLength(float pingSize) {
		return 2.5f * pingSize;
	}

	static float arrowAnchorOffset(float locatorRadius, float pingSize) {
		return (locatorRadius + 1f) / (0.25f * pingSize) + 5f;
	}

	public static void draw(DrawContext ctx, MarkerView ping) {
		final var config = ClientConfig.HANDLER.getConfig();
		final var screenPos = ping.getScreenPos();

		if (screenPos == null) {
			return;
		}

		final var behindCamera = screenPos.isBehindCamera();
		final var visualMargin = visualMargin(ping);
		final var isOffScreen = isOffScreen(screenPos, visualMargin);

		if (!isOffScreen) {
			return;
		}

		final var placement = DirectionIndicatorGeometry.place(screenPos, safeZoneTopLeft, safeZoneBottomRight, visualMargin);
		final var m = ctx.getMatrices();
		final var pingScale = ping.getScale();
		final var pingSize = config.getPingSize() / 100f;
		final var pingAngle = placement.angle();
		final var edgePosition = placement.edgePosition();

		m.pushPose();
		{
			m.translate(edgePosition.x, edgePosition.y, 0f);

			final var pingColor = RenderColorPolicy.markerColor(ping.getPingColor());

			m.pushPose();
			{
				MathUtils.rotateZ(m, pingAngle);
				m.scale(pingSize, pingSize, 1f);

				m.scale(0.25f, 0.25f, 1f);
				m.translate(arrowAnchorOffset(locatorRadius(ping), pingSize), 0f, 0f);
				ctx.renderArrowIcon(pingColor);
			}
			m.popPose();

			m.pushPose();
			{
				m.scale(pingScale, pingScale, 1f);
				ctx.renderPing(ping.getItemStack(), config.isItemIconVisible(), pingColor);
			}
			m.popPose();
		}
		m.popPose();
	}
}
