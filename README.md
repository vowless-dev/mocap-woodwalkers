# Mocap Plus - Woodwalkers

Makes [Woodwalkers](https://modrinth.com/mod/woodwalkers) and [Remorphed](https://modrinth.com/mod/remorphed) morphs show up in mocap recordings. Actors morph into the same mobs, with the same variants, sounds and abilities.

**How to use it**
1. Install [Mocap Plus](https://modrinth.com/mod/mocap-plus), Woodwalkers and this addon
2. Record with `/mocap record <name>` and stop with `/mocap stop`
3. Play it with `/mocap play <name>`

Only the server needs this addon. Recordings from before you installed it need to be redone.

## Building

Put the Mocap Plus, Woodwalkers, CraftedCore and Remorphed jars in `libs/fabric` and `libs/neoforge` and run `gradlew build`. Each Minecraft version is on its own branch.
