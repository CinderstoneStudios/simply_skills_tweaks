package com.cinderstonestudios.simplyskillstweaks.skill;

import com.cinderstonestudios.simplyskillstweaks.config.SimplySkillsTweaksConfig;

/**
 * Class responsible for calculating the balanced damage scaling for the Righteous Hammers ability.
 * Supports four distinct archetypes via mutual exclusivity (max):
 * <ul>
 *  <li>Physical DPS (Warrior / Rogue, with soft-capped scaling)</li>
 *  <li>Tank (Pure Shield Tank / Blood Death Knight)</li>
 *  <li>Holy (Paladin / Priest)</li>
 *  <li>Lightning (Valkyrie)</li>
 * </ul>
 */
public final class RighteousHammersFormula {
    private RighteousHammersFormula() {
    }

    public static HammerBranchDamage calculate(SimplySkillsTweaksConfig config, CombatStats stats) {
        return new HammerBranchDamage(physical(config, stats), tank(config, stats), holy(config, stats), lightning(config, stats));
    }

    private static float physical(SimplySkillsTweaksConfig config, CombatStats stats) {
        float softCap = config.physicalSoftCapThreshold;
        if (stats.attackDamage() <= softCap) return stats.attackDamage() * config.physicalAttackMultiplier;
        return (softCap * config.physicalAttackMultiplier)
                + ((stats.attackDamage() - softCap) * config.physicalExcessMultiplier);
    }

    private static float tank(SimplySkillsTweaksConfig config, CombatStats stats) {
        float base = (stats.attackDamage() * config.tankAttackMultiplier)
                + (stats.maxHealth() * config.tankHealthMultiplier)
                + (stats.armor() * config.tankArmorMultiplier);
        return stats.holdingShield() ? base * config.shieldBonusMultiplier : base;
    }

    private static float holy(SimplySkillsTweaksConfig config, CombatStats stats) {
        return (stats.healingPower() * config.holySpellMultiplier)
                + (stats.armor() * config.holyArmorMultiplier);
    }

    private static float lightning(SimplySkillsTweaksConfig config, CombatStats stats) {
        return (stats.attackDamage() * config.lightningAttackMultiplier)
                + (stats.lightningPower() * config.lightningSpellMultiplier);
    }
}
