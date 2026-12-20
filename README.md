# Modern Psychoactives

A Minecraft Forge 26.3 mod with one **Modern Psychoactives** creative tab and filters for All, Hallucinogens, Stimulants, and Dissociatives.

The tab includes LSD Blotter, Magic Mushrooms, Cigarette, MDMA, Meth, Cocaine, Ketamine, Nitrous Oxide, and Narcan; Cocaine is in the Stimulants filter. Drug visuals are distinct and the hotbar remains visible during the shared High effect: LSD has prismatic facets, mushrooms release luminous spores, Meth has blue radial streaks, MDMA forms a neon tunnel, Ketamine creates a monochrome tunnel, and Nitrous Oxide darkens the view. Cocaine has no drawn overlay; its camera gradually rocks and tilts while its effect builds. Hold Cigarette to smoke with a bow-style animation; smoke appears while held, and releasing it damages the player. Narcan clears drug effects and overlays and has an enchantment glint. All drug consumables except Cigarette grant High; its gameplay effect lasts 90 seconds, while the separate drug visuals intensify and fade over that duration.

## Build

Use Java 25 and run `./gradlew build`. The built mod jar is written to `build/libs/`.

In a world with cheats enabled, get an item with:

```text
/give @s psychoactives:lsd_tab
```

Other item IDs: `magic_mushrooms`, `nictotine` (Cigarette), `mdma`, `meth`, `cocaine`, `ketamine`, `nitrous_oxide`, and `narcan`.

Forge version: 66.1.13 for Minecraft 26.3.
