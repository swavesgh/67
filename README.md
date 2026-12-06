# Research Client (Fabric 26.2)

Build:  push to GitHub; the Actions workflow builds build/libs/researchclient-1.0.0.jar (Java 25, Gradle 9.5.1, Loom 1.17).
Install: drop the jar + Fabric API (26.2) into .minecraft/mods with Fabric Loader 0.19.3+.
Open GUI: Right Shift (inside a world). Settings are saved to config/researchclient.json.

Modules
 COMBAT  : KillAura, Aimbot, TriggerBot (weapon filter, target filters, anti ghost hit), AutoClicker,
           Criticals, Reach, Velocity, HitBoxes, AutoTotem, AutoArmor, AutoPot, BowRelease
 MOVEMENT: Sprint
 RENDER  : ESP (glow outline)

Tracers were dropped in the 26.2 port: world rendering was rewritten in 26.x.
This port was written without a compiler; if the build fails, fix the reported lines (mappings names).
