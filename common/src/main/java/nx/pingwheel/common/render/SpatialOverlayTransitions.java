package nx.pingwheel.common.render;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * Main-thread, bounded keyed visual transitions. Time is supplied by the caller;
 * no frame delta, game object, configuration or inventory operation is owned here.
 * An unchanged target follows one finite smoothstep interval, irrespective of
 * frame count. Retargeting starts at the currently displayed state, including
 * when a key reappears during its exit. Removed keys retain only their detached
 * paint data for one exit interval. At capacity, outgoing keys yield to visible
 * targets; excess targets are omitted in caller order, never retained unboundedly.
 */
public final class SpatialOverlayTransitions<K, V> {
	private static final double SELECTED_EXIT_TRAVEL = 48.0;
	private @Nullable String committedEntry;

	/** The current target ray; follower motion uses continuous polar angle and radius channels toward its target. */
	public record Ray(double originX, double originY, double unitX, double unitY) {
		public Ray {
			if (!Double.isFinite(originX) || !Double.isFinite(originY)
				|| !Double.isFinite(unitX) || !Double.isFinite(unitY)
				|| Math.abs(Math.hypot(unitX, unitY) - 1.0) > 1.0e-9) {
				throw new IllegalArgumentException("invalid visual ray");
			}
		}
	}

	public record Target<K, V>(K key, double x, double y, double scale, double alpha,
		double entryX, double entryY, V data, Ray ray, double backgroundAlpha) {

		/** Historical form: the background coverage starts at the foreground alpha. */
		public Target(K key, double x, double y, double scale, double alpha,
			double entryX, double entryY, V data, Ray ray) {
			this(key, x, y, scale, alpha, entryX, entryY, data, ray, alpha);
		}

		/** Historical form without a current ray. */
		public Target(K key, double x, double y, double scale, double alpha,
			double entryX, double entryY, V data) {
			this(key, x, y, scale, alpha, entryX, entryY, data, null, alpha);
		}

		public Target {
			Objects.requireNonNull(key, "key");
			Objects.requireNonNull(data, "data");
			if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(entryX)
				|| !Double.isFinite(entryY) || !Double.isFinite(scale) || scale <= 0.0
				|| !Double.isFinite(alpha) || alpha < 0.0 || alpha > 1.0
				|| !Double.isFinite(backgroundAlpha) || backgroundAlpha < 0.0 || backgroundAlpha > 1.0) {
				throw new IllegalArgumentException("invalid visual target");
			}
		}
	}

	/**
	 * A detached paint state; exiting states are never interactive. The
	 * independent {@code backgroundAlpha} is a normalized coverage in
	 * {@code [0, 1]}, never a paint multiplier.
	 */
	public record State<K, V>(K key, double x, double y, double scale, double alpha,
		boolean present, V data, double backgroundAlpha) {

		/** Historical form: the background coverage starts at the foreground alpha. */
		public State(K key, double x, double y, double scale, double alpha,
			boolean present, V data) {
			this(key, x, y, scale, alpha, present, data, alpha);
		}
	}

	private record Pose(double x, double y, double scale, double alpha, double backgroundAlpha) {}

	private final class Node {
		/** Shared motion channel timing; continuous retargets use bounded exponential progress. */
		private final class MotionChannel {
			double from;
			double to;
			long began;
			long sampled;

			void enter(double start, double target, long now, boolean reduceMotion) {
				from = reduceMotion ? target : start;
				to = target;
				began = sampled = now;
			}

			void translate(double delta) {
				from += delta;
				to += delta;
			}

			void retarget(double current, double target, long now, boolean reduceMotion) {
				if (reduceMotion) {
					from = target;
					to = target;
					began = now;
				} else if (target != to) {
					// Continuous moving targets must make time-based progress even when
					// every frame retargets a finite smoothstep near its zero slope.
					double fraction = 1.0 - Math.exp(-3.0 * Math.min(1.0, elapsed(now, sampled) / durationNanos));
					from = lerp(current, target, fraction);
					to = target;
					began = now;
				}
				sampled = now;
			}

			double at(long now) {
				double fraction = Math.min(1.0, elapsed(now, began) / durationNanos);
				return lerp(from, to, fraction * fraction * (3.0 - 2.0 * fraction));
			}
		}

		Pose from;
		Pose to;
		long began;
		boolean present = true;
		double entryX;
		double entryY;
		V data;
		Ray ray;
		double rayTargetX;
		double rayTargetY;
		final MotionChannel angleMotion = new MotionChannel();
		final MotionChannel radiusMotion = new MotionChannel();

		Node(Target<K, V> target, long now, boolean reduceMotion) {
			to = pose(target);
			from = reduceMotion ? to : new Pose(target.entryX(), target.entryY(),
				target.scale() * appearanceScale, 0.0, 0.0);
			began = now;
			updateData(target);
			if (target.ray() != null) {
				enterRay(target, now, reduceMotion, target.entryX(), target.entryY());
			}
		}

		void updateData(Target<K, V> target) {
			entryX = target.entryX();
			entryY = target.entryY();
			data = target.data();
		}

		Pose visualAt(long now) {
			double fraction = Math.min(1.0, elapsed(now, began) / durationNanos);
			double eased = fraction * fraction * (3.0 - 2.0 * fraction);
			return new Pose(lerp(from.x(), to.x(), eased), lerp(from.y(), to.y(), eased),
				lerp(from.scale(), to.scale(), eased), lerp(from.alpha(), to.alpha(), eased),
				lerp(from.backgroundAlpha(), to.backgroundAlpha(), eased));
		}

		Pose at(long now) {
			Pose visual = visualAt(now);
			if (ray == null) return visual;
			double angle = angleMotion.at(now);
			double radius = radiusMotion.at(now);
			boolean settled = angle == angleMotion.to && radius == radiusMotion.to;
			double x = settled ? rayTargetX : ray.originX() + Math.cos(angle) * radius;
			double y = settled ? rayTargetY : ray.originY() + Math.sin(angle) * radius;
			return new Pose(x, y, visual.scale(), visual.alpha(), visual.backgroundAlpha());
		}

		void enterRay(Target<K, V> target, long now, boolean reduceMotion, double startX, double startY) {
			ray = target.ray();
			rayTargetX = target.x();
			rayTargetY = target.y();
			Polar start = polar(ray, startX, startY);
			Polar end = targetPolar(target, ray);
			angleMotion.enter(start.angle(), nearestAngle(end.angle(), start.angle()), now, reduceMotion);
			radiusMotion.enter(start.radius(), end.radius(), now, reduceMotion);
		}

		void retargetRay(Target<K, V> target, long now, boolean reduceMotion) {
			Ray nextRay = target.ray();
			Pose displayed = at(now);
			if (ray == null) {
				enterRay(target, now, reduceMotion, displayed.x(), displayed.y());
				return;
			}

			Polar start = polar(nextRay, displayed.x(), displayed.y());
			Polar end = targetPolar(target, nextRay);
			angleMotion.retarget(start.angle(), nearestAngle(end.angle(), start.angle()), now, reduceMotion);
			radiusMotion.retarget(start.radius(), end.radius(), now, reduceMotion);
			ray = nextRay;
			rayTargetX = target.x();
			rayTargetY = target.y();
		}

		void retarget(Target<K, V> target, long now, boolean reduceMotion) {
			Ray nextRay = target.ray();
			if (nextRay != null) {
				retargetRay(target, now, reduceMotion);
			} else if (ray != null) {
				from = at(now);
				to = from;
				began = now;
				ray = null;
			}
			retarget(pose(target), now, reduceMotion);
			updateData(target);
		}

		void exit(K key, long now, boolean reduceMotion) {
			Pose current = at(now);
			double exitX = entryX;
			double exitY = entryY;
			if (data instanceof SpatialOverlayRenderer.NodePaint node && node.follower() != null
				&& key instanceof SpatialOverlayRenderer.VisualKey visualKey && visualKey.entry().equals(committedEntry)) {
				double originX = node.follower().originX();
				double originY = node.follower().originY();
				double dx = current.x() - originX;
				double dy = current.y() - originY;
				double distance = Math.hypot(dx, dy);
				if (distance < 1.0e-9) {
					dx = entryX - originX;
					dy = entryY - originY;
					distance = Math.hypot(dx, dy);
				}
				if (distance >= 1.0e-9) {
					double outward = distance + SELECTED_EXIT_TRAVEL;
					exitX = originX + dx / distance * outward;
					exitY = originY + dy / distance * outward;
				}
			}
			// Detach the last actual pose, not an old target or a live pointer ray.
			if (ray != null) {
				from = current;
				to = current;
				began = now;
				ray = null;
			}
			retarget(new Pose(exitX, exitY, to.scale() * appearanceScale, 0.0, 0.0), now, reduceMotion);
			present = false;
		}

		void retarget(Pose next, long now, boolean reduceMotion) {
			if (reduceMotion) {
				from = next;
				to = next;
				began = now;
			} else if (!next.equals(to)) {
				from = visualAt(now);
				to = next;
				began = now;
			}
		}

		void synchronizePosition() {
			// A non-input relayout must not combine old Cartesian anchors with
			// new paint geometry. Keep the finite scale/coverage interval intact.
			if (ray == null) {
				from = new Pose(to.x(), to.y(), from.scale(), from.alpha(), from.backgroundAlpha());
			} else {
				angleMotion.from = angleMotion.to;
				radiusMotion.from = radiusMotion.to;
			}
		}

		void translateGeometry(double x, double y) {
			entryX += x;
			entryY += y;
			if (ray == null) {
				from = translated(from, x, y);
				to = translated(to, x, y);
			} else {
				ray = new Ray(ray.originX() + x, ray.originY() + y, ray.unitX(), ray.unitY());
				rayTargetX += x;
				rayTargetY += y;
			}
		}

		private Polar targetPolar(Target<K, V> target, Ray ray) {
			double angle = Math.atan2(ray.unitY(), ray.unitX());
			double radius = (target.x() - ray.originX()) * ray.unitX()
				+ (target.y() - ray.originY()) * ray.unitY();
			return new Polar(angle, Math.max(0.0, radius));
		}

		private Polar polar(Ray ray, double x, double y) {
			double dx = x - ray.originX();
			double dy = y - ray.originY();
			double radius = Math.hypot(dx, dy);
			double angle = radius < 1.0e-9 ? Math.atan2(ray.unitY(), ray.unitX()) : Math.atan2(dy, dx);
			return new Polar(angle, radius);
		}

		private double nearestAngle(double target, double reference) {
			return target + Math.round((reference - target) / (Math.PI * 2.0)) * Math.PI * 2.0;
		}

		private record Polar(double angle, double radius) {}
	}

	private final long durationNanos;
	private final int capacity;
	private final double appearanceScale;
	private final Map<K, Node> nodes = new LinkedHashMap<>();
	private boolean hasTime;
	private long lastTime;

	public SpatialOverlayTransitions(long durationNanos, int capacity, double appearanceScale) {
		if (durationNanos <= 0 || capacity <= 0 || !Double.isFinite(appearanceScale)
			|| appearanceScale <= 0.0 || appearanceScale > 1.0) {
			throw new IllegalArgumentException("invalid transition bounds");
		}
		this.durationNanos = durationNanos;
		this.capacity = capacity;
		this.appearanceScale = appearanceScale;
	}

	/** Empty targets fade an inactive overlay; keep calling until {@link #isEmpty()}. */
	public List<State<K, V>> update(List<Target<K, V>> targets, long nowNanos, boolean reduceMotion) {
		return update(targets, nowNanos, reduceMotion, false);
	}

	void markCommitted(String entry) {
		committedEntry = entry;
	}

	void clearCommitted() {
		committedEntry = null;
	}

	/** Renderer relayout: commit all presented Cartesian anchors together, without snapping the visual channels. */
	List<State<K, V>> update(List<Target<K, V>> targets, long nowNanos, boolean reduceMotion,
		boolean synchronizeGeometry) {
		Objects.requireNonNull(targets, "targets");
		long now = hasTime ? Math.max(lastTime, nowNanos) : nowNanos;
		hasTime = true;
		lastTime = now;
		nodes.entrySet().removeIf(entry -> !entry.getValue().present
			&& elapsed(now, entry.getValue().began) >= durationNanos);

		Set<K> visible = new LinkedHashSet<>();
		List<Target<K, V>> admitted = new ArrayList<>();
		for (Target<K, V> target : targets) {
			Objects.requireNonNull(target, "target");
			if (visible.size() >= capacity) {
				break;
			}
			if (visible.add(target.key())) {
				admitted.add(target);
			}
		}

		for (Map.Entry<K, Node> entry : nodes.entrySet()) {
			Node node = entry.getValue();
			if (!visible.contains(entry.getKey()) && node.present) {
				node.exit(entry.getKey(), now, reduceMotion);
			}
		}
		if (reduceMotion) {
			nodes.entrySet().removeIf(entry -> !entry.getValue().present);
		}

		for (Target<K, V> target : admitted) {
			Node node = nodes.get(target.key());
			if (node == null) {
				if (nodes.size() >= capacity) {
					var iterator = nodes.entrySet().iterator();
					while (iterator.hasNext()) {
						if (!visible.contains(iterator.next().getKey())) {
							iterator.remove();
							break;
						}
					}
				}
				node = new Node(target, now, reduceMotion);
				nodes.put(target.key(), node);
			} else {
				node.retarget(target, now, reduceMotion);
				node.present = true;
			}
			if (synchronizeGeometry) node.synchronizePosition();
		}

		List<State<K, V>> states = new ArrayList<>(nodes.size());
		// Outgoing content is painted underneath currently presented content.
		for (boolean present : new boolean[] { false, true }) {
			for (Map.Entry<K, Node> entry : nodes.entrySet()) {
				Node node = entry.getValue();
				if (node.present == present) {
					Pose pose = node.at(now);
					states.add(new State<>(entry.getKey(), pose.x(), pose.y(), pose.scale(), pose.alpha(),
						node.present, node.data, pose.backgroundAlpha()));
				}
			}
		}
		return List.copyOf(states);
	}

	public int retainedSize() {
		return nodes.size();
	}

	public boolean isEmpty() {
		return nodes.isEmpty();
	}

	/** Replace retained paint data without changing a node's pose, timing or lifetime. */
	void updatePaintData(K key, V data) {
		Objects.requireNonNull(data, "data");
		Node node = nodes.get(key);
		if (node != null) node.data = data;
	}

	/** A shared GUI-center rebase, including detached paint, with no animation/input time or channel change. */
	void translateGeometry(double deltaX, double deltaY) {
		if (!Double.isFinite(deltaX) || !Double.isFinite(deltaY)) throw new IllegalArgumentException("invalid geometry translation");
		for (Node node : nodes.values()) node.translateGeometry(deltaX, deltaY);
	}

	/** Hard disposal (disconnect/screen/world change), not the normal visual exit. */
	public void clear() {
		nodes.clear();
		hasTime = false;
		lastTime = 0L;
	}

	private static <K, V> Pose pose(Target<K, V> target) {
		return new Pose(target.ray() == null ? target.x() : 0.0, target.ray() == null ? target.y() : 0.0,
			target.scale(), target.alpha(), target.backgroundAlpha());
	}

	private static Pose translated(Pose pose, double x, double y) {
		return new Pose(pose.x() + x, pose.y() + y, pose.scale(), pose.alpha(), pose.backgroundAlpha());
	}

	private static double elapsed(long now, long began) {
		if (now <= began) {
			return 0.0;
		}
		long difference = now - began;
		return difference < 0L ? Double.MAX_VALUE : difference;
	}

	private static double lerp(double from, double to, double fraction) {
		return from + (to - from) * fraction;
	}
}
