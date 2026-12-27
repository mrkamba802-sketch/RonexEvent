# RonexEvent

Minecraft **Дом Великана** event plugin for **Paper / Purpur**.

- Plugin name: `RonexEvent`
- Author: `Its_Ronex`
- Maven artifact: `target/RonexEvent-1.0.0.jar`

## Build locally

Requires Maven and a JDK. Run:

```bash
./build.sh
```

On Windows, run:

```bat
build.bat
```

The large event manager source is stored in ordered `EventManager.java.part01` … `part05` segments in this repository. The build scripts assemble them into `EventManager.java` before invoking Maven.

## Automatic location search and building

The location search uses a golden-angle spiral rather than random candidate points, samples terrain across the whole footprint, validates only planned placements plus sparse headroom points, and checks WorldGuard once per candidate footprint.

When the configured pass finds no site, a second pass automatically widens the radius and relaxes the spawn/player-distance and slope limits. It still rejects WorldGuard claims, world-border violations, and solid obstructions; it does not force-build over protected areas.

Main settings in `config.yml`:

- `auto-placement.search-radius`: normal search radius (default 900 blocks).
- `auto-placement.attempts`: normal candidate count (default 320).
- `auto-placement.max-ground-difference`: allowed sampled terrain height range (default 8 blocks).
- `auto-placement.fallback-enabled`: enable automatic relaxed search.
- `auto-placement.fallback-search-radius`: fallback radius (default 1800 blocks).
- `auto-placement.fallback-attempts`: fallback candidate count (default 480).
- `auto-placement.blocks-per-tick`: maximum planned placements per tick.
- `auto-placement.max-build-ms-per-tick`: time budget per build tick.

The builder reuses the already validated placement plan and places blocks with physics disabled in bounded batches. Server owners can run `/re info` and inspect the server log for the selected world/coordinates and rejected-candidate counters.

## GitHub Actions

Every push to `main` runs the Maven build. When successful, the JAR is uploaded as a workflow artifact named `RonexEvent-1.0.0`. Open the repository's **Actions** tab, select the latest successful **Build RonexEvent** run, then download the artifact.

## Optional integrations

- PlaceholderAPI: placeholders use the `ronexevent` identifier.
- WorldGuard: temporary event region is integrated reflectively; without WorldGuard, the plugin's internal block and item protection remains active.

## Version compatibility

The project avoids NMS and uses Bukkit-compatible APIs where possible. It is not yet verified against every server release. Test each target Paper/Purpur build and its required Java runtime before production use.
