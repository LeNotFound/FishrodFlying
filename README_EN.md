# Fishrod Flying 🎣

[English](./README_EN.md) | 简体中文

[![License: AGPL v3](https://img.shields.io/badge/License-AGPL_v3-blue.svg)](https://www.gnu.org/licenses/agpl-3.0)
[![Version](https://img.shields.io/badge/version-1.0.0-orange.svg)](https://github.com/LeNotFound/FishrodFlying/releases)
[![Build Status](https://github.com/LeNotFound/FishrodFlying/actions/workflows/build-and-release.yml/badge.svg)](https://github.com/LeNotFound/FishrodFlying/actions)

**Fishrod Flying** is a lightweight, high-performance grappling hook plugin for Minecraft. It transforms the vanilla fishing rod into a versatile traversal tool with a focus on fluid movement and "climbing-friendly" physics.

---

## 🚀 Core Information

- **Trigger**: **Sneak (Shift)** + **Reel In**.
- **Tested Version**: Spigot **1.21.11** (Stable).
- **Use Cases**: Parkour, rapid traversal, and effortless ledge climbing.

## ✨ Key Features

- **Sneak-to-Fly**: Grappling only activates when the player is sneaking. This ensures that the standard fishing experience remains uninterrupted.
- **Smart Anchor Detection**: The plugin checks for solid blocks in 6 directions around the hook, ensuring you can only pull yourself toward actual surfaces.
- **Ledge Climbing Optimization**: The pull target is automatically offset **1.45 blocks above** the hook's location. This eliminates the common "stuck under the roof" issue found in other plugins, allowing you to vault over edges smoothly.

## 🧪 Physics & Momentum Design

Fishrod Flying achieves its "buttery smooth" feel through a three-stage momentum stacking logic:

### 1. Momentum Fusion (Initial Burst)
Instead of resetting the player's velocity, the plugin fuses **18% of the current velocity** with the **new pull vector**.
> `Velocity = (CurrentVelocity * 0.18) + PullVector`  
> This preserves movement inertia, making the transition from running to flying feel natural.

### 2. Sustained Assist (The 8-Tick Window)
For the first **8 ticks** (~0.4s) after activation, an asynchronous task applies a subtle guiding force (**0.09 vector/tick**). This helps the player overcome air resistance and maintain their trajectory, especially useful for rounding corners or clearing roof edges.

### 3. Vertical Guard (Anti-Drop)
During the assist window, if the player's vertical (Y) velocity drops below **0.24**, it is boosted back up. This creates a "weightless" sensation that significantly improves the tolerance for complex maneuvers.

---

## 🛠️ Installation

1. Place `FishrodFlying.jar` into your `plugins` folder.
2. Restart the server.
3. Grab a fishing rod, hold Shift, hook a wall, and take flight!

## 🏗️ Build from Source

```bash
git clone https://github.com/LeNotFound/FishrodFlying.git
mvn clean package
```

## 📜 License

This project is licensed under the [AGPLv3](LICENSE).

---
*Created by **FishrodFlying***
