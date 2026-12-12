package com.cinderstonestudios.simplyskillstweaks.skill;

import com.cinderstonestudios.simplyskillstweaks.SimplySkillsTweaks;
import com.cinderstonestudios.simplyskillstweaks.config.SimplySkillsTweaksConfig;
import com.cinderstonestudios.simplyskillstweaks.config.SimplySkillsTweaksConfigRegistry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

public final class HammerProjectile {
    private static final String PHYSICAL_SPELL = SimplySkillsTweaks.MOD_ID + ":righteous_hammer_physical";
    private static final Map<HammerBranch, String> SPELL_IDS = new EnumMap<>(Map.of(
            HammerBranch.PHYSICAL, PHYSICAL_SPELL,
            HammerBranch.TANK, PHYSICAL_SPELL,
            HammerBranch.HOLY, SimplySkillsTweaks.MOD_ID + ":righteous_hammer_holy",
            HammerBranch.LIGHTNING, SimplySkillsTweaks.MOD_ID + ":righteous_hammer_lightning"
    ));

    private HammerProjectile() {
    }

    public static String spellIdFor(HammerBranch branch) {
        return SPELL_IDS.get(branch);
    }

    public static String choose(SimplySkillsTweaksConfig config, Supplier<CombatStats> stats, String originalSpellId) {
        if (!config.toggleNewHammerFormula || !config.toggleNewHammerProjectile) return originalSpellId;
        return spellIdFor(RighteousHammersFormula.calculate(config, stats.get()).winner());
    }

    public static String pick(Player player, String originalSpellId) {
        if (!(player instanceof ServerPlayer serverPlayer)) return originalSpellId;
        return choose(SimplySkillsTweaksConfigRegistry.CONFIG.get(), () -> CombatStatsReader.read(serverPlayer), originalSpellId);
    }
}
