# Storage ESP

Client-side mod that highlights storage blocks through walls (chests, barrels, furnaces, ender chests, shulkers, etc.) to help locate spawners/bases/loot rooms. 

**Faithful standalone port** of the StorageESP behavior from [Meteor Client](https://github.com/MeteorDevelopment/meteor-client) (Copyright (c) Meteor Development), adapted for standalone Fabric/Forge/NeoForge across supported Minecraft versions. This project is licensed under **GPL-3.0** to comply with Meteor's license.

## Features (faithful behavior target)
- Storage block highlighting through walls
- Box outline rendering (and side fill where supported)
- Tracers
- Fade distance
- Opened-container tracking / hide-opened / opened color
- Per-type colors (chest, trapped chest, barrel, shulker, ender chest, other)
- Toggle key

## Supported matrix
- 1.12.2 Forge
- 1.20.1 Fabric, Forge
- 1.21.1 Fabric, Forge, NeoForge
- 1.21.4 Fabric, NeoForge
- 1.21.8 Fabric, NeoForge
- 1.21.10 Fabric, NeoForge
- 1.21.11 Fabric, NeoForge
- 26.3 Fabric, Forge, NeoForge

## Build/Test policy
All compilation, tests, and launch/runtime verification run on **GitHub Actions only**. No local compile/test/launch.

## Attribution / License
- Inspired by and behavior-ported from Meteor Client StorageESP module.
- Meteor Client: https://github.com/MeteorDevelopment/meteor-client
- Copyright (c) Meteor Development
- License: GNU GPL v3.0 (see `LICENSE`)
