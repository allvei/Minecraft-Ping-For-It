package nx.pingwheel.common.render;

import org.jetbrains.annotations.NotNullByDefault;

/** Headless visibility rule for the dropped-item locator near its entity outline. */
@NotNullByDefault
public final class DroppedItemLocatorVisibility {
	private DroppedItemLocatorVisibility() {}

	/**
	 * An explicit over-outline preference wins. Otherwise the locator yields only
	 * while a measurable on-screen outline is smaller than the locator; without
	 * an active outline there is nothing to protect.
	 */
	public static boolean visible(boolean drawOverOutline, float outlineScreenSize, float locatorScreenSize) {
		if (drawOverOutline || outlineScreenSize <= 0f) return true;
		return outlineScreenSize >= locatorScreenSize;
	}
}
