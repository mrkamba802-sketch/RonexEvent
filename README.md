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

## GitHub Actions

Every push to `main` runs the Maven build. When successful, the JAR is uploaded as a workflow artifact named `RonexEvent-1.0.0`. Open the repository's **Actions** tab, select the latest successful **Build RonexEvent** run, then download the artifact.

## Optional integrations

- PlaceholderAPI: placeholders use the `ronexevent` identifier.
- WorldGuard: temporary event region is integrated reflectively; without WorldGuard, the plugin's internal block and item protection remains active.

## Version compatibility

The project avoids NMS and uses Bukkit-compatible APIs where possible. It is not yet verified against every server release. Test each target Paper/Purpur build and its required Java runtime before production use.
