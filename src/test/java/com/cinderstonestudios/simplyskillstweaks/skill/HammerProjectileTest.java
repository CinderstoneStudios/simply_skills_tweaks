package com.cinderstonestudios.simplyskillstweaks.skill;

import com.cinderstonestudios.simplyskillstweaks.config.SimplySkillsTweaksConfig;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertAll;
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
                PHYSICAL, Map.entry("PHYSICAL_MELEE", 0.45f),
                HOLY, Map.entry("HEALING", 1.4f),
                LIGHTNING, Map.entry("LIGHTNING", 0.8f));

        for (Map.Entry<String, Map.Entry<String, Float>> spell : expected.entrySet()) {
            JsonObject json = readSpell(spell.getKey());
            JsonObject impact = firstImpact(json);
            String impactSchool = impact.has("school") ? impact.get("school").getAsString() : json.get("school").getAsString();

            assertEquals("PHYSICAL_MELEE", json.get("school").getAsString(), spell.getKey());
            assertEquals(1, json.getAsJsonArray("impact").size(), spell.getKey());
            assertEquals(spell.getValue().getKey(), impactSchool, spell.getKey());
            assertEquals(spell.getValue().getValue(), impact.getAsJsonObject("action").getAsJsonObject("damage").get("spell_power_coefficient").getAsFloat(), 1e-4f, spell.getKey());
            assertEquals(0, json.getAsJsonObject("learn").get("tier").getAsInt(), spell.getKey());
        }
    }

    @Test
    void eachBranchSpellHasItsOwnLookAndSound() throws IOException {
        List<JsonObject> spells = List.of(readSpell(PHYSICAL), readSpell(HOLY), readSpell(LIGHTNING));
        Map<String, Function<JsonObject, Object>> aspects = Map.of(
                "release sound", json -> json.getAsJsonObject("release").getAsJsonObject("sound").get("id").getAsString(),
                "hammer light", json -> lightEmission(projectileClient(json).getAsJsonObject("model")),
                "travel particles", json -> particleIds(projectileClient(json).getAsJsonArray("travel_particles")),
                "impact particles", json -> particleIds(firstImpact(json).getAsJsonArray("particles")),
                "impact sound", json -> firstImpact(json).getAsJsonObject("sound").get("id").getAsString());

        assertAll(aspects.entrySet().stream().map(aspect -> () ->
                assertEquals(spells.size(), spells.stream().map(aspect.getValue()).distinct().count(), aspect.getKey() + " is shared between branches")));
    }

    private static JsonObject firstImpact(JsonObject spell) {
        return spell.getAsJsonArray("impact").get(0).getAsJsonObject();
    }

    private static JsonObject projectileClient(JsonObject spell) {
        return spell.getAsJsonObject("release").getAsJsonObject("target").getAsJsonObject("projectile")
                .getAsJsonObject("projectile").getAsJsonObject("client_data");
    }

    private static String lightEmission(JsonObject model) {
        return model.has("light_emission") ? model.get("light_emission").getAsString() : "GLOW";
    }

    private static Set<String> particleIds(JsonArray particles) {
        return StreamSupport.stream(particles.spliterator(), false)
                .map(JsonElement::getAsJsonObject)
                .map(particle -> particle.get("particle_id").getAsString())
                .collect(Collectors.toSet());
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
