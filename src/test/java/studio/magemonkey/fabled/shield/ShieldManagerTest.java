package studio.magemonkey.fabled.shield;

import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;
import studio.magemonkey.fabled.testutil.MockedTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShieldManagerTest extends MockedTest {

    private ShieldEffect shield(Player player, String classifier) {
        ShieldEffect effect = new ShieldEffect("Shield", classifier, 1000, 0.2);
        plugin.getShieldManager().addEffect(player, effect, 100);
        return effect;
    }

    @Test
    void valuesScaledByOtherPlugins_areLeftAloneAndDoNotDrainTheShield() {
        Player       player = genPlayer("ShieldedFromDivinity");
        ShieldEffect effect = shield(player, "DIVINITY_defense_fire");

        // Divinity asks this about the player's defense value
        assertEquals(50, plugin.getShieldManager().scaleValue("DIVINITY_defense_fire", player, 50), 1e-9);
        assertEquals(1000, effect.getRemaining(), 1e-9);

        // ...and this about the incoming damage
        assertEquals(80,
                plugin.getShieldManager().scaleDamageForDefense("DIVINITY_defense_fire", player, 100),
                1e-9);
        assertEquals(980, effect.getRemaining(), 1e-9);
    }

    @Test
    void fabledsOwnValues_areStillAbsorbed() {
        Player player = genPlayer("ShieldedFromFabled");
        shield(player, "defense");

        assertEquals(80, plugin.getShieldManager().scaleValue("FABLED_defense", player, 100), 1e-9);
    }
}
