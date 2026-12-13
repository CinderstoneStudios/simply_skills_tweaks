package com.cinderstonestudios.simplyskillstweaks.skill;

import com.cinderstonestudios.simplyskillstweaks.config.SimplySkillsTweaksConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RighteousHammersFormulaTest {
    private static final float TOLERANCE = 1e-4f;

    private final SimplySkillsTweaksConfig config = new SimplySkillsTweaksConfig();

    @Test
    void highAttackDamageWinsWithThePhysicalBranch() {
        HammerBranchDamage damage = calculate(new CombatStats(40, 20, 0, 0, 0, false));

        assertEquals(HammerBranch.PHYSICAL, damage.winner());
        assertEquals(16f, damage.amount(), TOLERANCE);
    }

    @Test
    void highHealthAndArmorWinWithTheTankBranch() {
        HammerBranchDamage damage = calculate(new CombatStats(2, 400, 30, 0, 0, false));

        assertEquals(HammerBranch.TANK, damage.winner());
        assertEquals(11.5f, damage.amount(), TOLERANCE);
    }

    @Test
    void highHealingPowerWinsWithTheHolyBranch() {
        HammerBranchDamage damage = calculate(new CombatStats(2, 20, 10, 50, 0, false));

        assertEquals(HammerBranch.HOLY, damage.winner());
        assertEquals(50f, damage.amount(), TOLERANCE);
    }

    @Test
    void highLightningPowerWinsWithTheLightningBranch() {
        HammerBranchDamage damage = calculate(new CombatStats(2, 20, 10, 0, 50, false));

        assertEquals(HammerBranch.LIGHTNING, damage.winner());
        assertEquals(10.3f, damage.amount(), TOLERANCE);
    }

    @Test
    void armorAddsToTheHolyBranch() {
        float heavyArmor = calculate(new CombatStats(2, 20, 40, 50, 0, false)).holy();
        float lightArmor = calculate(new CombatStats(2, 20, 10, 50, 0, false)).holy();

        assertEquals(7.5f, heavyArmor - lightArmor, TOLERANCE);
    }

    @Test
    void armorDoesNotAddToTheLightningBranch() {
        assertEquals(10.3f, calculate(new CombatStats(2, 20, 40, 0, 50, false)).lightning(), TOLERANCE);
        assertEquals(10.3f, calculate(new CombatStats(2, 20, 10, 0, 50, false)).lightning(), TOLERANCE);
    }

    @Test
    void attackDamageAddsToTheLightningBranch() {
        float withAttack = calculate(new CombatStats(100, 20, 0, 0, 50, false)).lightning();
        float withoutAttack = calculate(new CombatStats(0, 20, 0, 0, 50, false)).lightning();

        assertEquals(15f, withAttack - withoutAttack, TOLERANCE);
    }

    @Test
    void aboveTheSoftCapLightningWinsPast150LightningPower() {
        assertEquals(HammerBranch.LIGHTNING, calculate(new CombatStats(190, 20, 0, 0, 160, false)).winner());
        assertEquals(HammerBranch.PHYSICAL, calculate(new CombatStats(190, 20, 0, 0, 140, false)).winner());
    }

    @Test
    void attackDamageBelowTheSoftCapScalesFully() {
        assertEquals(40f, physicalDamage(100), TOLERANCE);
    }

    @Test
    void attackDamageAtTheSoftCapScalesFully() {
        assertEquals(48f, physicalDamage(120), TOLERANCE);
    }

    @Test
    void attackDamageAboveTheSoftCapScalesOnlyTheExcessByTheExcessMultiplier() {
        assertEquals(63f, physicalDamage(220), TOLERANCE);
    }

    @Test
    void aShieldInTheOffhandMultipliesTheTankBranch() {
        float withoutShield = calculate(new CombatStats(2, 400, 30, 0, 0, false)).tank();
        float withShield = calculate(new CombatStats(2, 400, 30, 0, 0, true)).tank();

        assertEquals(withoutShield * 1.25f, withShield, TOLERANCE);
    }

    @Test
    void aPlayerWithNoStatsGetsThePhysicalBranch() {
        HammerBranchDamage damage = calculate(new CombatStats(0, 0, 0, 0, 0, false));

        assertEquals(HammerBranch.PHYSICAL, damage.winner());
        assertEquals(0f, damage.amount(), TOLERANCE);
    }

    @Test
    void tiesGoInDeclarationOrder() {
        zeroAllMultipliers();
        config.tankArmorMultiplier = 0.3f;
        config.holyArmorMultiplier = 0.3f;
        assertEquals(HammerBranch.TANK, calculate(new CombatStats(10, 20, 10, 0, 0, false)).winner());

        zeroAllMultipliers();
        config.holySpellMultiplier = 0.6f;
        config.lightningSpellMultiplier = 0.6f;
        assertEquals(HammerBranch.HOLY, calculate(new CombatStats(0, 20, 0, 10, 10, false)).winner());
    }

    private void zeroAllMultipliers() {
        config.physicalAttackMultiplier = 0f;
        config.physicalExcessMultiplier = 0f;
        config.tankAttackMultiplier = 0f;
        config.tankHealthMultiplier = 0f;
        config.tankArmorMultiplier = 0f;
        config.holySpellMultiplier = 0f;
        config.holyArmorMultiplier = 0f;
        config.lightningAttackMultiplier = 0f;
        config.lightningSpellMultiplier = 0f;
    }

    private HammerBranchDamage calculate(CombatStats stats) {
        return RighteousHammersFormula.calculate(config, stats);
    }

    private float physicalDamage(float attackDamage) {
        return calculate(new CombatStats(attackDamage, 20, 0, 0, 0, false)).physical();
    }
}
