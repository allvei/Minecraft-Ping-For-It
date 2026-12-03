package nx.pingwheel.common.render;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class LocatorTextureTest {
	@Test
	void locatorTexturesUseOneSymmetricBlackOutlineAndWhiteTintableFill() throws IOException {
		var locator = texture("/assets/pingforit/textures/locator.png");
		var arrow = texture("/assets/pingforit/textures/locator_arrow.png");

		assertEquals(16, locator.getWidth());
		assertEquals(16, locator.getHeight());
		assertEquals(16, arrow.getWidth());
		assertEquals(16, arrow.getHeight());
		assertEquals(0xFFFFFFFF, locator.getRGB(8, 8));
		assertEquals(0xFF000000, locator.getRGB(8, 0));
		assertEquals(0, locator.getRGB(0, 0) >>> 24);
		assertEquals(0xFFFFFFFF, arrow.getRGB(8, 5));
		assertEquals(0xFF000000, arrow.getRGB(7, 0));
		assertEquals(0, arrow.getRGB(0, 8) >>> 24);
	}

	private static BufferedImage texture(String path) throws IOException {
		try (var stream = LocatorTextureTest.class.getResourceAsStream(path)) {
			assertNotNull(stream);
			return ImageIO.read(stream);
		}
	}
}
