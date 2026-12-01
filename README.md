# Storage ESP

Allows u to see storage blocks like chests, barrels, furnaces, etc through blocks.

Client-side only. Locate spawners under ground, ancient cities, and spot your
friends' base on your own server.

Currently built for Minecraft 26.3 (Fabric) — the version Meteor Client targets.

## Features (v1)
- Through-wall outlines of storage block entities.
- Tracers to each storage block.
- Configurable storage type set (chests, barrels, shulkers, furnaces, hoppers, dispensers, droppers, brewing stands, chiseled bookshelves, decorated pots, crafters).

## Status
Rendering uses Fabric's modern LevelRenderEvents API (no raw OpenGL). Shader/glow
mode is deferred to a later phase.

## License
MIT
