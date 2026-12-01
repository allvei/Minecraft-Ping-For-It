package nx.pingwheel.common.config;

import java.util.Locale;

public enum WheelNavigationMode {
	CLICK, MOUSE_MOVEMENT;

	public static WheelNavigationMode get(String name) {
		for (WheelNavigationMode mode : values()) if (mode.name().equalsIgnoreCase(name)) return mode;
		return null;
	}

	public static WheelNavigationMode effective(WheelNavigationMode mode) {
		return mode == null ? ConfigDefaults.Client.WHEEL_NAVIGATION_MODE : mode;
	}

	@Override public String toString() { return super.toString().toLowerCase(Locale.ROOT); }
}
