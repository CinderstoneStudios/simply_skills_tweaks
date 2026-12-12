package com.cinderstonestudios.simplyskillstweaks.skill;

import net.fabricmc.fabric.api.tag.convention.v1.ConventionalItemTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.spell_power.api.SpellPower;
import net.spell_power.api.SpellSchool;
import net.spell_power.api.SpellSchools;

public final class CombatStatsReader {
    private CombatStatsReader() {
    }

    public static CombatStats read(ServerPlayer player) {
        return new CombatStats(
                (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE),
                (float) player.getAttributeValue(Attributes.MAX_HEALTH),
                (float) player.getAttributeValue(Attributes.ARMOR),
                spellPower(player, SpellSchools.HEALING),
                spellPower(player, SpellSchools.LIGHTNING),
                isHoldingShield(player)
        );
    }

    /**
     * Retrieves the non-crit Spell Power value of the given spell school.
     *
     * @param player The caster server player.
     * @param school The spell school to read.
     * @return The Spell Power value.
     */
    private static float spellPower(ServerPlayer player, SpellSchool school) {
        return (float) SpellPower.getSpellPower(school, player).baseValue();
    }

    /**
     * Checks if the player is holding a shield in their off-hand.
     * Checks both vanilla/modded ShieldItem instances and items matching the conventional 'c:shields' tag.
     *
     * @param player The player to inspect.
     * @return true if holding a shield in off-hand, false otherwise.
     */
    private static boolean isHoldingShield(ServerPlayer player) {
        ItemStack offhand = player.getOffhandItem();
        if (offhand.isEmpty()) return false;

        return offhand.getItem() instanceof ShieldItem || offhand.is(ConventionalItemTags.SHIELDS);
    }
}
