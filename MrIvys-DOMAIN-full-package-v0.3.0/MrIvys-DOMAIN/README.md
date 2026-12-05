# MrIvy's DOMAIN — v0.3.0 alpha

A purple-and-black, client-side Fabric mod project for Minecraft Java **1.21.11**.

## Current implemented features
- DOMAIN button on the Minecraft title screen.
- Press **Right Shift** in-game to open the module menu.
- Search modules and browse Combat, Movement, Render, Player, World and Misc categories.
- Left-click a module to toggle it; right-click to assign a toggle keybind.
- Module enabled states and keybinds persist in `config/mrivys-domain.json`.
- HUD overlays for mace-held/fall-distance status, FPS, coordinates, inventory status, movement state, keystrokes, armor durability, facing direction, potion status and world information.
- Resource Packs button opens Minecraft's built-in resource-pack manager.
- Static purple/black product website is in `website/`.

Some categories are intentionally small and the cosmetics/performance sections are not yet full-featured. This is an alpha client-side mod, not a complete standalone launcher or commercial client. No combat automation, anti-cheat bypasses, or account-authentication bypasses are included.

## Requirements
- JDK 21
- Gradle 8.14+ (or a compatible version for the configured Fabric Loom plugin)
- Fabric Loader 0.18.1+
- Fabric API 0.141.1+1.21.11

## Build the mod
Open this folder in IntelliJ IDEA as a Gradle project and allow Gradle to sync. Then run:

```bash
gradle build
```

The remapped JAR should be generated in `build/libs/`. This environment did not have Gradle installed, so the JAR has **not** been compiled or runtime-tested here.

## Install
Use a properly licensed Minecraft Java installation with Fabric Loader and matching Fabric API for 1.21.11. Put the remapped DOMAIN JAR in the instance's `mods` folder.

DOMAIN is a client-side mod, not an account or launcher. It does not provide a cracked copy or bypass Microsoft/Minecraft authentication.

## Website
The static website source is in `website/`. Open `website/index.html` to preview it locally. See `website/README.md` for GitHub Pages, Netlify or Cloudflare Pages hosting instructions. The site is ready to host but has **not** been published to a public URL.

## Controls
- **Right Shift:** open/close the module menu
- **Esc:** close menu / cancel keybind assignment
- **Right-click module:** enter keybind assignment mode
- **Press a key:** assign that module's toggle key
- **Arrow Up / Arrow Down:** scroll module list
- **Click search field and type:** filter modules
- **Backspace:** delete search text

## Build an installable JAR

The repository includes a GitHub Actions workflow at `.github/workflows/build.yml`.
Push the project to a GitHub repository, open **Actions**, select **Build MrIvy's DOMAIN**, and run the workflow. When it finishes, open the run and download the `MrIvys-DOMAIN-0.3.0` artifact. The artifact contains the Fabric mod JAR.

On Windows with Java 21 and Gradle 9.2.1 installed, you can also run `build.bat`. A successful local build places the JAR in `build/libs/`.

This source package is not itself an installable JAR. The build must complete successfully before installing it.
