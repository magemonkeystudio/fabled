package studio.magemonkey.fabled.dynamic.mechanic;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import studio.magemonkey.codex.mccore.config.parse.DataSection;
import studio.magemonkey.fabled.dynamic.DynamicSkill;
import studio.magemonkey.fabled.testutil.MockedTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PotionMechanicTest extends MockedTest {
    private Player caster;
    private Player target;

    @BeforeEach
    public void setup() {
        caster = genPlayer("Travja");
        target = genPlayer("goflish");
    }

    private PotionMechanic getMechanic(double seconds) {
        PotionMechanic mechanic = new PotionMechanic();
        DynamicSkill   skill    = new DynamicSkill("Potion");
        DataSection    config   = new DataSection();
        DataSection    settings = new DataSection();
        settings.set("potion", "Speed");
        settings.set("tier-base", 2);
        settings.set("seconds-base", seconds);
        config.set("data", settings);
        mechanic.load(skill, config);
        return mechanic;
    }

    @Test
    void toTicks_positiveSeconds_convertsToTicks() {
        assertEquals(60, PotionMechanic.toTicks(3));
        assertEquals(10, PotionMechanic.toTicks(0.5));
        assertEquals(0, PotionMechanic.toTicks(0));
    }

    @Test
    void toTicks_negativeSeconds_isInfinite() {
        assertEquals(PotionEffect.INFINITE_DURATION, PotionMechanic.toTicks(-1));
        assertEquals(PotionEffect.INFINITE_DURATION, PotionMechanic.toTicks(-5));
    }

    @Test
    void execute_positiveSeconds_appliesTimedEffect() {
        boolean result = getMechanic(3).execute(caster, 1, List.of(target), false);

        assertTrue(result);
        PotionEffect effect = target.getPotionEffect(PotionEffectType.SPEED);
        assertNotNull(effect);
        assertEquals(60, effect.getDuration());
        assertEquals(1, effect.getAmplifier());
    }

    @Test
    void execute_negativeOneSeconds_appliesInfiniteEffect() {
        boolean result = getMechanic(-1).execute(caster, 1, List.of(target), false);

        assertTrue(result);
        PotionEffect effect = target.getPotionEffect(PotionEffectType.SPEED);
        assertNotNull(effect);
        assertTrue(effect.isInfinite());
        assertEquals(1, effect.getAmplifier());
    }
}
