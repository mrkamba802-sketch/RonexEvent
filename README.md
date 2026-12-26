# RonexEvent

Minecraft event plugin for **Paper / Purpur**.

- Plugin name: `RonexEvent`
- Author: `Its_Ronex`
- Source package: `RonexEvent-Source-1.0.0.zip`
- Build: `mvn clean package`
- Output: `target/RonexEvent-1.0.0.jar`

## Contents

The attached source archive contains the Maven project, Java sources, `plugin.yml`, `config.yml`, and build scripts.

## Important compatibility note

The project uses Bukkit/Paper APIs and avoids direct NMS dependencies. This is not a claim that every Minecraft server version has been tested. Compatibility must be verified against each target Paper/Purpur build and its required Java runtime.

## Dependencies

Optional hooks are provided for PlaceholderAPI and WorldGuard. Install those plugins when using their integrations.

## Build locally

Requires Maven and a JDK compatible with the target server/toolchain:

```bash
mvn clean package
```

