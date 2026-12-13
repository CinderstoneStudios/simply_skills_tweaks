package com.cinderstonestudios.simplyskillstweaks.config;

import com.stalemated.lib.config.annotation.Comment;
import com.stalemated.lib.config.annotation.EnabledIf;
import com.stalemated.lib.config.annotation.Format;
import com.stalemated.lib.config.annotation.RangeFloat;
import com.stalemated.lib.config.annotation.Sync;
import com.stalemated.lib.config.annotation.Title;
import com.stalemated.lib.config.network.SyncMode;

@Sync(SyncMode.OVERRIDE_CLIENT)
public class SimplySkillsTweaksConfig {
    @Title("general")
    @Comment("""
            Toggles the new Righteous Hammers formula.

            Formula breakdown:
              Final Damage = max(Physical Branch, Tank Branch, Holy Branch, Lightning Branch)

              1. Physical Branch (with anti-exploit soft-cap):
                 If Attack Damage <= physicalSoftCapThreshold:
                    Damage = Attack Damage * physicalAttackMultiplier
                 Else:
                    Damage = (physicalSoftCapThreshold * physicalAttackMultiplier)
                           + ((Attack Damage - physicalSoftCapThreshold) * physicalExcessMultiplier)

              2. Defensive Tank Branch:
                 Base = (Attack Damage * tankAttackMultiplier)
                      + (Max Health * tankHealthMultiplier)
                      + (Armor * tankArmorMultiplier)
                 Damage = Base * (isHoldingShield ? shieldBonusMultiplier : 1.0)

              3. Holy Branch:
                 Damage = (Healing Spell Power * holySpellMultiplier)
                        + (Armor * holyArmorMultiplier)

              4. Lightning Branch:
                 Damage = (Attack Damage * lightningAttackMultiplier)
                        + (Lightning Spell Power * lightningSpellMultiplier)
            """)
    public boolean toggleNewHammerFormula = true;

    @Comment("""
            Casts a Righteous Hammers projectile that matches the winning branch: Physical (also for Tank), Holy or Lightning
            Needs toggleNewHammerFormula. If either is disabled, the original Simply Skills projectile is cast""")
    @EnabledIf("toggleNewHammerFormula")
    public boolean toggleNewHammerProjectile = true;

    @Comment("Enables debug logging")
    public boolean debugLogging = false;

    @Title("physical")
    @Comment("Physical attack damage multiplier up to the soft-cap threshold (Default: 0.40, Vanilla was 0.80)")
    @EnabledIf("toggleNewHammerFormula")
    @RangeFloat(min = 0.0f, max = 2.0f, step = 0.05f)
    public float physicalAttackMultiplier = 0.40f;

    @Comment("Attack damage threshold where physical soft-cap begins (Default: 120.0)")
    @EnabledIf("toggleNewHammerFormula")
    @RangeFloat(min = 20.0f, max = 500.0f, step = 5.0f)
    @Format("%.1f")
    public float physicalSoftCapThreshold = 120.0f;

    @Comment("Diminishing multiplier for attack damage exceeding the soft-cap threshold (Default: 0.15)")
    @EnabledIf("toggleNewHammerFormula")
    @RangeFloat(min = 0.0f, max = 1.0f, step = 0.05f)
    public float physicalExcessMultiplier = 0.15f;

    @Title("tank")
    @Comment("Residual attack damage multiplier for tanks (Default: 0.05)")
    @EnabledIf("toggleNewHammerFormula")
    @RangeFloat(min = 0.0f, max = 1.0f, step = 0.01f)
    public float tankAttackMultiplier = 0.05f;

    @Comment("Max Health multiplier for tanks (Default: 0.006)")
    @EnabledIf("toggleNewHammerFormula")
    @RangeFloat(min = 0.0f, max = 0.10f, step = 0.001f)
    public float tankHealthMultiplier = 0.006f;

    @Comment("Armor multiplier for tanks (Default: 0.30)")
    @EnabledIf("toggleNewHammerFormula")
    @RangeFloat(min = 0.0f, max = 2.0f, step = 0.05f)
    public float tankArmorMultiplier = 0.30f;

    @Comment("Bonus damage multiplier when holding a Shield in off-hand (Default: 1.25 = +25%)")
    @EnabledIf("toggleNewHammerFormula")
    @RangeFloat(min = 1.0f, max = 3.0f, step = 0.05f)
    public float shieldBonusMultiplier = 1.25f;

    @Title("holy")
    @Comment("Healing spell power multiplier for Holy builds (Default: 0.95)")
    @EnabledIf("toggleNewHammerFormula")
    @RangeFloat(min = 0.0f, max = 3.0f, step = 0.05f)
    public float holySpellMultiplier = 0.95f;

    @Comment("Armor multiplier for Holy builds (Default: 0.25)")
    @EnabledIf("toggleNewHammerFormula")
    @RangeFloat(min = 0.0f, max = 2.0f, step = 0.05f)
    public float holyArmorMultiplier = 0.25f;

    @Title("lightning")
    @Comment("""
            Attack damage multiplier for Lightning builds (Default: 0.15)
            Equal to physicalExcessMultiplier, Lightning beats Physical above the soft-cap at a fixed Lightning spell power (150 with the defaults)
            Lower values need more Lightning spell power as attack damage grows. Higher values let attack damage alone win the Lightning branch, which then casts a lightning projectile with little Lightning spell power behind it""")
    @EnabledIf("toggleNewHammerFormula")
    @RangeFloat(min = 0.0f, max = 1.0f, step = 0.05f)
    public float lightningAttackMultiplier = 0.15f;

    @Comment("Lightning spell power multiplier for Lightning builds (Default: 0.20)")
    @EnabledIf("toggleNewHammerFormula")
    @RangeFloat(min = 0.0f, max = 3.0f, step = 0.05f)
    public float lightningSpellMultiplier = 0.20f;
}
