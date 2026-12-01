package nx.pingwheel.common.render;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PingTextureTest {
	@Test
	void arrowTextureContainsOnePreRenderedOutline() throws IOException {
		BufferedImage arrow;
		try (var stream = getClass().getResourceAsStream("/assets/pingforit/textures/arrow.png")) {
			assertNotNull(stream);
			arrow = ImageIO.read(stream);
		}

		assertEquals(64, arrow.getWidth());
		assertEquals(64, arrow.getHeight());
		assertPixel(arrow, 40, 32, 255, 255);
		assertPixel(arrow, 62, 32, 0, 160);
		assertEquals(0, arrow.getRGB(0, 32) >>> 24);
	}

	private static void assertPixel(BufferedImage image, int x, int y, int expectedChannel, int expectedAlpha) {
		int argb = image.getRGB(x, y);
		int alpha = argb >>> 24;

		assertTrue(alpha >= expectedAlpha - 8 && alpha <= expectedAlpha + 8,
			"unexpected alpha at %d,%d: %d".formatted(x, y, alpha));
		assertEquals(expectedChannel, (argb >>> 16) & 0xFF);
		assertEquals(expectedChannel, (argb >>> 8) & 0xFF);
		assertEquals(expectedChannel, argb & 0xFF);
	}
}
