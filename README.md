# All Custom Weapons (cosmetic edition)

Includes six custom Netherite Sword variants:
- Fire Sword (CustomModelData 1)
- Ice Sword (2)
- Thunder Sword (3)
- Poison Sword (4)
- Shadow Sword (5)
- God Sword (6)

## Requirements
- Java 21
- Paper 1.21.x; project compiles against Paper API 1.21.1

## Build
Run `gradle build` in this folder. The JAR will be in `build/libs/`.

## Install
Copy the built JAR into the server `plugins` folder and restart.

## Commands
- `/weapons give <player> all`
- `/weapons give <player> fire`
- `/weapons give <player> ice`
- `/weapons give <player> thunder`
- `/weapons give <player> poison`
- `/weapons give <player> shadow`
- `/weapons give <player> god`

Permission: `customweapons.admin` (default: op)

## First join
A player joining for the first time receives all six weapons automatically.

## Resource pack
Use the companion `AllCustomWeapons-ResourcePack-1.21.1.zip`.
It maps Netherite Sword CustomModelData values 1-6 to the six sword textures.

## Important compatibility note
This project targets Paper API 1.21.1 and Java 21. It is source code, not a precompiled JAR.
Build and test it on your exact Paper build. Resource-pack model overrides may need updating
for later Minecraft 1.21.x releases because Mojang changed item model definitions in newer versions.

## Effects
All weapon abilities are cosmetic particle bursts and hold-aura effects only.
They do not deal extra damage, apply harmful effects, or create damaging explosions.
