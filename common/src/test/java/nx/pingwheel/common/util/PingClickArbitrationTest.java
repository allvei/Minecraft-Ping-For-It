package nx.pingwheel.common.util;

import nx.pingwheel.common.interaction.state.PingInteractionPhase;
import org.junit.jupiter.api.Test;
import org.lwjgl.glfw.GLFW;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PingClickArbitrationTest {

	@Test
	void sharedEligibleClaimsWhenOnlyPickMappingReceivedTheEdge() {
		PingClickArbitration.Plan plan = PingClickArbitration.plan(true, true);

		assertTrue(plan.consumePick());
		assertTrue(plan.consumeCustom());
		assertTrue(plan.claims(true, false));
	}

	@Test
	void sharedEligibleClaimsWhenOnlyCustomMappingReceivedTheEdge() {
		PingClickArbitration.Plan plan = PingClickArbitration.plan(true, true);

		assertTrue(plan.claims(false, true));
		assertTrue(plan.claims(true, true));
	}

	@Test
	void sharedIneligibleLeavesPickForVanillaAndDrainsCustomWithoutClaiming() {
		PingClickArbitration.Plan plan = PingClickArbitration.plan(true, false);

		assertFalse(plan.consumePick());
		assertTrue(plan.consumeCustom());
		assertFalse(plan.claims(false, true));
	}

	@Test
	void dedicatedBindingConsumesAndClaimsOnlyItsCustomMapping() {
		PingClickArbitration.Plan plan = PingClickArbitration.plan(false, true);

		assertFalse(plan.consumePick());
		assertTrue(plan.consumeCustom());
		assertTrue(plan.claims(false, true));
		assertFalse(plan.claims(false, false));
	}

	@Test
	void escapeCancellationRequiresAnOpenFocusedInGameSelectorPress() {
		assertTrue(InputUtils.shouldCancelOpenSelectorEscape(PingInteractionPhase.WHEEL_OPEN,
			7, 7, GLFW.GLFW_KEY_ESCAPE, GLFW.GLFW_PRESS, false, true));
		assertFalse(InputUtils.shouldCancelOpenSelectorEscape(PingInteractionPhase.PRESSED,
			7, 7, GLFW.GLFW_KEY_ESCAPE, GLFW.GLFW_PRESS, false, true));
		assertFalse(InputUtils.shouldCancelOpenSelectorEscape(PingInteractionPhase.WHEEL_OPEN,
			7, 7, GLFW.GLFW_KEY_ESCAPE, GLFW.GLFW_REPEAT, false, true));
		assertFalse(InputUtils.shouldCancelOpenSelectorEscape(PingInteractionPhase.WHEEL_OPEN,
			7, 7, GLFW.GLFW_KEY_A, GLFW.GLFW_PRESS, false, true));
		assertFalse(InputUtils.shouldCancelOpenSelectorEscape(PingInteractionPhase.WHEEL_OPEN,
			7, 8, GLFW.GLFW_KEY_ESCAPE, GLFW.GLFW_PRESS, false, true));
		assertFalse(InputUtils.shouldCancelOpenSelectorEscape(PingInteractionPhase.WHEEL_OPEN,
			7, 7, GLFW.GLFW_KEY_ESCAPE, GLFW.GLFW_PRESS, true, true));
		assertFalse(InputUtils.shouldCancelOpenSelectorEscape(PingInteractionPhase.WHEEL_OPEN,
			7, 7, GLFW.GLFW_KEY_ESCAPE, GLFW.GLFW_PRESS, false, false));
	}

}
