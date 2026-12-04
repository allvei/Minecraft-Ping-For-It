package nx.pingwheel.common.render;

import org.jetbrains.annotations.NotNullByDefault;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@NotNullByDefault
class LocatorTextureTest {
	@Test
	void locatorTexturesUseOneSymmetricBlackOutlineAndWhiteTintableFill() throws IOException {
		var locator = texture("/assets/pingforit/textures/locator.png");
		var arrow = texture("/assets/pingforit/textures/locator_arrow.png");

		assertEquals(32, locator.getWidth());
		assertEquals(32, locator.getHeight());
		assertEquals(32, arrow.getWidth());
		assertEquals(32, arrow.getHeight());
		assertEquals(0xFFFFFFFF, locator.getRGB(16, 16));
		assertEquals(0xFF000000, locator.getRGB(16, 1));
		assertEquals(0, locator.getRGB(0, 0) >>> 24);
		assertEquals(0xFFFFFFFF, arrow.getRGB(16, 10));
		assertEquals(0xFF000000, arrow.getRGB(16, 0));
		assertEquals(0, arrow.getRGB(0, 16) >>> 24);
	}

	private static BufferedImage texture(String path) throws IOException {
		try (var stream = LocatorTextureTest.class.getResourceAsStream(path)) {
			assertNotNull(stream);
			return ImageIO.read(stream);
		}
	}
}
