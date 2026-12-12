# Changelog

## 2.0.0

### Changes
- Mod now requires S-Lib 4.1.0+ and Fabric Loader 0.18+
- Spell Power is now listed as a dependency
- Debug logging is now off by default
- Righteous Hammers changes:
  - The Holy / Lightning branch is split in two: Holy scales with Healing spell power and armor, Lightning with Lightning spell power and some attack damage
  - The `holyLightning*` options are replaced by `holySpellMultiplier`, `holyArmorMultiplier`, `lightningAttackMultiplier` and `lightningSpellMultiplier`
  - New defaults: `physicalAttackMultiplier` 0.40, `physicalExcessMultiplier` 0.15 and `tankHealthMultiplier` 0.016
  - `tankHealthMultiplier` now moves in steps of 0.001
- Config screen changes:
  - The branch options are grayed out while the new formula is off
  - The translation keys of the options are now in snake_case (e.g. `simply_skills_tweaks.option.toggle_new_hammer_formula`), so resource packs that translate the mod need updating
- The debug log now shows the effect level and the Physical, Tank, Holy and Lightning branches
- TinyConfig is no longer bundled, Simply Skills and Spell Power already ship it

### Fixes
- The debug log no longer keeps an entry for every player who ever used Righteous Hammers. A player's entry is removed when they leave
- Spell Power errors are no longer hidden behind the Holy / Lightning branch dealing zero damage

## 1.0.0

### Features
- Initial release
- Righteous Hammers customization:
    - New formula that picks the highest damage from three different branches
        - Physical (favors melee builds)
        - Tank (favors tank builds)
        - Holy / Lightning (favors paladin / lightning builds)
    - Formula can be toggled on/off
    - Easy debug logging that can be toggled in-game