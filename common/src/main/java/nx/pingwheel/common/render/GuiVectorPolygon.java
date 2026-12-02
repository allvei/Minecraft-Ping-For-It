package nx.pingwheel.common.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import org.jetbrains.annotations.NotNullByDefault;

/** Convex filled vector polygons queued through the native GUI position/color route. */
@NotNullByDefault
final class GuiVectorPolygon {
	private GuiVectorPolygon() {}

	static void fill(GuiGraphics graphics, float[][] polygon, int color) {
		if ((color >>> 24) == 0 || polygon.length < 3) {
			return;
		}

		var matrix = graphics.pose().last().pose();
		VertexConsumer vertices = graphics.bufferSource().getBuffer(RenderType.gui());
		for (int index = 1; index + 1 < polygon.length; index++) {
			vertex(vertices, matrix, polygon[0], color);
			vertex(vertices, matrix, polygon[index], color);
			vertex(vertices, matrix, polygon[index + 1], color);
			vertex(vertices, matrix, polygon[index + 1], color);
		}
	}

	private static void vertex(VertexConsumer vertices, org.joml.Matrix4f matrix, float[] position, int color) {
		vertices.addVertex(matrix, position[0], position[1], 0f).setColor(color);
	}
}
