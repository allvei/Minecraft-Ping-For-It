package nx.pingwheel.common.config;

import java.util.Locale;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

/** Selects whether dropped-item markers prefer their item icon or entity outline. */
@NotNullByDefault
public enum DroppedItemPresentationMode {
	ICON,
	OUTLINE;

	public static @Nullable DroppedItemPresentationMode get(@Nullable String name) {
		if (name == null) return null;
		for (DroppedItemPresentationMode mode : values()) {
			if (mode.name().equalsIgnoreCase(name)) return mode;
		}
		return null;
	}

	public static DroppedItemPresentationMode effective(@Nullable DroppedItemPresentationMode mode) {
		return mode == null ? ConfigDefaults.Client.DROPPED_ITEM_PRESENTATION_MODE : mode;
	}

	@Override
	public String toString() {
		return super.toString().toLowerCase(Locale.ROOT);
	}
}
