package com.cinderstonestudios.simplyskillstweaks.skill;

import com.cinderstonestudios.simplyskillstweaks.config.SimplySkillsTweaksConfig;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class HammerProjectileTest {
    private static final String ORIGINAL = "simplyskills:righteous_hammer_projectile";
    private static final String PHYSICAL = "simply_skills_tweaks:righteous_hammer_physical";
    private static final String HOLY = "simply_skills_tweaks:righteous_hammer_holy";
    private static final String LIGHTNING = "simply_skills_tweaks:righteous_hammer_lightning";

    private final SimplySkillsTweaksConfig config = new SimplySkillsTweaksConfig();

    @Test
    void eachBranchMapsToItsSpell() {
        assertEquals(PHYSICAL, HammerProjectile.spellIdFor(HammerBranch.PHYSICAL));
        assertEquals(PHYSICAL, HammerProjectile.spellIdFor(HammerBranch.TANK));
        assertEquals(HOLY, HammerProjectile.spellIdFor(HammerBranch.HOLY));
        assertEquals(LIGHTNING, HammerProjectile.spellIdFor(HammerBranch.LIGHTNING));
    }

    @Test
    void theOriginalSpellIsKeptWithoutReadingStatsWhenTheToggleIsOff() {
        config.toggleNewHammerProjectile = false;

        String spell = HammerProjectile.choose(config, () -> {
            throw new AssertionError("stats were read with the projectile toggle off");
        }, ORIGINAL);

        assertEquals(ORIGINAL, spell);
    }

    @Test
    void theOriginalSpellIsKeptWithoutReadingStatsWhenTheFormulaIsOff() {
        config.toggleNewHammerFormula = false;

        String spell = HammerProjectile.choose(config, () -> {
            throw new AssertionError("stats were read with the formula toggle off");
        }, ORIGINAL);

        assertEquals(ORIGINAL, spell);
    }

    @Test
    void theWinningBranchPicksTheSpellWhenTheToggleIsOn() {
        assertEquals(LIGHTNING, HammerProjectile.choose(config, () -> new CombatStats(2, 20, 10, 0, 50, false), ORIGINAL));
        assertEquals(HOLY, HammerProjectile.choose(config, () -> new CombatStats(2, 20, 10, 50, 0, false), ORIGINAL));
        assertEquals(PHYSICAL, HammerProjectile.choose(config, () -> new CombatStats(2, 400, 30, 0, 0, false), ORIGINAL));
    }

    @Test
    void aPlayerWithNoStatsGetsThePhysicalSpell() {
        assertEquals(PHYSICAL, HammerProjectile.choose(config, () -> new CombatStats(0, 0, 0, 0, 0, false), ORIGINAL));
    }

    @Test
    void everyBranchSpellHasItsJson() throws IOException {
        for (HammerBranch branch : HammerBranch.values()) {
            try (InputStream json = spellFile(HammerProjectile.spellIdFor(branch))) {
                assertNotNull(json, branch + " maps to a spell without a JSON file");
            }
        }
    }

    @Test
    void spellFilesCastAsPhysicalMeleeHitOnceWithTheirBranchSchoolAndCannotBeLearned() throws IOException {
        Map<String, Map.Entry<String, Float>> expected = Map.of(
                PHYSICAL, Map.entry("PHYSICAL_MELEE", 0.55f),
                HOLY, Map.entry("HEALING", 1.4f),
                LIGHTNING, Map.entry("LIGHTNING", 1.15f));

        for (Map.Entry<String, Map.Entry<String, Float>> spell : expected.entrySet()) {
            JsonObject json = readSpell(spell.getKey());
            JsonObject impact = json.getAsJsonArray("impact").get(0).getAsJsonObject();
            String impactSchool = impact.has("school") ? impact.get("school").getAsString() : json.get("school").getAsString();

            assertEquals("PHYSICAL_MELEE", json.get("school").getAsString(), spell.getKey());
            assertEquals(1, json.getAsJsonArray("impact").size(), spell.getKey());
            assertEquals(spell.getValue().getKey(), impactSchool, spell.getKey());
            assertEquals(spell.getValue().getValue(), impact.getAsJsonObject("action").getAsJsonObject("damage").get("spell_power_coefficient").getAsFloat(), 1e-4f, spell.getKey());
            assertEquals(0, json.getAsJsonObject("learn").get("tier").getAsInt(), spell.getKey());
        }
    }

    private static JsonObject readSpell(String spellId) throws IOException {
        try (InputStream json = spellFile(spellId)) {
            assertNotNull(json, spellId + " has no JSON file");
            try (Reader reader = new InputStreamReader(json, StandardCharsets.UTF_8)) {
                return JsonParser.parseReader(reader).getAsJsonObject();
            }
        }
    }

    private static InputStream spellFile(String spellId) {
        String[] parts = spellId.split(":", 2);
        return HammerProjectileTest.class.getResourceAsStream("/data/" + parts[0] + "/spells/" + parts[1] + ".json");
    }
}
