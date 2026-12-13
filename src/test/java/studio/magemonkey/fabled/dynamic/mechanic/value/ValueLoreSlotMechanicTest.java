package studio.magemonkey.fabled.dynamic.mechanic.value;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import studio.magemonkey.fabled.api.CastData;
import studio.magemonkey.fabled.api.Settings;
import studio.magemonkey.fabled.dynamic.DynamicSkill;
import studio.magemonkey.fabled.dynamic.EffectComponent;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

class ValueLoreSlotMechanicTest {
    private static final int SLOT = 9;

    private Settings                   settings;
    private Player                     caster;
    private PlayerInventory            inventory;
    private ValueLoreSlotMechanic      mechanic;
    // Cast data for a Player requires Fabled to be enabled, so back it with a plain entity instead
    private CastData                   castData;
    private MockedStatic<DynamicSkill> dynamicSkill;

    @BeforeEach
    void setUp() throws NoSuchFieldException, IllegalAccessException {
        settings = mock(Settings.class);
        when(settings.has("key")).thenReturn(true);
        when(settings.getString("key")).thenReturn("damage");
        when(settings.getInt("slot")).thenReturn(SLOT);
        when(settings.getString(anyString(), anyString())).thenAnswer(ans -> ans.getArgument(1));
        when(settings.getBool(anyString(), anyBoolean())).thenAnswer(ans -> ans.getArgument(1));

        caster = mock(Player.class);
        when(caster.getEntityId()).thenReturn(1);

        inventory = mock(PlayerInventory.class);
        when(caster.getInventory()).thenReturn(inventory);

        castData = new CastData(mock(LivingEntity.class));
        dynamicSkill = mockStatic(DynamicSkill.class);
        dynamicSkill.when(() -> DynamicSkill.getCastData(any())).thenReturn(castData);

        mechanic = spy(new ValueLoreSlotMechanic());
        doReturn(2d).when(mechanic).parseValues(caster, "multiplier", 1, 1);

        Field settingsField = EffectComponent.class.getDeclaredField("settings");
        settingsField.setAccessible(true);
        settingsField.set(mechanic, settings);
    }

    @AfterEach
    void tearDown() {
        dynamicSkill.close();
    }

    @Test
    void execute_usesFirstLoreMatchByDefault() {
        ItemStack item = mockLoreItem("Damage: 2", "Damage: 5");
        when(inventory.getItem(SLOT)).thenReturn(item);

        boolean result = mechanic.execute(caster, 1, List.of(caster), false);

        assertTrue(result);
        assertEquals(4, castData.getDouble("damage"));
    }

    @Test
    void execute_sumAllAddsMatchesAcrossLoreLines() {
        when(settings.getBool("sum-all", false)).thenReturn(true);
        ItemStack item = mockLoreItem("Damage: 2", "Flavor text", "Damage: 5.5");
        when(inventory.getItem(SLOT)).thenReturn(item);

        boolean result = mechanic.execute(caster, 1, List.of(caster), false);

        assertTrue(result);
        assertEquals(15, castData.getDouble("damage"));
    }

    private ItemStack mockLoreItem(String... loreLines) {
        ItemStack item = mock(ItemStack.class);
        ItemMeta  meta = mock(ItemMeta.class);

        when(item.hasItemMeta()).thenReturn(true);
        when(item.getItemMeta()).thenReturn(meta);
        when(meta.hasLore()).thenReturn(true);
        when(meta.getLore()).thenReturn(List.of(loreLines));

        return item;
    }
}
