/**
 * Fabled
 * studio.magemonkey.fabled.dynamic.mechanic.PotionMechanic
 * <p>
 * The MIT License (MIT)
 * <p>
 * © 2026 VoidEdge
 * <p>
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software") to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * <p>
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 * <p>
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */
package studio.magemonkey.fabled.dynamic.mechanic;

import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;
import java.util.Locale;

/**
 * Executes child components after a delay
 */
public class PotionMechanic extends MechanicComponent {
    private static final String POTION  = "potion";
    private static final String AMBIENT = "ambient";
    private static final String TIER    = "tier";
    private static final String SECONDS = "seconds";

    /**
     * Duration used for "infinite" effects. Minecraft 1.19.4+ exposes a true infinite duration
     * ({@code PotionEffect.INFINITE_DURATION}, shown as ∞). Older servers have no such concept, so we
     * fall back to the longest duration they can represent. The field is looked up reflectively because
     * it is a compile-time constant and would otherwise be inlined regardless of the server version.
     */
    static final int INFINITE_TICKS = resolveInfiniteTicks();

    private static int resolveInfiniteTicks() {
        try {
            return PotionEffect.class.getField("INFINITE_DURATION").getInt(null);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return Integer.MAX_VALUE;
        }
    }

    /**
     * Converts the configured duration in seconds into ticks. Negative values (e.g. -1) mean the
     * effect should last forever, matching how flag durations treat negative values.
     *
     * @param seconds configured duration in seconds
     * @return duration in ticks
     */
    static int toTicks(double seconds) {
        if (seconds < 0) {
            return INFINITE_TICKS;
        }
        return (int) (seconds * 20);
    }

    @Override
    public String getKey() {
        return "potion";
    }

    /**
     * Executes the component
     *
     * @param caster  caster of the skill
     * @param level   level of the skill
     * @param targets targets to apply to
     * @param force
     * @return true if applied to something, false otherwise
     */
    @Override
    public boolean execute(LivingEntity caster, int level, List<LivingEntity> targets, boolean force) {
        if (targets.size() == 0) {
            return false;
        }

        try {
            PotionEffectType potion = PotionEffectType.getByName(settings.getString(POTION, "Absorption")
                    .toUpperCase(Locale.US)
                    .replace(' ', '_'));
            int     tier    = (int) parseValues(caster, TIER, level, 1) - 1;
            double  seconds = parseValues(caster, SECONDS, level, 3.0);
            boolean ambient = settings.getBool(AMBIENT, true);
            int     ticks   = toTicks(seconds);
            for (LivingEntity target : targets) {
                target.addPotionEffect(new PotionEffect(potion, ticks, tier, ambient, ambient));
            }
            return targets.size() > 0;
        } catch (Exception ex) {
            return false;
        }
    }
}
