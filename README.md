# Fossils and Archeology Revival: unofficial NeoForge 1.21.1 port

> [!IMPORTANT]
> **This is an unofficial port.** It is not made, endorsed or supported by the Fossils and Archeology team. Please
> do not report problems with this port to the official team; use this repository's
> [issue tracker](https://github.com/IMinedThat/FossilsArcheologyRevival/issues) instead. When the official mod is
> released for modern Minecraft versions, use that.

This branch ports [Fossils and Archeology Revival](https://github.com/TeamFossilsArcheology/FossilsArcheologyRevival)
(1.20.1, upstream commit `b400cf242`) to **Minecraft 1.21.1 on NeoForge 21.1**. It builds on
[BM-Velvet's unofficial 1.21.1 port](https://github.com/BM-Velvet/FossilsArcheologyRevival-1.21.1), which was
produced largely with AI coding tools. This branch was also developed with heavy AI assistance (Claude Code). It
fixes that port's bugs, restores upstream features and fixes it left out, and documents and tests the result:

- Creatures attack and deal damage again; crash, save and world-generation bugs are fixed
  ([BUG_TRACKER.md](BUG_TRACKER.md))
- Upstream fixes made after the port, and features it dropped, are restored ([UPSTREAM_SYNC.md](UPSTREAM_SYNC.md))
- What changed from 1.20.1 and why ([PORT_AUDIT.md](PORT_AUDIT.md)); what was tested and how
  ([TEST_MATRIX.md](TEST_MATRIX.md)); how to build ([BUILD.md](BUILD.md)); changes ([CHANGELOG.md](CHANGELOG.md))

Known limitations (for example, compat with REI, EMI, Jade and Create is not ported yet) are listed in
BUG_TRACKER.md. Only the NeoForge build is maintained; the Fabric and Forge folders are left from upstream.

**Requirements:** Minecraft 1.21.1, NeoForge 21.1.233 or later, Architectury API 13, GeckoLib 4.7.7, MoreHitboxes
1.21.1-1.9.4, TerraBlender 4.1. JEI 19 is optional.

**License:** the code is MIT-licensed, as upstream's is. Textures, models, sounds and other assets belong to their
authors under All Rights Reserved; see [LICENSE](LICENSE). All credit for the mod itself goes to the Fossils and
Archeology team and the contributors listed below.

---

<p align="center">
    <img src="https://i.imgur.com/G18YFWC.jpeg" alt="Banner"/>
</p>
<p align="center">
    <a href="https://discord.gg/fossils-archaeology-revival-252498968695537664">
        <img src="https://dcbadge.limes.pink/api/server/fossils-archaeology-revival-252498968695537664" alt="Discord"/>
    </a>
    <a href="https://twitter.com/FossilsRevival">
        <img src="https://img.shields.io/twitter/follow/fossilsrevival?style=for-the-badge&logo=x&label=TWITTER" alt="Twitter"/>
    </a>
    <a href="https://www.youtube.com/@FossilsAndArcheology">
        <img src="https://img.shields.io/youtube/channel/subscribers/UCeO0YnK5lTmPTGSLOhK-hgA?style=for-the-badge&logo=youtube&label=Youtube" alt="Youtube"/>
    </a>
    <a href="https://www.curseforge.com/minecraft/mc-mods/fossils">
        <img src="http://cf.way2muchnoise.eu/full_223908_downloads.svg" alt="Curseforge Downloads">
    </a>
    <a href="https://modrinth.com/mod/fossils-and-archeology-revival">
        <img src="https://img.shields.io/modrinth/dt/IJY7IqPP?style=for-the-badge&label=MODRINTH&color=1BD96A" alt="Modrinth Downloads">
    </a>
</p>

[Imgur album of current and past banners](http://imgur.com/a/hBe0h)


## Wikis
[User Wiki](https://fossilsarcheology.wiki.gg/wiki/Fossils_and_Archeology_Wiki)

[Developer Wiki](https://github.com/TeamFossilsArcheology/FossilsArcheologyRevival/wiki)

## Current Fossils and Archeology Revival Contributors
###### Programmers
[DarkPred](https://github.com/DarkPred)

###### Texture/Model Artists
[DDinoDan](https://www.instagram.com/ddinodan_/profilecard/), Dipple_Effect, Javaraptor, SealManVI, Totemaster

###### Animators
Dafall, Indominator, MrDinosaurFan, TotallyNotAHobo

###### Audio Artists
Dipple_Effect

###### Builders
Robberto08

###### Other
Thylaconical

###### Language Contributors
Natalia_Bloom (Bulgarian),
TillusoryZenos (Chinese Simplified),
Roda (Chinese Traditional),
Wietse Dekker, bananapowers01, Tim Versteeg (Dutch),
BryanDev45 (French),
legoaggelos (Greek),
DarkPred (German),
Matyi (Hungarian),
Aang (Icelandic),
BlackstarKitty (Indonesian),
Yamazaki (Japanese),
SaitoYang (Korean),
bananapowers01 (Pirate English),
Kubar0207, AdrianBrzek (Polish),
MiguelPinto (Portuguese),
Capivara, Presinha, Chrysocyon, MiguelPinto, Kodii (Portuguese Brazilian),
Eviort, B0berchek (Russian),
Stefan Makrin (Serbo-Croatian),
EnderPro, Deter, Aguu21 (Spanish),
Thelgend92 (Swedish),
Og-flyer (Turkish),
jafarov.said90 (Ukrainian)

## Past Fossils and Archeology Revival Contributors

###### Programmers
[Shadowbeast007](https://github.com/Shadowbeast),
[Microjunk](https://github.com/Microjunk),
[4f6f3b](https://github.com/4f6f3b),
[Totara](https://github.com/TotaraStudios),
[Cannibal Vox](https://github.com/CannibalVox),
[Roomon1](https://github.com/Roomon1),
[JTGhawk137](https://github.com/JTGhawk137),
[Alexthe666](https://github.com/Alex-the-666),
[iLexiconn](https://github.com/iLexiconn),
[gegy1000](https://github.com/gegy1000),
[tmvkrpxl0](https://github.com/tmvkrpxl0)

###### Texture/Model Artists
[tyranno66](https://github.com/tyranno66),
[Chellre](https://github.com/Chellre),
ExDragonith,
Raptorfarian,
[Bluestreak52](https://github.com/Bluestreak52),
Coldrake,
Lindstheginj/ASDFGirl,
Totemaster

###### Audio Artists
whitejoshman,
Nanotyrano

###### Builders
Robberto08, Toastlord

###### Language Contributors
Octo-Docto (Spanish),
[Gusanito](https://github.com/Gusanito) (Spanish),
Roody, DragonH (Dutch),
Retro_King (German),
Cronosus (Czech),
[crafteverywhere](https://github.com/crafteverywhere), [sb023612](https://github.com/sb023612), oldjunyi (Simplified Chinese),
Adaptivity, fewizz (Russian),
LeGribouilleur (French),
utoc123, dy126800, lalaladinosaur (Korean),
Al-Myr, SteveOriginal (Portuguese),
Mirach (Polish)

###### Special Thanks
Flammarilva (original mod creator) and the rest of Team July.

The early Fossils Revival team (Shadowbeast007, Microjunk, Tyranno66, 4f6f3b).  