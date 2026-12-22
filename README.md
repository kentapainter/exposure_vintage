
Installation information
=======

This template repository can be directly cloned to get you started with a new
mod. Simply create a new repository cloned from this one, by following the
instructions provided by [GitHub](https://docs.github.com/en/repositories/creating-and-managing-repositories/creating-a-repository-from-a-template).

Once you have your clone, simply open the repository in the IDE of your choice. The usual recommendation for an IDE is either IntelliJ IDEA or Eclipse.

If at any point you are missing libraries in your IDE, or you've run into problems you can
run `gradlew --refresh-dependencies` to refresh the local cache. `gradlew clean` to reset everything 
{this does not affect your code} and then start the process again.

Description:
============
Replaces [Exposure](https://modrinth.com/mod/exposure)'s crafting recipes with
[Create](https://modrinth.com/mod/create) processing recipes, so cameras and film come off an assembly line instead
of a crafting table.

- **Film**: sequenced assembly on iron or golden sheets, with potions standing in for the photographic chemistry.
- **Camera**: sequenced assembly on a brass casing with a precision mechanism.
- **Camera stand, interplanar projector**: mechanical crafting.
- **Optional**: albums, frames and the lightroom, plus recipes for
  [Exposure Expanded](https://github.com/Sparkwave2/exposure-expanded) and
  [Exposure: Polaroid](https://github.com/mortuusars/ExposurePolaroid) when they are installed.

| Minecraft | Loader | Requires |
|---|---|---|
| 1.20.1 | Forge | Create 6.0.7+, Exposure 1.9.x |
| 1.21.1 | NeoForge | Create 6.0.7+, Exposure 1.9.x |

Additional Resources: 
==========
Community Documentation: https://docs.neoforged.net/  
NeoForged Discord: https://discord.neoforged.net/

Camera and film sprites in the artwork are from Exposure (MIT, mortuusars).
