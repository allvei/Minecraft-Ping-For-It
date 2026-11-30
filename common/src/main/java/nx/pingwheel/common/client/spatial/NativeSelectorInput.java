package nx.pingwheel.common.client.spatial;

import java.util.Objects;

/** Absolute window callbacks to owned GUI deltas; no Minecraft or native callback dependency. */
public final class NativeSelectorInput {

	public interface Sink {
		void moveGui(double deltaX, double deltaY, long nowMillis);
		/** Absolute system-cursor synchronization is a discontinuity, never physical travel. */
		default void alignGuiTo(double x, double y, long nowMillis) {}
		void scrollRows(double rows, long nowMillis);
	}

	/** A changed window, scale, focus or capture state invalidates the previous sample. */
	public record Frame(long window, int windowWidth, int windowHeight, int guiWidth, int guiHeight,
		boolean focused, boolean grabbed, boolean nativeOwned) {
		/** Compatibility for headless input callers that already supply owned capture. */
		public Frame(long window, int windowWidth, int windowHeight, int guiWidth, int guiHeight, boolean focused, boolean grabbed) {
			this(window, windowWidth, windowHeight, guiWidth, guiHeight, focused, grabbed, true);
		}
		public Frame {
			if (windowWidth <= 0 || windowHeight <= 0 || guiWidth <= 0 || guiHeight <= 0)
				throw new IllegalArgumentException("window and GUI dimensions must be positive");
		}
	}

	private final Sink sink;
	private final double inputScale;
	private final boolean systemCursor;
	private boolean owned;
	private Frame frame;
	private boolean primed;
	private double lastX;
	private double lastY;

	public NativeSelectorInput(Sink sink) { this(sink, 1.0); }
	public NativeSelectorInput(Sink sink, double inputScale) { this(sink, inputScale, false); }
	public NativeSelectorInput(Sink sink, double inputScale, boolean systemCursor) {
		this.sink = Objects.requireNonNull(sink);
		if (!Double.isFinite(inputScale) || inputScale <= 0.0)
			throw new IllegalArgumentException("input scale must be finite and positive");
		this.inputScale = inputScale;
		this.systemCursor = systemCursor;
	}

	/** Call after open or any ownership/cursor warp; the first accepted position has zero travel. */
	public void open() { owned = true; rePrime(); }
	public void release() { owned = false; rePrime(); }
	public void rePrime() { primed = false; frame = null; }
	public boolean ownsInput() { return owned; }
	public boolean usesSystemCursor() { return systemCursor; }

	/** Sample the settled native virtual coordinates so the first actual movement is not discarded. */
	public void prime(double x, double y, Frame current) {
		rePrime();
		onMove(current.window(), x, y, current, 0);
	}

	/** Also call on focus/capture/resize changes when no mouse callback is delivered. */
	public void synchronize(Frame current) {
		Objects.requireNonNull(current);
		if (!current.equals(frame)) { primed = false; frame = current; }
		if (!current.focused() || current.grabbed() || !current.nativeOwned()) primed = false;
	}

	/** Return true only for the current window while input is actually owned. */
	public boolean onMove(long window, double x, double y, Frame current, long nowMillis) {
		synchronize(current);
		if (!owned || window != current.window() || !current.focused() || current.grabbed() || !current.nativeOwned()) return false;
		if (!Double.isFinite(x) || !Double.isFinite(y)) { primed = false; return true; }
		if (!primed) {
			lastX = x; lastY = y; primed = true;
			if (systemCursor) alignSystemCursor(x, y, current, nowMillis);
			return true;
		}
		double dx = (x - lastX) * current.guiWidth() / current.windowWidth();
		double dy = (y - lastY) * current.guiHeight() / current.windowHeight();
		lastX = x; lastY = y;
		if (systemCursor) {
			if (dx != 0.0 || dy != 0.0) sink.moveGui(dx, dy, nowMillis);
			else alignSystemCursor(x, y, current, nowMillis);
			return true;
		}
		if (dx != 0.0 || dy != 0.0) sink.moveGui(dx * inputScale, dy * inputScale, nowMillis);
		return true;
	}

	private void alignSystemCursor(double x, double y, Frame current, long nowMillis) {
		sink.alignGuiTo((x - current.windowWidth() / 2.0) * current.guiWidth() / current.windowWidth(),
			(y - current.windowHeight() / 2.0) * current.guiHeight() / current.windowHeight(), nowMillis);
	}

	/** Native positive-up vertical units become positive-down rows exactly once, only when owned. */
	public boolean onScroll(long window, double horizontal, double vertical, Frame current, long nowMillis) {
		synchronize(current);
		if (!owned || window != current.window() || !current.focused() || current.grabbed() || !current.nativeOwned()) return false;
		if (Double.isFinite(vertical) && vertical != 0.0) sink.scrollRows(-vertical, nowMillis);
		return true;
	}
}
