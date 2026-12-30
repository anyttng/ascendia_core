# Ascendia: Core

A library our mods are built on. By itself it adds nothing to the game. It holds the code those mods share.

Part of the **Ascendia** mod family.

## For players

Most mods that use it carry it inside their own file. Download it yourself only when a mod lists it as required.

## Building

Each folder named after a Minecraft version builds on its own, with NeoForge and Fabric in one jar:

```
cd 26.4
./gradlew modJar
```

The jar lands in that folder's `build/libs/`.

One file for every 26.x version is packed from the jars of those folders, so build them first:

```
cd bundle
./gradlew jar
```
