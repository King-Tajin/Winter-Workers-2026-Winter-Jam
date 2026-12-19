**WinterJam 2026**  
This mod was made for the 2026 WinterJam, found [here](https://winterjam.tophatcat.dev/).

---

## Winter Workers
**Tired of shoveling? Just give a copper golem a (copper) shovel and let it do the work.**

![A winter worker standing in the snow with its shovel.](https://raw.githubusercontent.com/King-Tajin/Winter-Workers-2026-Winter-Jam/cf4e847470226cba4a6c444064280f54fe5b23b5/media/winter_worker_standing.png)

---

**Winter Workers**  
Turn any copper golem into a snow-clearing worker:

- **Right-click a copper golem with a copper shovel** to hand it the tool and put it to work.
- Workers wear a pair of ear muffs so you can tell them apart from regular golems. Shovels also render larger in the worker's hands to make them even more cute.
- A worker will search for snow layers on non-natural blocks and will shovel them out of the way.
- Snow is pushed a few blocks away from the worker and combines with existing layers.
- Stacks of 11 or more snow layers (or snow in a corner with nowhere to go) will break into snowballs instead.
- Snow resting on natural ground like dirt, grass, and stone are ignored by the worker (see config section below).
- Interact with an empty hand to remove the shovel and the golem goes back to being a regular copper golem.

![A winter worker clearing snow.](https://raw.githubusercontent.com/King-Tajin/Winter-Workers-2026-Winter-Jam/cf4e847470226cba4a6c444064280f54fe5b23b5/media/winter_worker.gif)

---

**Enchanted Shovels**  
The enchantments on the shovel change how the worker behaves:

- **Efficiency** – Workers shovel faster.
- **Fortune** – Workers clear more snow every batch in between breaks.
- **Curse of Vanishing** – Workers won't drop snowballs when stacks break.

---

**Ultimate Shoveler's Tool**  
A copper shovel enchanted with **Efficiency V** and **Fortune III**, with a 50% chance of also carrying **Curse of Vanishing**. It can be found in chests in snowy structures. Each chest has its own chance:

- **Igloo** – 25%
- **Snowy Village houses** – 20%
- **Snowy Taiga Abandoned Camps** – 15%
- **Pillager Outposts in snowy biomes** – 10%
- **Dungeons in snowy biomes** – 5%
- **Snow Scribe structures from [Winter Enchantments](https://modrinth.com/mod/winter-enchantments)** – 30% (if that mod is also installed)

---

**Advancements**  
Four new advancements:

- **First Winter Worker** – Hand a copper golem a copper shovel.
- **Overtime** – Wax a winter worker with honey comb.
- **Fresh Coat** – Scrape oxidation off a winter worker with an axe.
- **Back to Work** – Revive a petrified winter worker with an axe.

---

**Config System**  
Decide which snow workers should leave alone:

- **Natural ground blocks** – Blocks that snow layers can be on without being cleared by winter workers.
  - Add single blocks, for example `minecraft:gravel`.
  - Add block tags by starting with `#`, for example `#minecraft:dirt`.
- Editable from the Neoforge mod config screen.

---

**Credits**  
Special thanks to:

- [Lozi](https://ko-fi.com/krazsparent) – Ear muffs texture and mod logo.
