package nx.pingwheel.common.math;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import static nx.pingwheel.common.CommonClient.Game;

public class MathUtils {
	private MathUtils() {}

	public static ScreenPos worldToScreen(Vec3 worldPos, Matrix4f modelViewMatrix, Matrix4f projectionMatrix) {
		var window = Game.getWindow();
		var camera = Game.gameRenderer.getMainCamera();
		var worldPosRel = new Vector4f(camera.getPosition().reverse().add(worldPos).toVector3f(), 1f);
		worldPosRel.mul(modelViewMatrix);
		worldPosRel.mul(projectionMatrix);

		var depth = worldPosRel.w;

		if (depth != 0) {
			worldPosRel.div(depth);
		}

		var width = (float)window.getGuiScaledWidth();
		var height = (float)window.getGuiScaledHeight();

		return new ScreenPos(
			width * (0.5f + worldPosRel.x * 0.5f),
			height * (0.5f - worldPosRel.y * 0.5f),
			depth,
			projectionViewCenter(projectionMatrix, width, height)
		);
	}

	public static Vec2 projectionViewCenter(Matrix4f projectionMatrix, float width, float height) {
		var forwardClip = projectionMatrix.transform(new Vector4f(0f, 0f, -1f, 1f));

		if (Math.abs(forwardClip.w) <= 1e-6f) {
			return new Vec2(width * 0.5f, height * 0.5f);
		}

		forwardClip.div(forwardClip.w);

		var x = width * (0.5f + forwardClip.x * 0.5f);
		var y = height * (0.5f - forwardClip.y * 0.5f);

		if (!Float.isFinite(x) || !Float.isFinite(y)) {
			return new Vec2(width * 0.5f, height * 0.5f);
		}

		return new Vec2(x, y);
	}

	public static void rotateZ(PoseStack matrixStack, float theta) {
		matrixStack.mulPose(new Matrix4f().rotateZ(theta));
	}

	public static Vec2 calculateRayRectIntersection(Vec2 origin, Vec2 direction, Vec2 leftTop, Vec2 rightBottom) {
		if (Math.abs(direction.x) < 1e-7f && Math.abs(direction.y) < 1e-7f) {
			return clampedPoint(origin, leftTop, rightBottom);
		}

		var tEnter = Double.NEGATIVE_INFINITY;
		var tExit = Double.POSITIVE_INFINITY;

		if (Math.abs(direction.x) < 1e-7f) {
			if (origin.x < leftTop.x || origin.x > rightBottom.x) return clampedPoint(origin, leftTop, rightBottom);
		} else {
			var tx1 = (leftTop.x - origin.x) / direction.x;
			var tx2 = (rightBottom.x - origin.x) / direction.x;
			tEnter = Math.max(tEnter, Math.min(tx1, tx2));
			tExit = Math.min(tExit, Math.max(tx1, tx2));
		}

		if (Math.abs(direction.y) < 1e-7f) {
			if (origin.y < leftTop.y || origin.y > rightBottom.y) return clampedPoint(origin, leftTop, rightBottom);
		} else {
			var ty1 = (leftTop.y - origin.y) / direction.y;
			var ty2 = (rightBottom.y - origin.y) / direction.y;
			tEnter = Math.max(tEnter, Math.min(ty1, ty2));
			tExit = Math.min(tExit, Math.max(ty1, ty2));
		}

		if (tEnter > tExit || tExit < 0.0) {
			return clampedPoint(origin, leftTop, rightBottom);
		}

		var t = tEnter >= 0.0 ? tEnter : tExit;
		return new Vec2(
			(float)(origin.x + direction.x * t),
			(float)(origin.y + direction.y * t));
	}

	private static Vec2 clampedPoint(Vec2 point, Vec2 leftTop, Vec2 rightBottom) {
		return new Vec2(
			Math.clamp(point.x, leftTop.x, rightBottom.x),
			Math.clamp(point.y, leftTop.y, rightBottom.y));
	}
}
