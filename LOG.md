# Log

What was done and by which AI, newest first. Earlier work is in `docs/HISTORY.md` and `docs/OLD_LOG.md`.

## 2027-01-02 · Release check
- **By:** Claude Code. Full tests passed on the released tree.

## 2027-01-02 · The 2027-01-01 batch sent live
- **By:** Claude Code (scheduled by itself when the day's releases were used up).
- Parry riposte, hold to strike, the Watchhound's own fight, guardian grades, the sign-in limit, less idle traffic and the Docker cache fix.
- **Checked before:** full tests. The live server's log is checked after the build.

## 2027-01-01 · Guardians are graded
- **By:** Claude Code (sixth recommendation of the combat report).
- A guardian win shows time, blows taken and parries; the creature journal keeps the best time and an untouched mark. It pays nothing.
- **Checked:** `BossGradeTest`, full tests, a real guardian fight on an emulated phone. Solo fights only. Not released yet.

## 2027-01-01 · One guardian with its own fight
- **By:** Claude Code (third recommendation of the combat report, one boss to judge first).
- Blighted Watchhound: bite, bite, gather, pounce; below half health a two-bite combo, gather, pounce. Other guardians are unchanged.
- **Checked:** `WatchhoundTest`, full tests including the bot clears. Not played by hand. Not released yet.

## 2027-01-01 · Hold to strike
- **By:** Claude Code (second recommendation of the combat report).
- A setting, off by default (held keys still do not auto-attack unless you choose it). Solo fights only, not co-op.
- **Checked:** phone and keyboard in a browser, on and off; full tests. Not a real phone. Not released yet.

## 2027-01-01 · Less traffic
- **By:** Claude Code (reduce limits; optimisation).
- A player on the map reported their position every second even when nobody else was online. Alone, it is now every 5 s (2 requests in 20 s instead of
  about 20); with someone else online it is every second as before. The leaderboard returns the top 100.
- **Checked:** two browsers (each sees the other), full tests. Not released yet.

## 2027-01-01 · Sign-in limit can no longer lock everyone out
- **By:** Claude Code (security pass).
- The limit counted tries per connection address. Behind the host's proxy that may be one address for everybody, so 30 tries by anyone would block all
  sign-ins for ten minutes. Now 30 per account name, with 200 per address (30 for new accounts); a forged forwarding header does not buy more guesses
  at one account.
- Whether Render really shares one address could not be confirmed.
- **Checked:** `AuthThrottleTest`, full tests. Not released yet.

## 2027-01-01 · The parry strikes back
- **By:** Claude Code (first recommendation of the combat report).
- A parried blow is answered at once with a counter-sized cut and one Flow pip, on top of the break bar and counter it already gave (solo fights).
- Trying a shorter rest before a parry made slow tapping parry everything; the test caught it and the rest stays at 1.2 s.
- A bot that dodges when it cannot parry takes about 1% damage and wins about 12% faster than dodging alone, so the reward is still modest.
- **Checked:** `RiposteTest`, full tests. Not played by hand.

## 2027-01-01 · Nine Peaks guardians hit harder
- **By:** Claude Code (Andrew: play the combat and change what is wrong).
- With the usual 3 potions, an attack-only bot beat every Nine Peaks boss at every level, against the rule in `AGENTS.md`. Boss damage there now ramps
  up to 30% higher from level 8. At level 20 attack-only wins 0% (was 100%), at 35 50%, at 50 25%; timed play takes the same damage as before.
- `StylePaysTest` now compares fight length only when the attack-only player wins: losing made its fight shorter.
- **Checked:** full tests, bot fights. Not played by hand. To undo: `PEAKS_BOSS` in `GameSession.java`.

## 2027-01-01 · Dodge spam closed
- **By:** Claude Code (Andrew: look for loopholes, play the combat).
- Bots showed that tapping dodge on a rhythm while mashing strike took no damage at all up to level-50 bosses. One wasted dodge is forgiven; a second
  in a row takes 1.8 s to recover. The same in co-op. Timed dodges are unchanged. After: rhythm tapping loses 54% to 165% of a health bar per boss.
- Repeated dodges walked the foe off an upright phone's screen; a dodge now stops short of that.
- **Checked:** `DodgeRhythmTest`, full tests, bot fights in both lands at four levels, an emulated phone. Not a real phone or hand.

## 2027-01-01 · Cheaper builds; server input fuzzed
- **By:** Claude Code (Andrew: reduce Render and Cloudflare limits so nothing is charged).
- The Docker build now receives 91 MB instead of the whole repo (art source PNGs, docs and tests left out) and skips compiling tests. The jar's
  contents are identical. The first build with it took 107 s against 101 s before; removing the cached dependency step was a mistake and is put back.
- Usage: about 250 of 500 build minutes in December (deploy time, so an upper bound); bandwidth well under 1 GB; Wayfarer uses nothing on Cloudflare.
- 2,360 malformed and hostile requests against every server endpoint: no server errors, no files exposed.

## 2026-12-30 · The six wide backdrops are in
- **By:** Claude Code (keep building; art by ChatGPT, F4).
- Roads and fights in six places use the new wide paintings, shrunk to 1440x480 (120 to 230 KB each). The older pictures stay for menus and stories.
- A first try reused a name the page already had, which stopped the game loading; the browser check caught it before release, and
  `ScriptNamesTest` now fails on that.
- **Checked:** full tests; roads and fights in both lands on a computer and an emulated phone. Not a real phone.

## 2026-12-30 · The Wilds on main, hidden
- **By:** Claude Code.
- Fast-forwarded `main` to ChatGPT's finished Wilds art (D1 to D10). Players see nothing new: the Wilds opens only at `/play/?wilds`.
- **Checked:** full tests on that tree; Elderlodge, a road and a fight on an emulated phone with no missing art; a hero of each other land loads.
  Not a real phone.

## Part 12 A · Taoist and Nine Peaks effects (Codex)

13 hero and portrait assets, 16 effects. Switched the Nine Peaks mage and the four ultimate aliases, connected class effects. Validated all frames and both formats, client syntax and 10 regression checks. Combat timing still needs visual review.

## Wilds Part 12 D1–D10 art (Codex, art/outlined-pixel-hero-test, 2026-12-30)

Connected D7 and added D8 four great beasts, D6 five people with portraits, D9 fifteen effects and D10 twenty-three icons. Matched kingdom move names, updated hub paving and yard art and trimmed detached fragments on six animation sheets. Kept the preview hidden. Maven suite passed, 10 browser logic tests passed, scripts syntax checked, asset stamps found zero missing files. Touch browser at 390 and 844 px opened Elderlodge with no page errors or missing art. Phaser preview checked four classes, twelve companion stages, 24 enemies, all Wilds icons and effect frames in both orientations. Physical phone review pending.

## 2026-12-28 · A new Cindergard hero's first road, played on a phone
- **By:** Claude Code (non-stop building).
- Every action taken inside a building threw an error after it went through (`refreshMarks`), so what should follow was skipped.
- "Take the road east" pointed away from Emberwick, which is west; Elder Marl is in the chapel, not on the green; the tracker still said "Find Elder
  Marl" while on Old Timberline.
- **Checked:** commission, chapel, the whole first road and back on an emulated phone, full tests. Not a real phone. On `main`, not released yet.

## 2026-12-28 · Start the story left new heroes stuck
- **By:** Claude Code (non-stop building; playing a new hero on an emulated phone).
- On Cindergard, "Start the story" showed its hint but left the welcome sheet open, so the hero could not walk until Close was pressed. It closes now.
  Released the same day.
- **Checked:** pressed it and walked to the keep in a browser, full tests. Not a real phone.

## 2026-12-28 · The first fight says how to strike
- **By:** Claude Code (non-stop building).
- Playing a new hero on an emulated phone, the first words in the first fight could be "Hit it with CHARGE or a technique!", before anything said
  how to strike. "Tap ⚔ to strike" now shows until you have struck three times; dodge, mark and parry warnings still come first.
- **Checked:** the prompts read from a new hero's first fight in a browser, full tests. Not a real phone.

## 2026-12-28 · The long table
- **By:** Claude Code (non-stop building; task 65).
- Members bring cooked dishes; four dishes of at least two kinds make a feast, and each member may take one helping as their next meal. The
  helping is a small comfort, not coins or power.
- **Checked:** server tests (guilds saved before this still open), full tests, and four browser players laying one feast. Not a real phone.

## 2026-12-28 · Stone and wood books
- **By:** Claude Code (non-stop building; task 66).
- Mining and foraging have a named find at each site in each season, kept in their own books like the fish book, with deeds at 3, 6 and 12.
- **Checked:** server tests including a real cut, full tests, the pages in a browser on a computer and an emulated phone. Not a real phone.

## 2026-12-28 · Longer random play, wider reach
- **By:** Claude Code (non-stop building).
- `RandomButtonsTest` gives half its veterans a finished story and some meals, so late-game commands get pressed. Three runs of ten times the usual
  length: no crashes, impossible amounts or saves that would not reload.
- Still never accepted in some runs: furniture placing, hidden-place puzzles and a few others; they rest on their own tests.

## 2026-12-28 · A reload no longer sends you home
- **By:** Claude Code (non-stop building; the rest of "don't move you back to the town").
- The spot is kept in the browser, per hero and kingdom, and read when the page first opens the map. A defeat clears it; a new hero never takes an old
  one's spot; arriving by sea in a session still lands you as before. Another device still starts at home.
- **Checked:** reload in both lands in a browser, full tests. Not a real phone.

## 2026-12-28 · The waiting batch sent live
- **By:** Claude Code.
- Pushed `main` to `rework`: group fights, duels, brawls, the two ways to grow, staying put after a fight, the pause fix, the fish book and the
  phone fixes. A first push ended on a `[skip render]` commit, so Render built nothing; this commit releases it.
- **Checked before:** full tests. The live site is checked after the build.

## 2026-12-28 · Random testers run again; a sitting can be left on a phone
- **By:** Claude Code (non-stop building).
- Seven random runs on computer and phone. Every "frozen" flag was the cultivation sitting running normally; the testers now know it, and reruns
  were clean.
- On a phone there was no way to leave a cultivation or prayer sitting early. Menu now does it.
- **Checked:** both sittings on an emulated phone, full tests. Not a real phone.

## 2026-12-28 · The fish book
- **By:** Claude Code (non-stop building; task 70 of `docs/NEW_AREAS.md`).
- Each of the three waters has a named fish in each of the four seasons. A reel on the bite lands it the first time (20 to 50 coins, a place in the
  book, and a new deed at 3, 6 and 12). Missed seasons come round again; nothing depends on luck.
- **Checked:** server tests including a real cast and reel, full tests; the fishing page and book in a browser on a computer and an emulated phone.
  Not checked: a real catch by hand, a real phone.

## 2026-12-28 · Co-op played through; the phone pad no longer spills onto Menu
- **By:** Claude Code (non-stop building).
- Two browsers cleared The Rootbound Gate together, once with one on an emulated phone; both came back to the map spot they left. No freezes or page
  errors (the refused moves a mashing bot causes show as 400s).
- In an upright co-op fight the extra lines squeezed the direction pad over the Menu button. The pad's rows now shrink to fit.
- **Checked:** pad and button positions measured on three emulated phone sizes, solo and co-op. Not a real phone.

## 2026-12-28 · Menu testing: heroes
- **By:** Claude Code (non-stop building).
- Making, switching and deleting heroes work in a browser. Deleting the hero in play (or opening an empty slot) led to the new-hero screen with no
  visible way back; it now has "Your other heroes" when you have any.
- **Checked:** computer and emulated phone. Not a real phone.

## 2026-12-27 · You stay where you were after a fight
- **By:** Claude Code, for Andrew's "when beating a battle don't move you back to the town". Also merged the pause fix into `main`.
- The map remembered your spot only for some fights; after a road or most others it put you at your home town. Now it remembers it every time
  you leave the map. A defeat still carries you home, and so does crossing to another kingdom (the spot is per kingdom).
- If the page is reloaded mid-fight, you still start at home.
- **Checked:** full tests; in a browser in both lands, leaving a road returns you to the spot and a defeat sends you home. A won fight uses
  the same path but was not played through; other kinds of fight and a real phone were not checked.

## 2026-12-27 · Whoever you side with fights beside you
- **By:** Claude Code, last step of the non-stop build.
- In quarrels and brawls the side you picked now stands at your back and steps in with a light blow (4% of the foe's health) each time the foe attacks.
- **Checked:** server test, all classes in every quarrel and brawl, seen in a browser in both lands. Not checked: a phone.
- Also checked today: saves made by the live version (mid-road, in town, mid-dungeon) open unchanged in this one and play on.

## 2026-12-27 · Brawls on the road: beasts against bandits
- **By:** Claude Code, for Andrew's "the only manhwa where there aren't a lot of monsters is when they're fighting eachother".
- Six new meetings, three in each land: wolves and bandits over a deer, a bear whose cave was picked by bandits, and so on. They trade blows on the map until you choose a side or leave them to it. What is left of the other side then comes two at once (one at a time for a new hero). Each choice has its own ending.
- They are data in the kingdom files: a scene with `sides` and no `ways`.
- **Checked:** every class wins every one in every place it can appear; seen in a browser in both lands. Not checked: a real phone.

## 2026-12-27 · Fights use a quarter of the data
- **By:** Claude Code (non-stop building; performance and usage come first).
- Every move in a live fight used to bring back the whole game (recipes, roads, regions). Now the server leaves out what a blow cannot change and names it, and the page keeps its own copy. 13 KB a move became 3 KB, and the server's time for one fell from about 13 to 7 ms on the test machine. Fights end with the whole answer; pages opened before this still get it every time.
- A siege stop led by an elite now says its three come one at a time, which is what they do.
- **Checked:** new server test; a minute of random play in both homelands with reloads and menus mid-fight, no errors.

## 2026-12-27 · Every co-op dungeon opens against two
- **By:** Claude Code, for Andrew's "I feel like not every fight should be 1:1".
- The first room of all co-op dungeons now has a guard and a partner of its own (a wolf with the sentinel, a fox spirit with the boar, and so on). Both must fall. Each has less health, so the room is only slightly longer. Bosses stay as they were.
- The second foe's blow is now shown with a ring and can be dodged, in Bridgewatch too; before, it could not be avoided. A Warrior's floating swords help against whichever foe is left, and the phone's foe bar follows the one you aim at.
- **Checked:** bots clear all dungeons with every class pair as before; two real players' screens in a browser, both homelands, one of them phone sized. Not checked: a real phone.

## 2026-12-27 · More kinds of foe in the open, and packs of two kinds
- **By:** Claude Code, for Andrew's "there aren't a lot of monsters".
- Foes that only stood on named roads now also roam their country: cave spiders and rats on the coast, stone golems in the fens and heath, mountain bears and stone lions round Cloud Gate, lotus thralls in the sect peaks, and more.
- Some packs bring one of another kind, who stands last: bandits an archer, pirates a harpooner, cultists an assassin.
- On a phone the foe behind you is no longer cut off by the edge, and a foe stops talking when a fight word appears.
- **Checked:** bots win every country with all four classes; three-foe fights in both homelands in a browser. Not checked: a real phone.

## 2026-12-27 · The first fight in a country opens sooner
- **By:** Claude Code (non-stop building).
- The map fetches a fight's backdrop, ground and markers as soon as a foe of that country is in sight. On a slowed phone-like connection the first fight opened in about 1.4 s instead of 4 s.
- **Checked:** measured before and after in a browser. Not checked: a real phone.

## 2026-12-27 · Flow can be seen in co-op
- **By:** Claude Code, follow-up to Andrew's "make flow system feel nice".
- The battle log lay on top of the Flow rings in co-op fights; it now keeps two lines and sits below them. On phones the co-op deck shows the Flow row, and its gem lights up when it is full.
- **Checked:** a two-player fight in a browser, on a computer and phone sized. Not checked: a real phone.

## 2026-12-27 · Sieges and held lines are fought against several at once
- **By:** Claude Code, asked by Andrew ("I feel like not every fight should be 1:1").
- **Siege roads:** the three attackers of each stop now climb together instead of one after another (`Pack.siege`). Elites and the Second Circuit keep the waves.
- **Holding the line:** packs come here too. Convoy and lamp roads stay as they were: there the fight races a clock.
- **Checked:** `PackTest` (both siege roads, all classes), `RouteHazardTest`, `PacingTest`, pay per minute.

## 2026-12-27 · Ten more things happening on the road
- **By:** Claude Code, asked by Andrew (more monsters, and more fighters against each other).
- **Cindergard:** the goblin toll, wolves round a lambing field, diggers who dig from below, an old champion to duel, a sister and a mage arguing over a miracle.
- **Nine Peaks:** pirates on a ferry, three bandits telling tales, three empty bowls, a swordsman asleep under a tea stall, a runaway disciple and the senior sent after them.
- The map shows everyone in a scene, not only its leader.
- **Ground:** a map square still waiting for its picture no longer holds back squares that are ready.
- **Duels open sooner:** only the opponent's four pictures that are shown get loaded, for friendly duels too.
- **Checked:** a minute of random play in each land with reloads and screen turns mid-fight, no errors;
  every scene won by all four classes in every country it can appear in; six of them seen on the map in a browser. Not checked: a real phone.

## 2026-12-27 · Packs on the named roads
- **By:** Claude Code, asked by Andrew ("I feel like not every fight should be 1:1").
- The second fight of a road and the last one before its guardian are now against two or three, where the foes are the kind that keep company (`Pack.company`). Not on roads that race a
  clock or already come in waves (convoy, lamps, holding the line, siege), nor for elites or the Second Circuit. Pays half as much again as one foe, shared out.
- The old turn-based fallback on the server, which no screen uses, keeps one foe at a time.
- **Checked:** `PackTest` (both lands, saved mid-fight), `PacingTest`, pay per minute against the open country; played in a browser in both lands, one phone sized. Not checked: a real phone.

## 2026-12-27 · Duellists on the road, and quarrels where you pick a side
- **By:** Claude Code, asked by Andrew (more fighters against each other: "we don't rly have a whole lot on our game for either").
- **Duellists:** the challenger, a knight with no banner and a monk who will not move fight like a hero: raised guards, gathered blows, quick chains, opening Flow for you.
  From level 4; below that they are plain strong foes. Same rules as friendly duels (`FriendlyDuel`), health and force in `WildFight.DUEL_HEALTH` and `DUEL_ATTACK`.
- **Quarrels:** two disciples on a bridge (Nine Peaks) and two knights over a road (Cindergard) spar on the map. Stand with one, fight the other; each choice has its own ending.
  Scene data: `ways`, `sides`, `wins` in the kingdom files. Pay is that of any scene.
- **Phone:** road scenes no longer show the King's face because their text mentions him.
- **Checked:** `DuellistTest` (sides, saved fight, fairness for all classes at levels 4 to 54, no blow above 45% of full health); both quarrels played in a browser at level 1, one phone sized.
  Not checked: the raised guard on screen in these fights (it is the friendly duel's own), a real phone.

## 2026-12-27 · Group fights: monsters come in packs
- **By:** Claude Code, asked by Andrew ("I feel like not every fight should be 1:1").
- **Rules** (`src/Pack.java`): wolves, goblins, bandits, cultists and the like come two or three at once in the open country; boars, serpents and other loners stay alone.
  Pairs from level 3, threes from level 6. One attacks at a time and they swap after each blow. Strikes hit the one in front; the last blow of a chain, a charged strike and
  techniques also hit the others for 60%. A pack pays half as much again as one foe, shared out. Which foes come together is `packs` in each kingdom file.
- **Scenes** with as many foes as your level allows (wagons and the like) now meet you all at once instead of one after another.
- **Screen:** everyone is shown, some at your back, each with a small health bar; packs roam the map together.
- **Checked:** `PackTest` (turns, wounds kept, sweep, saved fight, fleeing); a skilled bot wins 6 of 6 with all four classes at levels 6 to 50, in 7 to 13 s. Pay is level with the roads.
  Browser: one pack fight in each land, one of them phone sized. Not checked: a real phone.

## 2026-12-27 · Phones: the pad walks again, looks like a console, and Flow makes itself felt
- **By:** Claude Code, asked by Andrew ("make the ds guy look more like a ds", in the game's own colours; "a way to make flow system feel nice").
- **Bug:** holding the phone's direction pad never walked the map, towns or dungeons (they name their keys in lower case, the pad looked for upper case). Confirmed on a
  copy of the live version; fixed in `touch.js`. Sent live by itself (2e62ee3), a fourth deploy that day, as a broken-game fix. The rest is not live yet.
- **Phone deck:** moulded shell, raised buttons with dark rims, a one-piece cross. Same places, sizes and colours as before; the cross is a little shorter on the smallest phones.
- **Flow** (`flow.js`, solo and co-op): strikes send a spark into a jade ring under the hero, one note higher each; a full row glows, lights Charge and the shell's gem;
  spending it throws the rings at the foe. Short lines teach it until you have used it three times. The painted rings had been cut in the wrong place and are now whole.
- **Flashes:** full-screen flashes blanked the whole picture for a moment; they now tint it at 40% at most (10% with the calm setting on).
- **Welcome screen and Journal** offer each land's own way to grow: sit and cultivate, or win back a dark shrine.
- **Checked:** phone emulation (small, normal, sideways). Not checked: a real phone, and the new Flow look in a co-op fight.

## 2026-12-27 · Combat review: teleporting gone, fights closer, guardians worth learning
- **By:** Claude Code, asked by Andrew ("look for any weird gui teleporting ... why it might be fun or not fun ... use that plan to make it fun").
  The findings, comparisons and plan are at the end of `docs/COMBAT.md`. On `main`, **not live yet**.
- **Teleporting:** foes snapped 35 to 190 px in nearly every recorded fight, because two movements fought over them; they now have one motion model. The
  phone picture dropped about 127 px and jumped back at scene changes, because the buttons vanished for a moment; they now stay.
- **Seeing the fight:** the camera is 1.5 to 1.7 times closer and frames both fighters; words stack; the map stays in view until the fight is ready;
  freezes take 10% of a fight, was up to 22%.
- **Guardians** have 25 to 60% more health in real time: 13 to 23 s for a good player from level 20.
- **One against many:** the next foe walks in without a reload and Flow carries over (scenes, shrines, sieges).
- **Momentum:** the Flow you win with carries into the next fight within 30 s. Swift foes from level 8 use their two-hit combo on the second blow, not the third.
- **Checked:** `StylePaysTest` (four ways to play, both homelands, levels 6 to 50), 60-a-second recordings, computer and phone emulation. Not checked: a real phone.

## 2026-12-27 · Early road foes strike back
- **By:** Claude Code. On `main` after the next full suite, **not live yet**.
- On the first roads an ordinary foe fell in 1 to 3 seconds, and 72 to 97% never struck once. They now have up to 1.9 times the health (2.2 in the Nine Peaks),
  fading to normal by level 17 (23 in the Nine Peaks): about 4 s a fight and 0 to 20% that never strike. Guardians, damage and pay are unchanged.
- **Checked** (`RoadPaceTest`): 16 of 16 careful bots clear each of these roads. Attack-only bots do too, except where they already lost some
  (Entrance Tunnels 8, Venom Marsh 13) and the Rope Bridges (12, was 16).

## 2026-12-27 · Stuck on an empty road after a fight, fixed
- **By:** Claude Code, found by random play in a browser. On `main` after the next full suite, **not live yet**.
- Turning the phone or resizing within a second of a fight's end left the hero on an empty road for good. The road scene now goes home when the hero is already home.
- Leaving a fight is timed by the real clock: on a slow screen it once took 5.7 s, now 1 to 2.2 s.
- **Checked:** stuck on the first try before the fix; 13 of 13 exits fine after it, computer and phone emulation. No automatic test covers this.

## 2026-12-27 · Meridians, scenes on the map, and both homelands balanced
- **By:** Claude Code. The rest of step 3, and steps 5 and 6, of the plan in `docs/POWER_SYSTEM.md`. On `main`, **not live yet**.
- **Open your meridians** (Path page, when ready to break through): six quick circuits that make the Heart Demon up to 20% weaker, once. Optional; a bad round never harms.
- **Scenes:** a challenger, a robbed porter, a false pilgrim (Nine Peaks); a robbed wagon, a haunted tower, a black banner (Cindergard). Read it, then
  step in or walk on. +3 Insight or Faith, then five wins before the next. Saving someone counts for the Vow of the Open Hand.
- **Balance** (`PathBalanceTest`, steady bots, walking times estimated): the homelands level within 15% of each other at levels 8 to 52, and
  roads pay 98 to 135% of what the open country does, so neither is a farm.
- **Checked:** every class wins every scene in every region it appears in. Scenes and meridians seen in a computer browser, the meridian round with
  stand-in data. Not checked: scenes on a phone, a real phone, and a whole breakthrough played by hand.

## 2026-12-27 · Vows and knighting for Cindergard
- **By:** Claude Code. Step 4 of the plan in `docs/POWER_SYSTEM.md`. On `main`, **not live yet**.
- **Vows** (`Vows.java`): once a shrine is lit, swear one of three offered, at a shrine you cannot pray at right now or on the Path page. Five in all: no potion for three
  wins, three wins above half health, tend the shrines, help two strangers, fell an elite or guardian. Letting one go costs nothing.
- **Ranks are given at a knighting:** level, kept vows (1, 3, 5, 8) and Faith (10 to 25); Saint also needs the Vigil. Ranks already held stay.
  The potions and coins that came with a rank's level still come at that level, knighted or not.
- **Checked:** all test classes pass. Newcomer bots who only swing and drink win the first shrines 10 of 10. Shrine and Path page seen in a browser.
  Not checked: the knighting button in a browser, and vows on a phone.

## 2026-12-27 · Cultivation, prayer, and foes across the open country
- **By:** Claude Code. Steps 1 to 3 of the plan at the top of `docs/POWER_SYSTEM.md`, without step 3's set pieces. On `main`, **not live yet**:
  the day's three deploys were used.
- **Nine Peaks, cultivate:** stand still outside a town, or at one of 12 spirit veins, and follow the qi round four circuits (`practice.js`).
- **Cindergard, pray:** 12 dark shrines, each won back in a chain of fights and then lit for good. Four bells ring a phrase to ring back.
- **Both:** three won fights before the next round, and never the same place twice running. "Calm cultivation and prayer" in Settings plays it for you.
  Marks on the minimap and area map; the Path page walks you to the nearest place that suits you.
- **Foes in the open** (`WildFight.java`, `roam.js`): something to meet in every region of both lands. They come at you if near your
  strength, can be outrun, and you return to the same spot. A loss costs half health and 5% of coins. 80% of road pay, no Insight or Faith.
- **Checked:** all 117 test classes pass. Bots of every class won all 32 fights in each of 12 regions, 2 to 12 seconds each; careless play lost
  0 to 26% health a fight. Browser runs in both homelands (computer: fights, shrine, bells, qi; emulated phone: looks only, both ways up).
  Not checked: a real phone, and how fast the two homelands level side by side.
- **Noticed:** ordinary road foes often fall before they strike once, even against a hero without gear. Queued.
## 2026-12-27 · Fights pause when a menu is open; menus tapped at random on phones
- **By:** Claude Code
- **Dialogue and menu fixes went live** 2026-12-27 08:33 UTC (`9c0be8a`), third and last deploy of the day; started without errors.
- **Bug:** opening the menu or journal in a fight did not stop it, and on a phone held sideways nothing appeared at all while the hero was being hit.
- **Now:** Esc, Menu, Journal, Help, Settings or leaving the tab pauses a solo fight: keep fighting, how to play, sound and keys, leave. The server
  (`RealTime.pause`) moves every timer on by the time paused, so a pause neither costs nor dodges a blow. A candle realm's candle still burns, and says so.
  Co-op fights cannot pause.
- **Checked:** `PauseTest`; pausing on a computer and an emulated phone upright and sideways, both homelands; a random tapper on phones (8 runs, both
  homelands, both ways up, from the map and roads) looking for freezes, cut-off or tiny buttons, odd text and errors. Not a real phone.

## 2026-12-27 · Every menu hammered for bugs; dialogue like a proper RPG
- **By:** Claude Code
- **Duels and menus went live** 2026-12-27 08:07 UTC (`dff7662`), second deploy of the day; started without errors.
- **Dialogue on computers:** big portrait, gold name plate, words that type out a few sentences at a time, then the replies. Enter, Space or a
  click finishes the line, then moves on. Townsfolk without a portrait use it too. No typing when the device asks for less motion.
- **Dialogue on phones:** the same portrait, typed words and late replies; tap to move on. Sideways it is a strip along the bottom, not the whole screen.
- **Bugs found and fixed:** a menu page could lie over the area map; a late answer from the server could pull you back to a page you had left, or
  open a menu while walking; leaving a co-op dungeon put everyone in the old capital screen, Nine Peaks heroes included.
- **Checked:** a random tester pressing buttons and keys: 17 full runs of 40 seconds, about 12,000 presses, both homelands, level 1 and level 60,
  from the map, shops and a road. It looks for freezes, overlaps, odd text, things off screen and page errors. All 13 runs after the first fixes were
  clean. Leaving co-op checked in both homelands. Phone dialogue seen upright and sideways in an
  emulated phone. Not covered: fights, random presses on a phone, a real phone, making, switching or deleting heroes.

## 2026-12-27 · Every menu on a computer in one proper window
- **By:** Claude Code
- **Menus** (Andrew: "every menu in this game ... more like a polished game"): one window for all of them (`menu-window.js`), drawn sharp in HTML.
  Quests, Path, Equipment, Stats, Guild, Adventure, Pastimes and Hero are tabs, one press apart. Every choice says what it is for,
  prices and counts line up on the right, and long lists scroll instead of paging.
- **Format borrowed from good RPGs** (Andrew: "go steal menus and gui from a better game ... just how they format it"): the main menu shows
  your hero standing beside one plain list. Equipment has the hero with worn gear and stats on the left, the bag with filters in the middle, and
  details on the right: better or worse than what you wear, and wear, improve, protect or sell. All art is our own.
  Opening it no longer leaves the place you are in. **Path** shows the whole ladder of ranks or realms.
- **Also in the window:** signing in, making a hero, shops and inns, talk (along the bottom, with a portrait), maps, co-op menu and lobby.
- **Keys:** arrows go to the nearest choice, Tab and Shift+Tab change page, Backspace goes back, Escape closes. The mouse works everywhere.
- **Paper Pavilion:** foes hit a little less hard. A Rogue playing steadily won only about half its runs, right at the limit of the test.
- **Checked:** full suite (one failure, the Pavilion, fixed and run again); all 41 screens in both homelands, ten shops and counters, buying to selling,
  sign-up, small window and landscape tablet, no page errors. Phones, upright and sideways, never build the window and keep their own sheet.
  The road's menu and guild pages open too. Not checked: the guild room itself, stops along a road, a real computer or tablet, a person playing.

## 2026-12-27 · Duels you have to think about, no black boxes, M on the World map
- **By:** Claude Code
- **Duels** (Andrew: "just spam attacks no difficulty at all"): the other hero now fights by class with its own six moves, and raises a guard.
  A plain strike into a raised guard is turned aside, costs Flow and is answered; a charged strike or a technique breaks it. Your own
  gear is weighed too, so strong gear no longer makes it a walkover. Flow comes from finishing a chain, countering, perfect dodges and
  breaking guards, not from single strikes (`src/FriendlyDuel.java`).
- **Moves at once:** every solo fight opens with 1 Flow (duels 2), so a first technique needs no strike before it.
- **Black boxes:** a technique that is not ready darkens its own picture instead of getting a box over it (`hud.js`).
- **World map:** M closes it; it no longer opens the area map underneath.
- **Checked:** full suite, two tests changed for the opening Flow and run again; `FriendlyDuelTest` with five kinds of bot: strikes only 0 wins
  and pressing everything 0 wins in every class, homeland and level, good play 9 to 12 of 12, sharp play 12 of 12. Guard seen on desktop and an emulated sideways phone. Not tried by a person or on a real phone.

## 2026-12-27 · Big update live; Wilds heroes and companions saved; chat closed
- **By:** Claude Code (art by Codex)
- **Live** 2026-12-27 07:03 UTC (`c00ceb6`), first deploy of the day: secret realms, creature journal, road guests, errands, duels, music and the
  shared saves lock. It started without errors, the sign-in page loads and all 42 page files answer. Not checked: a signed-in hero on
  the live game (Andrew), a real phone, live speed.
- **Art branch, not on `main`:** Codex's D1 and D2 (52 hero files, 12 companion strips, 3 icons) reviewed, given version tags and pushed with the
  latest game merged in; full suite passes there. Open checks are in `QUEUE.md`.

## Furnish Elderlodge and the three regional camps · Codex
- D5. Nine exteriors, four camp variants, three rooms. Hidden Edge preview found 19 painted buildings, one of each service, all three rooms and all three camp shelters. No page errors.

## Paint the four Wilds roads and Elderlodge at dusk · Codex
- D3. Verified all five 1152x648 backdrop textures in the hidden Playwright map after the Wilds opening. No console errors.

## Part 12 D4 · Codex
- Checked the game's adjusted terrain, scatter and scenery in the hidden Wilds. Connected all four road scenes to their region sheets and the Elderlodge marker to the area map and touch menu. The phone menu originally dropped the image when rebuilding the buttons.
- Local Playwright with touch emulation at 844×390 and 390×844. Checked all four map regions, the visible pin, closing the menu by touch, and road painting for four Wilds areas plus Cindergard and Nine Peaks. No console or page errors in the final run. JavaScript syntax, WildsTest, ScriptVersionsTest and ArtTiersTest passed. No physical phone run or deployment.

## Wilds D4 sources · Codex
- Saved four ground sheets, four decal sheets, four scenery strips and the 143x127 Elderlodge marker in docs/art-packs/D4. Checked 13 PNG/WebP pairs, previewed in isolated phone layouts and rechecked aligned edges after adjusting the 16 ground variants.

## Part 12 source exports · Codex
- Verified 69 PNG and lossless WebP pairs for A3, B icons, F5–6, G3–4, H UI and I5–6 under docs/art-packs. Compared alpha and every visible pixel. In-game check pending.

## Part 12 F4 · Codex
- Saved Misty Stair, Stonefang Caves, Reedwater and Forgotten Ruins in docs/art-packs/F4. Checked all six PNG/WebP pairs at 1920x640 for pixel equality and horizontal edge continuity.

## F4 Cloud Gate · Codex
- Andrew approved green Whispering Woods. Saved the simple timber gateway above the clouds in docs/art-packs/F4/ninepeaks. Checked both opaque 1920x640 exports.

## F4 Whispering Woods · Codex
- Saved the greener oak and fern revision at 1920x640 under docs/art-packs/F4/cindergard. Verified opaque PNG and lossless WebP dimensions.
## 2026-12-27 · First save backup; the database's place is unknown
- **By:** Claude Code (Andrew ran the backup)
- `scripts/backup.ps1` saved to `wayfarer-backups` in Andrew's user folder. Its own check passes: 5 accounts, 4 saves. Not compared with the live
  database, which the AI cannot see. Restoring it has only been tried on test databases.
- **Correction:** the entries below say the database is in Ohio. That was read from another project's Supabase. The real region is unknown,
  so the Ohio server may not help. It is still not connected.

## 2026-12-27 · Secret realms (in the 2026-12-27 deploy)
- **By:** Claude Code
- Task 57. Six short trials (three per homeland), found by clearing a road: Menu, Adventure tools, Secret realms. Three foes in a row under
  one rule: a candle (or incense stick) that burns down, a place where you start on less than half health with no draughts, or three keepers you face in the order you
  choose, each helping with the rest. Optional; a loss costs nothing; coins once; a deed and a line in Stats. Existing art only.
- Rules in `src/SecretRealms.java`, command `realm`. No table or save format changed.
- **Fixed on the way:** fights that start in town (Ten Bells, duels, caves, the yard, trials) showed the last road walked, "Stop 1 of 5"
  and "Back to camp".
- **Checked:** `SecretRealmsTest`: 24 runs per class and skill in every realm; blind attacking never beat more than a quarter, careful
  play won at least half, sharp play at least three quarters. In the browser: Lamplighter's Stair on desktop (one loss to blows, one to the
  candle), Incense Hall won on an upright phone. The candle is 100 s, not the 75 s the bots needed, because people also walk. Glass
  and Thrones were fought only by bots. Not tried on a real phone.

## 2026-12-26 · Second server created in Ohio (not connected yet)
- **By:** Claude Code
- Free Render service `wayfarer-ohio`, built from `rework`. The old server is unchanged and still live.
- It has no database values yet, so it refuses to start (`ProductionGuard`). Nothing about speed or saves has been checked on it. Next
  steps are in `QUEUE.md`, "Waiting on Andrew".

## 2026-12-26 · Players no longer queue behind each other (in the 2026-12-27 deploy)
- **By:** Claude Code
- **Found by a load test:** every command from every player took one shared database lock, so the whole server did one command at a time.
  Each one also waits on several trips to the database (its region is unknown; see the correction above).
- **Now** solo commands share that lock (each changes only its own save, which its version number protects). Co-op, guild and hero
  switching still run alone, and get their turn in order (`SocialStore.share` and `lock`). No table or save changed.
- **Measured** on this PC with a simulated 50 ms distance, ten players: 2.6 to 8.8 commands a second, usual wait 2.2 to 1.0 s, worst 12.9 to
  1.3 s. The local driver makes extra trips, so live waits should be shorter; live speed was not measured.
- **Checked:** `SaveLockTest` (three tabs per hero pressing at once: nothing lost or paid twice; co-op work stays alone and is not starved)
  on the local database and on real PostgreSQL in GitHub Actions; full tests.

## 2026-12-26 · Bug check of everything waiting to go live
- **By:** Claude Code
- **Fixed:** Ten Bells wins went into the creature journal, and Ten Bells and friendly duels counted toward wins and win streaks, so
  losing a duel "for nothing" reset your streak. Neither counts now (found before it went live).
- **New test, `RandomButtonsTest`:** bots press every command in random order with values the game shows, in all three homelands and at four
  levels, and check for crashes, impossible amounts and saves that won't reload. A one-minute run was clean; 18 rarer commands were never
  accepted in it (such as gifts, home decorating, puzzles and the tower), so they rest on their own tests. New commands join by themselves.
- **Old saves:** 120 saves written by the live version's own code, some mid-fight, opened unchanged in the new one and played on.
- Server, duel, key, sound and music changes were also read through; nothing else found. Not checked on a real phone.

## 2026-12-26 · Errands for your squires and disciples (task 73, in the 2026-12-27 deploy)
- **By:** Claude Code
- Followers only fetched materials. Now you can send each on an errand (scout, market, village). It lasts five won fights, never a clock,
  and they fetch nothing meanwhile. Back in town they tell you how it went (18 short tales), bring a little, and grow braver, sharper or
  kinder by what you ask of them (`src/Errands.java`; flags `errand:` and `grown:`, no database change).
- **Rewards:** the first pay nearly doubled early coins when all three went to market; cut to under half a fight's coins per fight at level
  5 and about a fifth later, and a test holds it there.
- **Checked:** full tests (4 new, one through real fights); seen with a Nine Peaks hero on desktop and an upright phone, no page errors.

## 2026-12-26 · Foes who can talk, talk (in the 2026-12-27 deploy)
- **By:** Claude Code
- Bandits, pirates, cultists, raiders, goblins and the named bosses say a short line at the start of some fights and at half health
  (`play/banter.js`). At most two a fight, hidden while a blow is coming, never the same line twice running. Beasts stay silent.
- **Checked:** a boss fight on desktop (both lines, none over a tell); the look on both phone shapes; no page errors. Not in co-op.

## 2026-12-26 · A tested backup for every save (task 40)
- **By:** Claude Code
- `scripts/backup.ps1` saves, checks and restores every account and save (`src/web/SaveBackup.java`; how-to in `docs/DEPLOYMENT.md`). Saving
  only reads. Restoring refuses a database that has players, and a damaged file. It won't write inside a git folder, because the file
  holds password hashes and this repo is public.
- **Checked:** round trip on the local database and, in GitHub Actions, on real PostgreSQL 17 (new `backup` job); damaged files, occupied
  databases and forgotten tables are tested. **Never run on the live database:** no backup of the live saves exists yet.

## 2026-12-26 · Somebody new at the middle stop of each road (in the 2026-12-27 deploy)
- **By:** Claude Code
- The middle stop of every road was the same spring-or-supplies choice. One of six guests now rests there too, different from walk to
  walk and with their own people in Cindergard, the Nine Peaks and the Wilds: healer, smith, cook, trainer, storyteller, forager.
- **A trade, not an extra:** taking the guest's offer uses up the stop. Settled when you set out, so reloading changes nothing; pay follows
  the road's level (`src/Waystop.java`).
- The stop's text ran off the panel on desktop. What each choice does now shows when you highlight it; the road's story line is in the
  banner on arrival.
- **Checked:** full tests (5 new). Bots of all four classes on four roads win 44-48 of 48 whichever choice they take. Seen with a hero of
  each homeland, on desktop and both phone shapes (the last text change only on desktop and a sideways phone); no page errors. The Wilds
  guests are tested but not seen in game.

## 2026-12-26 · Creature journal for every homeland (in the 2026-12-27 deploy)
- **By:** Claude Code
- The journal only listed Cindergard's 24 monsters, for everyone, and lived in the browser. Now it covers every region of the kingdoms you
  know, your homeland first, with each foe's weakness, resistance, the fitting that bites it, boss advice and how often you beat it.
- **Kept in the save** (`src/Journal.java`, flags `beast:<name>:<wins>`; no database change). Older heroes keep what their browser noted,
  and guardians of roads they cleared count as beaten. It is fetched only when opened (`/api/journal`).
- **Not counted:** practice fights, duels, co-op.
- **Checked:** full tests (4 new); two real fights on a Nine Peaks road recorded; seen on desktop and at phone size, no page errors.

## 2026-12-26 · Road events for each homeland (in the 2026-12-27 deploy)
- **By:** Claude Code
- **People on the road** (task 63): 21 small meetings on the map instead of 6. Four can happen anywhere, seven belong to Cindergard, six to
  the Nine Peaks and four to the Wilds; the place you stand in decides. None repeats until you have seen them all. They use the animated
  townsfolk already in the game instead of old tiles. Outcomes are in `RoadEvents.java`, words in `core.js`.
- **Balance:** no choice pays more on average than about one fight's XP, or more coins than the old best choice. The cap of 15 a day stays.
- **Checked:** full tests (every choice does something, none kills, both sides offer the same choices); all seen on the map, one played
  through at phone size.

## 2026-12-26 · First visit opens about 1.5 seconds sooner (in the 2026-12-27 deploy)
- **By:** Claude Code
- The map no longer waits for pictures the player can't see at the start (the other homeland's towns, landmarks, outer streets, riding
  strips). See-through stand-ins hold their place and the pictures fade in (`artSoon` in `art.js`, list `mapArtFar` in `world.js`).
- **Measured** on a slowed connection (about 10 Mbps, 60 ms), nothing cached: Cindergard on a desktop 5.6 s to 4.0 s, two runs each; Nine
  Peaks at phone size 6.5 s to 5.0 s, one run. Return visits are cached and should not change much. The server's wake-up is separate.
- **Checked:** every deferred picture ends up in place at its right size; leaving the map mid-download and coming back works (a bug there
  was found and fixed); no page errors; full tests. Not on a real phone.

## 2026-12-26 · Three co-op dungeons for the Nine Peaks (in the 2026-12-27 deploy)
- **By:** Claude Code
- **New** (tasks 27 and 59): the Fox Shrine (levels 1-6, open from the start), the Boiling Grotto (16-25, after route 14) and the Buried
  Bell Court (31-40, after route 17). All four older dungeons were in Cindergard. They use pictures already in the game.
- **Bosses:** the Grotto Salamander opens with poison. The Bell Arhat guards, then strikes heavily every other beat.
- **Menu:** your homeland's dungeons come first; the other homeland's locked ones stay hidden until you earn them.
- **Checked:** co-op bots in real time, all six class pairs: skilled pairs won 6 of 6 in each. Never dodging won 6 of 6 in the Fox Shrine
  (meant for new heroes), 3 of 6 in the Grotto and 0 of 6 in the Bell Court. All three boss rooms seen on desktop, the Bell Court also on
  an emulated upright phone, the menu on both phone shapes. Not played start to finish by hand, and not on a real phone.

## 2026-12-26 · Road summary; the last two unseen win screens (in the 2026-12-27 deploy)
- **By:** Claude Code
- **Road summary** (task 26): finishing a road shows the XP, coins, gear, sold gear and trophy it gave, and which gear beats what you wear.
- **Bug fixed:** since fights became real time, the server's tally for a road left out everything the fights paid. Only the tally was
  wrong; heroes always got their rewards.
- **Menus on a computer:** a menu with much text and three buttons or fewer now gives the text a wider column.
- **Small fixes:** a boss's name showed twice above it in a fight and stayed floating afterwards; the region message read badly in the Wilds.
- **Checked:** full tests (new one for the tally). Seen on desktop and both emulated phone shapes: the summary, a Great Hunt win (Old
  Mossback), a Lantern Crypt win and the co-op rescue screen. Test heroes' saves were edited to reach them quickly.

## 2026-12-26 · Music for every place, six more hidden places (in the 2026-12-27 deploy)
- **By:** Claude Code
- **Music** (task 39; `play/music.js`): roads and villages were silent, because they asked for tunes that did not exist, and the rest was
  random notes. Now each homeland has its own instrument and scale, with a tune for the map, towns, villages, roads, the pack, fights and
  bosses. Also wind, birds (not in winter) and dripping caves. All made in code; nothing to download. The volume settings cover both.
- **Hidden places** (task 57): six more, three in each homeland, with three new puzzles: weights that make an exact sum, ice you slide
  over, and mirrors that turn a beam. 80 coins each, once.
- **Test fix:** GitHub's tests failed after the Wilds commit because two files had Windows line endings when stamped. The stamping
  script now fixes line endings itself; GitHub's run passed again.
- **Checked:** full tests (each puzzle solvable, none trivial); all six solved by clicking and reachable on foot; both phone shapes
  emulated; all 21 tunes measured for clipping, clicks and gaps; tunes switch, mute and turn off. Nobody has listened to them yet.

## 2026-12-26 · Wilds ground and scenery (D4) in the hidden Wilds
- **By:** Claude Code; pictures by ChatGPT (art branch, 3bed205)
- The four Wilds regions now use their own ground, scatter and scenery instead of borrowed ones. Still hidden behind `/play/?wilds`.
- **Changed for the game** (originals untouched on the art branch): the 16 cells of each ground had darker or lighter edges that drew a
  grid, so the game's copies are evened out. The huts in the scenery strips are not scattered, and trees come up more often.
- **Map fixes, Wilds only:** soft borders between grounds instead of square steps, and painted ground right up to Elderlodge.
- Other kingdoms load none of this art. `town-icon-elderlodge` is in the game files but nothing shows it yet.
- **Checked:** full tests; all four regions on desktop, Whitepine and Heartwood on phone sizes, a Cindergard map; no page errors. Not on
  a real phone.

## 2026-12-26 · Friendly duels, your own keys, clearer signs (in the 2026-12-27 deploy)
- **By:** Claude Code
- **Friendly duels** (task 60): on the map, "Meet" another player, then Friendly duel. You fight a copy of their hero, played by the
  game, so lag can't spoil it. They must be online to be challenged, and they are not told. Levels are evened out; part of what
  their gear and training add is kept. Nothing is won or lost except a count of wins. Their save is only read. Bots, all classes in
  both kingdoms at levels 5, 35 and 70: attack-only wins 0 to 4 of 12, 8 dodges in 10 wins 7 to 12, near-perfect wins all.
- **Keys** (task 35; Settings, Keys; hidden on phones): `keys.js` turns a chosen key into the usual one, so scenes need no changes.
- **Colour-blind cues** (task 37): fight tells already had shapes. Added: "CLEAR" and blue when you are off marked ground, and dots on
  rare, epic and legendary gear in the pack.
- **Fixed on the way:** other players stayed as the old blocky figure when their picture loaded late; the "adventurers online" line
  sat behind the health bar; the area tip covered a boss's health bar.
- **Checked:** full tests; duels on screen on desktop with a hero from each kingdom and on an upright phone size, no page errors; key
  changes, gear dots and the CLEAR sign on desktop. Settings, What's new, Ten Bells and larger text also looked right on the upright phone; Ten Bells and the pack
  sideways too. Not seen: a duel won on screen, a real phone.

## 2026-12-26 · Ten Bells, seasons, comfort settings, tests on every push (in the 2026-12-27 deploy)
- **By:** Claude Code
- **Ten Bells** (task 58; Menu, Adventure tools): ten foes in a row, the same for everyone that week, from level 10. Best score and
  time are kept for the week, coins once a week at 3, 6 and 10 bells, nothing lost by falling. No board of other players' scores:
  that needs a database change. Bots, all classes in both kingdoms at levels 12, 35 and 70: attack-only stops at bell 4 to 5, 8 dodges in 10
  reaches 7 to 10, near-perfect reaches 10. Two to seven minutes.
- **Seasons** (task 61): spring, summer, autumn, winter, four weeks each (winter now). One trade gathers one more, autumn pays more
  for materials, a seasonal wanderer appears on roads already cleared, and the map's ground and air change. First walks never change.
- **Settings:** music and effects loudness, screen shake off, larger panel text on phones, and What's new (`play/news.json`, written by
  `scripts/update_history.py`).
- **Tests on every push:** `.github/workflows/tests.yml` runs on GitHub, not Render.
- **Checked:** full tests, also run as if in each other season (two tests would have failed next autumn; fixed). Played in the desktop
  browser: Ten Bells start, change of bell and finish, settings, news, winter and autumn. Not checked: a phone, sound by ear.

## 2026-12-26 · Art order updated, build chat closed
- **By:** Claude Code
- `docs/art-packs/ORDER.md` now has the order given to Andrew, with the Wilds moved up and the first ChatGPT prompt. Notes only;
  nothing new to deploy.

## 2026-12-26 · Broken on sideways phones: road stops had no buttons (deployed)
- **By:** Claude Code
- **Was live since the sideways-phone menus (59f5f18):** on a phone held sideways the waystation, task, route-complete and
  defeat screens showed no choices, so the hero was stuck until the phone was turned upright. Now they open like other menus.
- Went to the live game with the whole batch since 5bcc153. That is over the daily limit (Render lists six deploys earlier on
  2026-12-26, counting all chats), under the broken-game exception, and replaces the deploy planned for 2026-12-27.
- **Checked:** full tests; rescue, scout, spring, task, complete and defeat on an emulated sideways phone in both homelands;
  rescue and scout also upright; selling five materials both ways.

## 2026-12-26 · Every co-op dungeon room checked on a phone
- **By:** Claude Code
- What to do now (dodge, disarm, the boss's task) shows in the phone's own readable text line instead of tiny, overlapping
  words in the picture. Each room's own button (Disarm, Sever the roots) comes first, not off the edge of the screen.
- The end screen lists the rewards. On shorter upright phones the move pad no longer runs into the buttons below it.
- The Rootbound Warden (stone golem) and the Mistbinder (dark cultist) use painted stand-ins instead of old drawings.
- **Checked:** full tests; all four dungeons played by two scripted heroes, one phone upright and one sideways, with health
  topped up and foes weakened. The Lantern Crypt run stopped at the rescue screen, so its victory was not seen. Not hand-played.

## 2026-12-26 · New heroes reach the map sooner, and in the right town
- **By:** Claude Code
- **Bug fixed, never live:** since the Wilds groundwork (4eebc87), Nine Peaks heroes started at Cindergard's gate instead of
  Cloud Gate. Now covered by a test.
- The opening scene fetches the map's art while its lines are read: the wait for the map after it fell from about 3.6 to 1-2
  seconds at 10 Mbps when the opening is watched for a few seconds. Skipping at once saves less.
- On a sideways phone the map was built twice after the opening; now once.
- **Checked:** full tests; both homelands, sideways and upright phone, and desktop in the browser. Known and harmless: on a
  sideways phone the opening restarts once at the start, so the console may say "Texture key already in use".

## 2026-12-26 · Race times measured, and the flaky browser checks explained
- **By:** Claude Code
- Measured the shortest walkable way round all six races from both homelands: a clean gallop beats gold by 18 to 29%, and
  running on foot takes silver or bronze. No change needed. Nobody has ridden one by hand yet.
- Browser checks right after a server start sometimes had no hero. The helper signed up while the page was still opening its
  session; it now waits (`docs/BROWSER_CHECKS.md`). The game itself signs up fine on a fresh start. No game code changed.

## 2026-12-26 · A stall at home
- **By:** Claude Code
- Spare gear can go on a stall in your home (one to three places, by house size). It sells for one and a half times the shop's
  price once you have won eight fights; until then you wait, and you cannot take it back.
- **Checked:** full tests, one of them that buying from the shop to sell here never pays; a piece put on it in an emulated phone.

## 2026-12-26 · Four fixes from the third bug check
- **By:** Claude Code (bug check by a separate agent; it found no way to gain or lose anything by cheating)
- The training yard brings you back to where you stood, shows your tally when you leave, and its partner keeps up with you past
  level 20. Joining or finishing a festival now says what you got. Race boards take less time to place when the map loads.
- **Checked:** full tests; the return and the tally in the browser.

## 2026-12-26 · Nine Peaks class arts at full strength in co-op
- **By:** Claude Code
- In dungeons a class art now leaves the same helpers it does alone: the floating sword or array strikes as the foe attacks, the
  ring of blades, ward or bell takes a blow (also for the partner standing in front), smoke softens the next one, and the
  Assassin's double repeats moves. The party view counts them. Only Heaven's Mark stays solo, since dungeons have no talismans.
- **Checked:** co-op balance, boss and class tests still pass, plus a new test of the sword and its ring. Not seen on screen.

## 2026-12-26 · The Academy's hall
- **By:** Claude Code
- Menu, Pastimes, The Academy now leads into a hall you walk about in (once your home region is cleared): the visiting masters,
  the Party Board, the Great Library (creature journal, deeds, adventurers) and the way out to the training yard. It borrows the
  library rooms. Left: the city outside (needs art) and a player market (needs its own rules against abuse first).
- **Checked:** closed and open gates, all four corners and a trip to the yard, in an emulated phone for both homelands.

## 2026-12-26 · Training yard
- **By:** Claude Code
- Menu, Adventure tools, Training yard, for every hero from level 1: a wooden post that swings but never hurts, or a sparring
  partner of your own level who hits back. Leaving always works and tells you your damage a second. Nothing counts: health,
  potions, meals, technique mastery, deeds and festival lists end as they began. Cedric's duels moved onto the same screen.
- **Checked:** tests for all four classes that the save is the same before and after; played a few seconds in a desktop browser.

## 2026-12-26 · Weekend festivals
- **By:** Claude Code
- One of four festivals is on every Friday to Sunday (UTC), named for each homeland: Harvest Fair, Riders' Day, Lantern Night,
  Makers' Fair. Join under Menu, Pastimes: three small things you would do anyway, then a keepsake for your home and 60 coins,
  once per weekend. Each comes back every four weeks, so nothing is lost for good. `src/Festivals.java`.
- **Not done:** towns look the same during a festival; decorations wait for art.
- **Checked:** full tests (dates, turns, one payment, real counters); joined and read in an emulated phone.

## 2026-12-26 · Visit a friend's home; seven fixes from the bug check
- **By:** Claude Code (bug check by a separate agent)
- Walk up to another player on the map and look in at their home, if they have opened their door (home panel, off by default).
  A visitor sees the room and its furniture only: no gear, coins or account name. `src/web/VisitController.java`.
- Fixed: homeowners with old saves get their trophies and letters; the hero stands still while gathering by the road, and the
  work counts even if you leave; a refused cast no longer uses up the spot; the chosen manual art shows in co-op too; tapping to
  walk keeps the race arrow; towns passed in a race unlock fast travel.
- **Checked:** full tests; in two browsers a closed door refused and an open one let a phone visitor in and out again.

## 2026-12-26 · Road races
- **By:** Claude Code
- Six timed races between towns, from a noticeboard by the road outside each start. Follow the arrow from town to town; bronze,
  silver and gold each pay once (20, 40, 80 coins, double on the Long Road). Gold wants a horse. No fee, nothing to lose, and
  wandering foes leave a racer alone. Times come from the real map's shortest ways; the server keeps the clock. New deed.
  `src/Races.java`, `play/races.js`.
- Fixed: the riding badge showed both of its two pictures at once.
- **Checked:** full tests; all six boards stand for both homelands; one race finished in the browser on desktop and an emulated
  phone by placing the hero at each stop. Nobody has ridden one at full speed, so the medal times still need a real try.

## 2026-12-26 · Letters at home
- **By:** Claude Code
- Twelve letters reach a hero who owns a home, from the innkeeper, the smith and the friend of their homeland. Each comes once,
  because of something done (first road, first harvest, a pet, a hundred wins, the last boss), never on a timer. Each encloses a
  dish, a few coins or a piece of furniture. Old letters can be reread. `src/Letters.java`.
- **Checked:** full tests (every letter opens for every homeland); one letter opened in an emulated phone, no console errors.

## 2026-12-26 · Combat plan finished: choose your manual art
- **By:** Claude Code
- A hero with several manuals picks which art is always ready in a fight (Hero & settings, Build & skills). That was the last
  open item of "Read, Break, Finish". What is left is Andrew's feel check on a real phone ("Waiting on Andrew").
- **Checked:** server and client tests. The new buttons were not looked at on screen.

## 2026-12-26 · Area map on phones; four fixes from the bug check
- **By:** Claude Code (bug check by a separate agent)
- On a phone the area map lists its places as buttons, nearest first, instead of hiding tiny pins behind the panel.
- Fixed: in co-op, a partner covered by Protect no longer also "parries" the blow that lands on the protector; the gear hint no
  longer points at gear in the home chest; equipping from the chest needs room in the bag; older saves get their trophies.
- **Checked:** full tests with a test for each server rule except the hint; fast travel from the list in an emulated phone.

## 2026-12-26 · Wayside spots (bigger continent, step 3)
- **By:** Claude Code
- Ninety fishing banks, herb patches and ore outcrops lie along the roads, the same places every visit. Walk up and work one
  with the usual timed play; it rests until you next open the map. Same server rules and costs as the gathering menu.
- **Checked:** all ninety reachable from both homelands, one worked on screen, no console errors.

## 2026-12-26 · A home of your own
- **By:** Claude Code
- Any empty house you can walk into is for sale (500 coins, 100 to move, two extensions). Inside: carry furniture and put it
  down where you stand, a trophy for each region's boss you beat, a chest for spare gear, and a garden that grows with
  fights won, not time. Menu, Pastimes, "Go home" opens it from the map. Comfort only; it never touches a fight.
- Uses art already in the repo. Everything is stored in the hero's existing flags: no database change, and gear in the chest
  stays in the save.
- **Checked:** `HomesTest`, full tests, bought and furnished on screen on desktop and an emulated phone, both homelands.
  Not yet: friends visiting, outfits, an attic of saved layouts.

## 2026-12-26 · Combat: each region leans on its own foes and tells
- **By:** Claude Code
- Every ordinary foe now has a family. From level 6, armoured foes gather and then land one big blow, casters wind up
  something to interrupt or feed on you, swift foes strike twice, and river and marsh foes poison. Before this most Nine
  Peaks foes only swung.
- Two weak spots found by testing more fights per check: a Warden could mash through the White Lynx (5 of 8 tries, now 0),
  because thorns paid for being hit (20% down to 12%); and the Lich Acolyte dragged on for a Cleric (heals less now).
- **Checked:** full tests, with the mash check on eight different fights and twice the pacing seeds. Not played by hand.

## 2026-12-26 · Combat: partners break a foe and finish it together
- **By:** Claude Code
- Co-op foes have a break bar both partners fill, by dodging, parrying (a late strike against a quick blow at one partner),
  interrupting or Flow techniques. Plain strikes do not fill it: that let button-mashers win too often. A full bar drops the
  foe; each partner has one finisher and the second hits half again as hard. "Plain fights" still works per hero.
- Fixed: a co-op foe's coming blow lost its danger ring on 2026-12-22 (a comment had swallowed the code). It was live too.
- **Checked:** full tests; bot pairs; a two-browser fight on an emulated phone (bar, drop, both finishers). Not by hand.

## 2026-12-26 · Combat: marked ground; the fight bar keeps class and sect arts
- **By:** Claude Code (bug check by a separate agent)
- The fourth tell: an elite's heavy blow (level 8 up) or a desperate boss's falls on a ring of ground. Walk out or dodge;
  the foe is then stuck for a moment and its break bar fills. Same damage as before; plain fights unchanged.
- The bug check found that the new shorter bar hid the Nine Peaks class art and sect technique (never deployed). Fixed: those
  always stay. Co-op uses the same rule, so a high-level hero sees their ultimate there again.
- **Checked:** tests; bots; the ring, walking out and the opening in an emulated phone fight. Not tried by hand.

## 2026-12-26 · The Wilds: ground, camps and co-op
- **By:** Claude Code
- The northern land is four regions with roads: Windsea Plains, Mossfall Wood, Whitepine Taiga, the Heartwood. Three small
  camps (Longgrass, Snowline, Last Fire) each have a keeper, a waystone, fast travel and their region's roads; Elderlodge's
  gate now lists Mossfall only. Twelve sights to find. The area map shows the Wilds by itself. All with borrowed pictures.
- In co-op a Wilds hero's companion and class mechanic now work.
- **Checked:** every camp, door and sight is reachable on foot; Cindergard and Nine Peaks maps unchanged; full suite passes.

## 2026-12-26 · The Wilds: Elderlodge and Mossfall Wood with stand-in art (task 45, first pass)
- **By:** Claude Code
- Hidden: the homeland card shows only on `/play/?wilds`. A Wilds hero's map gets a northern band (`openNorth`) with
  Elderlodge, its townsfolk, the road gate and Mossfall ground; the companion follows on the map (creature art); a
  Companion menu; the tracker follows the Wilds roads. Other homelands' maps and lists are unchanged.
- Also fixed: the hidden kingdom's roads and regions no longer appear in other players' game at all.
- **Checked:** emulated phone: create, intro, town, take a road, fight. Not checked: interiors, the Great Hunt from the
  screens, co-op. All art is borrowed.

## 2026-12-26 · The Wilds: inn, lodge house and companion in fights
- **By:** Claude Code
- Elderlodge's fire hall and lodge house work (sit by the fire, Seasons, Great Hunt button); each homeland's ladder words
  and origin names come from its own file; the companion walks the road and stands by in fights (art only).
  `tests/play_regression_test.cjs` passes again (stale stubs).
- **Checked:** emulated phone screens; client tests. The Great Hunt itself only by the server test.

## 2026-12-26 · Fixed live: the game froze on returning to the map
- **By:** Claude Code
- A hero past the first rank or realm froze the whole game on coming back to the map, until a reload: the glow, horse and
  bonded weapon were reused after the last visit destroyed them. Reproduced on the live code (0 frames), gone after the fix.
- `tests/play_regression_test.cjs` now fails if a picture made on demand is not reset.
- A fourth deploy that day, allowed as a broken-game fix.

## 2026-12-26 · The Wilds: companion orders; fewer buttons in a fight
- **By:** Claude Code
- The companion attacks, guards (takes one blow in nine) or fetches coins; set in its menu. A fight shows four techniques
  and the ultimate (a saved loadout decides), for every kingdom. Closer stand-in backdrops for the four Wilds regions.
- **Checked:** emulated phone: all four regions, tracking, calming, the Great Hunt (a loss) from the screens; bots with
  each order in the Great Hunt. Not seen on screen: a Great Hunt win, co-op.

## 2026-12-26 · The Wilds: tracking and calming; bug check of the day's work; tests 20 times faster
- **By:** Claude Code (bug check by a separate agent)
- **Tracking:** once per trip, read three signs and find a rare beast, one per region (`WildHunt.java`). **Calming:** a worn
  beast leaves in peace if two of its blows miss while you hold back: extra Kinship, no loot. Screens for both.
- **Fixed before going live:** other players shown at the wrong place on the bigger map; heroes with four regions from
  mixed kingdoms would have lost the Endless Tower; the explored share dropped for old saves; Cloud Gate's road line.
- **Tests:** bots read only the fight, not the whole view; the suite runs in about a minute in three processes.
- **Checked:** full suite, `WildHuntTest`.

## 2026-12-26 · The Wilds: plains, taiga and Heartwood (tasks 46 to 48, first pass)
- **By:** Claude Code
- Three regions, routes 27 to 35, the Thunder Elk, White Lynx and Rootwyrm with their own patterns. Still hidden; all art
  borrowed. The Endless Tower now opens on Ashwing or on clearing all four regions of any kingdom.
- **Checked:** `WildsTest`: a skilled bot clears all twelve roads with each class; attack-only fails the three later
  bosses. Not checked: these regions on a screen. Not built: class moves of their own, companion commands, tracking,
  calming.

## 2026-12-26 · A bigger continent (step 2)
- **By:** Claude Code
- Places are still written on the old 760 x 285 sketch and spread by `SPREAD` in `core.js` (1.7 across, 1.4 down) to
  1292 x 399. Towns keep their size. Explored ground carries over (`fog-v4`). Scenery is made when first seen and the
  area-map picture is written as pixels, so map start got faster (about 0.55 s to 0.4 s in software rendering).
  A Nine Peaks hero's area map now shows Cloud Gate from the start.
- **Checked:** every town, door and find reachable by flood fill for both kingdoms; emulated phone and desktop. Not on a
  real phone. `tests/play_regression_test.cjs` fails with or without this change (`URLSearchParams is not defined`).

## 2026-12-26 · The Wilds: server side of Mossfall Wood, classes and companion (tasks 43, 44)
- **By:** Claude Code
- `resources/kingdoms/wilds.json` marked `"hidden": true`: Mossfall Wood (routes 24 to 26, Old Mossback with its own
  pattern), Kinship, Seasons, the Great Hunt (the Pale Stag), words and townsfolk, two taught moves a class. Players are
  not offered it; only `/api/character` with `homeland:"wilds"` reaches it.
- `WildArts.java`: wolf, hawk or bear that joins every third strike and grows with the Season; Warden thorns, Hunter weak
  spots, Shaman storm, Beastmaster lunges. No client, art or map for it yet.
- **Checked:** `WildsTest`: all four classes clear the three roads and win the Great Hunt 10/10 playing carefully;
  swinging without dodging stops at Old Mossback and wins 0/10 hunts.

## 2026-12-26 · The world loads in pieces (bigger continent, step 1)
- **By:** Claude Code
- The base ground is painted in 32-tile pieces around the camera (`GroundPieces`) over a small whole-world picture, and
  the fog is half as fine, so a much bigger map fits a phone. It looks the same.
- **Checked:** emulated phone, both kingdoms: map start about 0.77 s to 0.55 s in software rendering; same view before and
  after; desktop area map and the March. Not on a real phone.

## 2026-12-26 · Kingdom words moved into data (task 41, server)
- **By:** Claude Code
- Followers, charms, natal prefix, dish names, townsfolk and their stories, villages, board opponents, move names and the
  visiting master now live in each `resources/kingdoms/*.json` under `words`, checked at load. The server no longer
  chooses between "Nine Peaks or else Cindergard" for them, so a third kingdom cannot fall back to Cindergard's. Teachings
  are keyed by kingdom id. Saves unchanged. The new-hero screen, opening scene, welcome panel, class names and hero art
  now come from a `KINGDOM_UI` entry in each `play/kingdoms/*.js`; the new-hero screen takes any number of homelands. Also fixed: a new Nine Peaks hero's first log line no longer says Cindergard.
- **Checked:** full test run (server); new-hero screen and opening scene in a browser, desktop and emulated phone. Terrain checked first on an emulated iPhone, both kingdoms, no console errors.

## 2026-12-26 · Part 12 terrain art in the game
- **By:** Claude Code (art by Codex, merged from `art/outlined-pixel-hero-test`)
- New road paintings (the March too, now soft paths), new town cobble and flagstone, rounded street edges, quieter scatter.
  Re-encoded at the usual WebP quality, about half the size. Border strips are in the repo but unused: each repeats one
  zigzag, so the soft blend stays.
- **Checked:** full test run; browser shots of a capital gate, a village, Cloud Gate and a road, no console errors. Not
  checked on a phone. No `rework` push.

## Part 12 terrain art · Codex
- Exported 3 roads, 17 biome borders, 2 town surfaces and 12 scatter strips as PNG and lossless WebP. Checked border bands against source pixels and previewed terrain in isolated Phaser with emulated phone layouts.

## 2026-12-26 · Phone screen sweep and three fixes
- **By:** Claude Code
- The welcome panel returned after every trip if closed; "Back" from Adventure tools screens went to the main menu; Nine
  Peaks heroes were offered Cindergard practice duels with Cedric.
- **Checked:** emulated phone, Nine Peaks hero: guild and shared house, Stats, Adventure tools, Build, herb shop; no console
  errors. Full test run. Duel button change not seen in the browser. No `rework` push.

## 2026-12-26 · Saber walk and attack test
- **By:** Codex (branch `art/outlined-pixel-hero-test`)
- Saved alternating walk and saber attack originals. Open `docs/art-packs/references/saber-preview.html` for the isolated loop.
- **Checked:** all eight frames in touch-emulated Edge at 390×844 and 844×390. The raised knee gives the walk a high step.

## 2026-12-26 · Art branch merged, queue tidied
- **By:** Claude Code
- Merged `art/outlined-pixel-hero-test` (style rules, hero reference, first walk draft, "Wayfarer art", opt-in preview) and the
  test chat's queue note. Cleared the ended non-stop build from "In progress".
- **Checked:** full test run and the preview test passed. **Pushed:** `main`; no Render deploy.

## 2026-12-26 · Long-build chat closed
- **By:** Claude Code. Non-stop mode ended at Andrew's pause; both hourly check-ins are off. Live (`rework` 297e9ee): all
  game work above. **Pushed:** `main`.

## 2026-12-26 · Art lists brought up to date
- **By:** Claude Code
- `STYLE.md` is left to ChatGPT's update on its art branch; `PART-14.md` lists pets, squire and disciple
  portraits and puzzle pieces. By file name, at least 45 pictures in Part 12 and all 49 in Part 13 are not in the game.


## 2026-12-26 · Official swordsman reference and opt-in game preview
- **By:** ChatGPT (branch `art/outlined-pixel-hero-test`)
- Saved Andrew's exact confirmed 1024 × 1536 PNG in `docs/art-packs/references/hero-saber-official.png`, with identical runtime copy in `resources/static/play/art/reference/hero-saber-official.png`. `/play/index.html?hero-preview=saber` opts the local Nine Peaks swordsman's standing pose into the new art; the old animations, other classes, and default play are unchanged. Updated style and animation brief reference paths.
- **Checked:** exact PNG Git blob hash matches the download; `node --check` on art.js, `scripts/version_scripts.py` on staged script/index, and `tests/hero_reference_preview_test.cjs` pass (default, opt-in idle/side stance and scale, old attack, other classes/homeland, other player, missing image fallback). Local game server did not become reachable; actual browser and phone view remain unchecked. No Render deploy.
- **Next:** generate or save the missing walk/attack originals; run the real game-size phone comparison in portrait and landscape before any further art.

## 2026-12-26 · One-command art startup
- **By:** ChatGPT (branch `art/outlined-pixel-hero-test`)
- Added the `Wayfarer art` startup command to `AGENTS.md`; queue and animation brief now direct the AI to generate missing sheets itself, save originals, skip existing test sheets, and validate them at phone size before further art.
- **Open:** the selected reference is unconfirmed; local transfer could not reserve a workspace. No reference or sheets uploaded, no game assets edited, no deployment.

## 2026-12-26 · Hero animation test handoff
- **By:** ChatGPT (branch `art/outlined-pixel-hero-test`)
- Saved the exact animation prompt with the full style block in `docs/art-packs/HERO-ANIMATION-TEST.md`; queue records reference and raw-sheet paths plus phone-size testing gate.
- **Open:** confirm and save the selected official reference; receive both original animation sheets, then test in an isolated game-size phone preview. No live art changed or deployment.

## 2026-12-26 · Outlined pixel art direction
- **By:** ChatGPT (branch `art/outlined-pixel-hero-test`)
- Updated `docs/art-packs/STYLE.md`, the copied blocks in Parts 11 and 12, and Part 13's settled direction. Reconciled older decision and queue notes. Retained existing art, formats, palettes and generation/export rules.
- **Checked:** the copied style blocks match exactly; no game or asset changes. The reference-based walk/attack prompt is supplied to Andrew. Phone-size animation validation is pending the returned frames; no deployment.


## 2026-12-26 · Equipment and guild room on phones
- **By:** Claude Code
- Neither screen was in the phone layout: tiny painted page, no real buttons. Both use it now; on a phone Equipment lists
  each piece as a button with the chosen one's details.
- **Checked:** emulated iPhone SE and iPhone 13 sideways with stand-in items (choose, Back). Selling and equipping use the
  same buttons as before. Guild room not opened.

## 2026-12-26 · Co-op on a sideways phone
- **By:** Claude Code
- The lobby, choice and end screens had no buttons (a host could not start). They now sit beside the picture.
- Six fight buttons were cut off at both ends; they share the space now.
- **Checked:** two emulated phones from hosting to the first fight and a knockdown. Later dungeon rooms not walked.

## 2026-12-26 · Phone, tablet and sign-in screen fixes
- **By:** Claude Code
- Every tap on a phone's HTML button also pressed whatever Phaser had drawn under it (`input.windowEvents` off now).
  On a sideways phone, "Close" opened Equipment.
- A reshaped screen stretched the picture (`setGameSize`, not `resize`).
- Upright tablets use the phone layout; sideways hero creation and the opening sit beside the picture; minimap shows the
  country round the hero; Cindergard heroes start in sight of the gate; a lone last button spans the menu.
- **Checked:** emulated iPhone SE, iPhone 13 (both ways) and iPad from sign-up to a fight, `TapThroughTest`, full test run.
  Not checked on a real phone; co-op screens not looked at.

## 2026-12-26 · Slightly lighter first load for Nine Peaks heroes
- **By:** Claude Code
- They no longer wait for eight pictures only Cindergard's capital uses (about 4.0 MB to 3.75 MB in the browser check).
  Cindergard heroes are unchanged: about 3.6 MB, of which buildings are 1.4 MB.

## 2026-12-26 · Class strike rhythms
- **By:** Claude Code
- `RealTime.rhythm`: chain per class (Warrior 3, Mage 2, Cleric 3, Rogue 5), same average per swing, so a steady chain is
  worth the same. Solo fights only; co-op keeps the three-beat look. Charged strikes are unchanged.
- **Checked:** full test run (with the balance bots) passed, `ClassRhythmTest`. Not felt by hand.

## 2026-12-26 · History restored
- **By:** Claude Code
- A 24 December run in a partial (shallow) clone had dropped about 300 lines from `docs/HISTORY.md`. Rebuilt from full git
  history; `update_history.py` now refuses to run on a partial clone (`git fetch --unshallow` first).

## 2026-12-26 · The Academy: Teachers' Court and Party Board
- **By:** Claude Code (second chat)
- Opens when the home region is cleared, under Adventure tools, Pastimes. A visiting master teaches one taught technique from the other
  homeland for coins (`src/Academy.java`). The Party Board lists waiting co-op parties from any kingdom; pinning is by choice,
  kept in memory (no database change), and drops after half an hour (`src/PartyBoard.java`).
- **Checked:** `AcademyTest`, `PartyBoardTest`, `ControllersImportedTest`; two emulated phones learned a technique, pinned a
  party and joined it. Not yet: the walk-in city (needs art), Training Yard, Library, Market.

## 2026-12-26 · Button descriptions on phones
- **By:** Claude Code
- Found while opening all 30 menus on an emulated phone: descriptions were never shown there. `handheld.js` now has a
  "Details" button that lays each description under its button. Everything else fit, upright and sideways.
- **Checked:** Deeds and Village works seen with Details on, upright. Not on a real phone.

## 2026-12-26 · Co-op ultimates wind up
- **By:** Claude Code
- An ultimate in a two-player dungeon shows the same ring and marked ground as a solo fight before it lands.
- **Checked:** `node --check`, co-op tests. Not watched in a two-player browser session.

## 2026-12-26 · Squires and disciples
- **By:** Claude Code
- `Crew`: one follower per gathering craft (200/400/600 coins, level 5), a material each every third won fight, finer at
  10 and 30 trips. First slice of `docs/NEW_AREAS.md` 73; no errands or growth of their own yet.
- **Checked:** `CrewTest`, `PlayScreenCommandsTest`. Screen not seen in a browser.

## 2026-12-26 · Six hidden places
- **By:** Claude Code
- `HiddenPlaces`: three bell-order, lamp and stepping-stone puzzle pairs, checked on the server, 80 coins once each. On the
  world map they are discoveries that open the puzzle; `world.js` puts them on the nearest open ground to each anchor.
- **Checked:** `HiddenPlacesTest` (each solvable, bells exactly one order); on an emulated phone three puzzles solved by
  tapping and all six spots reachable on foot.

## 2026-12-26 · Dog or cat follows you
- **By:** Claude Code
- `Pets` (150 coins once each, free to swap, no combat effect), menu in Adventure tools, `petFollower` in `art.js` for the
  world map and town scenes. Art is a stand-in: one still pose each, hand-cut from `life-dog`/`life-cat`.
- **Checked:** `PetsTest`; both seen following on an emulated phone (pet switched on in the browser, not bought there).

## 2026-12-26 · Server starts about three times faster
- **By:** Claude Code
- Render's logs showed 61-65 s from process start to ready, on a free plan that sleeps when idle. The Docker image now
  unpacks the jar, records its classes at build time (`app.jsa`) and runs with `-XX:TieredStopAtLevel=1 -XX:+UseSerialGC`.
- **Checked:** in a container limited to 0.15 CPU: 57 s before, 16 s after. Register, sign-in, new hero and load worked
  against H2 and Postgres. Live (Render logs): 65 s before, 22 s after.

## 2026-12-26 · Townsfolk stories
- **By:** Claude Code
- Each of the six townsfolk tells a two-part story at two and four hearts (`Bonds`), and the kitchen screen can replay
  everything they have said. First part of `docs/NEW_AREAS.md` 68; nothing changes in the town yet.
- **Checked:** `BondTalesTest`, `BondsTest`. Not seen in a browser.

## 2026-12-26 · Bigger bags, sell plain gear
- **By:** Claude Code
- `src/Bags.java`: bag sizes 30/40/50 (400 and 1500 coins), kept in `claimed`, so no save format change. Nothing carried is
  dropped. The equipment screen also sells every unprotected, unequipped common piece after a confirm.
- **Checked:** `BagsTest`; full run in the test chat. The two buttons not tried in a browser.

## 2026-12-26 · Watchfires, a town board game
- **By:** Claude Code
- An original 5×5 game (`src/Watchfires.java`, `docs/NEW_AREAS.md` 75): a new fire takes a rival one beside it that has two or
  more of yours next to it. The opponent always opens. Three opponents per homeland, 30/60/120 coins once each.
- **Measured:** a two-move-lookahead bot wins 200, 176 and 119 of 200 against them.
- **Checked:** `WatchfiresTest`; a game played on an emulated phone.

## 2026-12-26 · Actions that were only on the old page
- **By:** Claude Code
- Added to the game screen: ability training (Build), campaign catch-up XP (Journal), Rescue/Scout at a story waystation,
  selling five materials (gathering screen). `PlayScreenCommandsTest` keeps them there. Bulk selling is still classic only.
- **Checked:** ability training tried on an emulated phone; the other three not seen in a browser.

## 2026-12-26 · Fewer keyboard instructions on phones
- **By:** Claude Code
- The co-op task line, fishing hint, escort defeat tip and journal reward note now speak of taps on a touch screen.
- **Checked:** `node --check`, script versions test. Not seen in a browser.

## 2026-12-26 · Endless Tower in the game screen, with a boon
- **By:** Claude Code
- The Tower had no button outside the old classic page. It is now under Adventure tools once all four regions are cleared.
- Each floor is entered with one boon: Keen edge (foe health -12%) or Stout heart (foe damage -12%) (`Circuit`).
- **Checked:** `TowerTwistTest`; an emulated phone entered floor 1 and started a fight. Also: the first move tip on touch no
  longer says WASD.

## 2026-12-26 · Ultimate wind-up and marked zone
- **By:** Claude Code
- Solo fights: an ultimate shows a closing ring on the hero and a marked patch under the foe, then the move. The command is
  sent at once, so timing and damage are unchanged.
- **Checked:** the mark seen in a browser. Not seen with a real high-level hero; co-op has no wind-up.

## 2026-12-25 · Nine Peaks arts in co-op
- **By:** Claude Code
- Co-op buttons show the art and move names; a class art adds its tier's follow-up hits. Tier helpers (floating sword,
  bell, array), delay and smoke are still solo only.
- **Checked:** co-op tests here, full run in the test chat.

## 2026-12-25 · No keyboard hints on phones; Heaven's Ladder panel seen
- **By:** Claude Code
- Town screens on touch no longer say "J to hide tracker" or "Shift Run". The Heaven's Ladder panel reads well on an
  emulated iPhone, open and closed.

## 2026-12-25 · Balance check: high art tiers
- **By:** Claude Code
- Real-time bot, all four classes, Nine Peaks routes 12-23, with a normal and a maxed class art: 12-13 runs each, 0-1 deaths.
  No class stands out. No code changed.
- The bot reaches the top tier (Supreme, 60 uses) within one walk of the roads.

## 2026-12-25 · Cindergard class abilities in co-op
- **By:** Claude Code
- Oath (strike bonus, and a heal when kept; Faith stays solo only), embers, sanctity and marks work in two-player dungeons,
  per player (`Member.art` in `CoopDungeon`). Perfect-dodge light is solo only. Counters show by the name tag and in the phone status card.
- **Checked:** co-op tests here, full run in the test chat. Not played by hand.

## 2026-12-25 · Faster load: animals arrive after the world
- **By:** Claude Code
- Villager and animal strips are no longer loaded before the map is shown. Throttled returning-player test: 4.4 MB to 3.1 MB
  before the world, about 5.1 s to 4.5 s. All of them still appear.
- **Checked:** both homelands in an emulated phone. On `main`, not yet on `rework`.

## 2026-12-25 · Phone screens in two-player dungeons
- **By:** Claude Code
- The status card showed the solo hero's health and quest in co-op; it now shows the party fight. Six co-op buttons now swipe
  in one row instead of covering the move pad.
- **Checked:** two emulated iPhones in one dungeon. On `main`, not yet on `rework`.

## 2026-12-25 · Phone screens rebuilt
- **By:** Claude Code
- Canvas writing was a few pixels tall on phones. Status (health, resource, XP, foe, goal) is now an HTML card in
  `handheld.js`; the canvas HUD, pinned text and canvas pad are hidden behind it. Sideways phones get the same buttons over
  the picture. The opening, ending and world map have phone layouts. A menu opened mid-fight no longer lands in the technique row.
- **Checked:** emulated iPhone 13 (upright and sideways) and SE, both homelands. Not on a real phone.

## 2026-12-25 · Phone sign-in: the keyboard stays
- **By:** Claude Code
- Cause: the keyboard shrinks the window, which rebuilt the sign-in form and could switch the phone layout. While a text box is
  focused the layout is now held, and the visible box stays linked to the real field.
- **Checked:** reproduced and fixed on emulated iPhone 13 and SE. Not on a real phone.

## 2026-12-25 · Co-op rewards dodging
- **By:** Claude Code
- Contracts for level 16+ strike 2.1x as hard (story roads and beginner contracts unchanged). Weapon fittings count in co-op at a
  lighter 1.05. A bot pair dodging half the time wins 16 of 16; mashers win 5 of 16 (10 of 16 or more before).
- **Checked:** by the test-runner chat; not played by hand. Roads walked twice now also count in the Deeds book.

## 2026-12-25 · Tower floors that change
- **By:** Claude Code
- Endless Tower floors 2+ carry one of the three Second Circuit twists, named when you enter (`docs/NEW_AREAS.md` 52, first part; no boon choice yet).
- **Checked:** full suite, new `TowerTwistTest` (four floors, every class). On `main`, not yet on `rework`.

## 2026-12-25 · Journal points to the new things
- **By:** Claude Code
- Journal horizons: a nearly earned named treasure, else a cleared road not yet walked twice; each opens its screen.
- Fix: phone menu buttons grow to fit long labels.
- **Checked:** emulated phone, Nine Peaks hero. On `main`, not yet on `rework`.

## 2026-12-25 · Named treasures
- **By:** Claude Code
- **Named treasures** (`docs/NEW_AREAS.md` 53): command `wear`, screen under Adventure tools, progress counted from foe families and Second Circuit roads.
- **Checked:** full suite, new `RelicsTest`, screen on an emulated phone. Wearing one in real play not tried. On `main`, not yet on `rework`.

## 2026-12-25 · Second Circuit
- **By:** Claude Code
- **Second Circuit** (`docs/NEW_AREAS.md` 51): command `circuit`, screen under Adventure tools, one fixed twist per road.
- **Checked:** full suite, new `CircuitTest` (locked until cleared, each twist winnable, pays once; careful bot 48/48 on Cindergard roads at road level). A careful bot also wins 48/48 on the Nine Peaks roads. Nothing was walked by hand. On `main`, not yet on `rework`.

## 2026-12-25 · Disciples gather near Cloud Gate
- **By:** Claude Code
- Disciples see the three gathering spots near the Peaks; Cindergard heroes see them where they were.
- **Checked:** browser, new disciple: spots placed and walkable from Cloud Gate. The site names and pictures are the shared ones. On `main`, not yet on `rework`.

## 2026-12-25 · Gathering and crafting open for disciples
- **By:** Claude Code
- Fix: gathering sites, tool upgrades and forge recipes (not boss trophies) also open along the matching Nine Peaks road for disciples. They were closed to a hero who stayed in the Peaks.
- **Checked:** full suite, new `PeaksProfessionsTest`, and a browser check: a new disciple gathered timber. The walk to the sites was not tried. On `main`, not yet on `rework`.

## 2026-12-25 · Nine Peaks words for Nine Peaks heroes
- **By:** Claude Code
- Forge title and journal text follow the homeland. On `main`, not yet on `rework`.

## 2026-12-25 · Path and help readable on a phone
- **By:** Claude Code
- Phones (upright or sideways): the path/cultivation screen and help are plain menu screens; desktop keeps the drawn ones.
- **Checked:** emulated iPhone, Nine Peaks hero. Both kingdoms looked at. On `main`, not yet on `rework`.

## 2026-12-25 · Sideways phone: the strike cue shows
- **By:** Claude Code
- Fixes a bug from the same day: the landscape menu sheet covered the timed strike.
- **Checked:** emulated sideways iPhone. On `main`, not yet on `rework`.

## 2026-12-25 · Village works
- **By:** Claude Code
- Three works per village, funded with timber, ore, fish and coins (Adventure tools > Village works). XP on each; +1 gathered material per rebuilt village, up to two. New deed.
- **Checked:** full suite. The screen not looked at in a browser; villages do not change in looks. On `main`, not yet on `rework`.

## 2026-12-25 · Foe family on the health bar
- **By:** Claude Code
- Family tag in the fight HUD title. On `main`, not yet on `rework`.

## 2026-12-25 · Foe families and weapon fittings
- **By:** Claude Code
- Families by foe name (src/Families.java); matching fitting gives +12% strikes and faster guard break. The foe's tag shows its family, starred when you suit it. Fitting picked in Settings.
- **Checked:** full suite. The tag not looked at in a browser. On `main`, not yet on `rework`.

## 2026-12-25 · Outgrown foes teach less
- **By:** Claude Code
- XP from a foe drops 15% per level past a three-level gap (floor 25%). Coins unchanged. Punching up pays as before.
- **Checked:** full suite, bot playthroughs included (one reward test's expected values updated). On `main`, not yet on `rework`.

## 2026-12-25 · Readable menus on a sideways phone
- **By:** Claude Code
- Landscape phones: menus open as a thumb-sized sheet (they were about 6px text).
- **Checked:** emulated iPhone, sideways and upright. Not on a real phone. On `main`, not yet on `rework`.

## 2026-12-25 · Treasure maps
- **By:** Claude Code
- A map every 19th win (none held): 20 possible spots among the world-map sights; dig for coins and materials. New deed.
- **Checked:** full suite; world map loads with no errors. The digging itself not tried in a browser. On `main`, not yet on `rework`.

## 2026-12-25 · Trades teach too
- **By:** Claude Code
- Hero XP for gathering (4 to 16), the first cooking of each dish (20) and crafted gear (8+).
- **Checked:** full suite (one test fixed and rerun alone). On `main`, not yet on `rework`.

## 2026-12-25 · Crafting, a Deeds book and new dishes
- **By:** Claude Code
- Crafting: timed strike at the forge (Fine +1, Masterwork +2 from Artisan), maker ranks. Deeds book (14 records, no rewards). Two dishes discovered by holding their ingredients.
- **Checked:** full suite (one wrong test removed, rerun alone); Deeds and forge screens in a browser. The strike timing not tried by hand. On `main`, not yet on `rework`.

## 2026-12-25 · Cindergard class abilities
- **By:** Claude Code
- Cindergard's four classes each have their own passive mechanic (src/CinderArts.java); the Knight's oath is picked in Settings.
- **Checked:** full suite. Not yet looked at in a browser. On `main`, not yet on `rework`.

## 2026-12-25 · What's worth doing
- **By:** Claude Code
- Journal: "Horizons" (client only) reads your hero and offers four directions; the picked one drives the tracker and Guide me.
- **Checked:** in a browser for both kingdoms. Guiding across towns not walked through.

## 2026-12-25 · Parry, break and finisher (combat stage 1); the sandbox plan
- **By:** Claude Code
- A well-timed strike after a short rest parries a quick blow. Each foe has a break bar; when it fills, the foe drops and the
  next strike is a finisher. Charged gathering can be interrupted. Ordinary foes also break from plain strikes; elites and
  bosses only from reading them. Heavy blows show a diamond, gathering power a blue hexagon. Settings, "Fights", switches
  back to the old fights.
- Mashing no longer wins the Heart Demon trial too often (3 of 12, was 6 in the draft). Co-op fights are unchanged.
- Planned from Andrew's notes: `docs/NEW_AREAS.md` section 13, end of `docs/COMBAT.md`, `docs/art-packs/PART-13.md`.
- Fight and road scenes are places now: a soft-edged path, trees or rocks behind, plants in front, the fight centred.
- Prompts teach parry, dodge, interrupt and finisher at the moment they matter, then stop.
- Walking breaks into a jog. Hearthglen is now Emberwick, the Whispering Woods area The King's Forest (ids unchanged).
- **Checked:** full suite; fight screen in a browser for both kingdoms. Phone and real-speed feel not checked.
- Live: pushed to `main` and `rework` with Andrew's OK.

## 2026-12-25 · Heaven's Ladder; plans for combat, long play and things to do
- **By:** Claude Code
- A training-yard champion of level 40 now climbs Heaven's Ladder: one rank per win, each foe stronger, a conclave match
  every fifth, best rank on the Stats screen. A careful bot stops between ranks 27 and 34.
- Written, not built: a new combat system (`docs/COMBAT.md`), long play and non-combat content (`docs/NEW_AREAS.md` 11, 12).
- **Checked:** full suite with `HeavensLadderTest`. The yard panel was not looked at in a browser.

## 2026-12-25 · Side stories and caves can all be finished
- **By:** Claude Code
- New `SideContentTest`: all 21 side stories are played on their roads and handed in, and all four hidden caves are won at
  their own level with no gear, by every class. Nothing was broken; no game code changed.

## 2026-12-25 · Bot play-test of all twelve Nine Peaks routes
- **By:** Claude Code
- New `NinePeaksRoadsTest`: a bot that dodges 80% of blows clears every route first try with all four classes, no deaths.
  A bot that only strikes stalls by route 15 with all four, after many deaths. No numbers changed. It may be easy for a
  careful player; that needs a person to judge.

## 2026-12-25 · Nine Peaks named moves and ultimates
- **By:** Claude Code
- Existing techniques carry the designed Nine Peaks names (ids and saves unchanged), including the four ultimates, which
  keep their painted art. New effects: Heavenly Tribulation sets off every talisman, Spirit Ward stops one blow, Severing
  Cut bleeds, Venom Blossom bursts after three blows, Flowing River Cut shows three slashes. Left out: the ultimate's
  charge-up and marked zone.
- **Checked:** full suite with `PeaksMovesTest`; the ultimates drawn in a browser fight without errors.

## 2026-12-25 · Class arts for the Monk, Taoist and Assassin
- **By:** Claude Code
- Nine Peaks: each class's first strike technique (Iron Palm, Thunder Talisman, Shadow Step) now changes at 2, 4, 6, 8 and 10
  stars, with its own names and effects (`src/ArtTiers.java`). The design's bell stance and held storm are automatic instead,
  to keep the controls unchanged. Co-op fights do not have these effects yet.
- **Checked:** full suite with `ArtTiersTest`; Monk and Taoist fights in a browser. No balance sim for the higher tiers:
  the numbers are a first guess.

## 2026-12-25 · Swordsman's class art: Cloud-Cutting Sword
- **By:** Claude Code
- A Nine Peaks Warrior's first technique now grows with use: Rising Crescent, a second arc (2 stars), a piercing line (4),
  a floating sword that strikes with the foe's next three blows (6), a ring of three blades blocking once a fight (8),
  blades that fly back at the foe (10). The name on the button follows the tier. Saves keep their stars; the evolved form
  still arrives at 5 stars and counts as the same art. Co-op fights do not have the tier effects yet.
- **Checked:** full suite with the new `ArtTiersTest`; blades drawn in a browser fight. No balance sim for the top tiers.

## 2026-12-25 · Taoist Seals
- **By:** Claude Code
- Nine Peaks Taoist: a technique that hurts the foe leaves a talisman (up to three). They go off when the foe attacks, after
  3 s, or early with your next strike, for a quarter of the technique's damage, more when several go together. Talismans
  show above the foe. Plain strike-and-dodge play is unchanged.
- **Checked:** full suite with the new `SealTest`; a Taoist fight in a browser. No separate balance sim.

## 2026-12-25 · Handheld mode: sign-in, hero creation and full screens
- **By:** Claude Code
- Upright phone: sign-in and the three hero-creation steps use the large buttons, with real text boxes. Fixed: the Path
  screen and help were cut off by the controls.
- **Checked:** full suite; in an emulated iPhone, a new account through to the opening scene, and the Path screen.

## 2026-12-25 · Handheld mode on upright phones, faster map start
- **By:** Claude Code
- Upright phone: game on top, real buttons below (`play/handheld.js`): move pad, A, strike, dodge, charge, techniques, menus
  and dialog, plus Menu, Map and Journal. The walking map is drawn 1.6 times closer. Sideways and computers are unchanged.
- Map start: the code-drawn ground that painted tiles cover is now a flat colour. Building the map went from about 1.3 s
  to 0.6 s in the software browser; the picture is the same.
- Fixed: a road's hazard rule was hidden under the health frame.
- **Checked:** full suite; in an emulated iPhone, map, welcome, menu, road, defeat and a fight, and a fight held sideways.
  **Not checked:** a real phone, village and dungeon screens in handheld.

## 2026-12-25 · Towns were showing at half brightness
- **By:** Claude Code
- The exploration fog covered towns until you walked them. Towns now start clear, and the fog elsewhere is a little lighter.
  Night and the screen-edge shading are softer, and Nine Peaks paving is warmer.
- **Checked:** full suite; Cloud Gate with a new hero in a browser. Not checked on a real phone.

## 2026-12-25 · Green theme
- **By:** Claude Code
- Menus, dialogs, header, title and tab icon moved from Cindergard orange to muted pine on a dark base with soft white
  text. Painted art, health bars and danger colours are unchanged. Story text on the parchment is now dark ink.
- **Checked:** full suite; title, opening, town panel and settings in a browser. Not checked on a real phone.

## 2026-12-25 · Fixed the queued snags, first load-time step, plans
- **By:** Claude Code
- Co-op and other players on the map are drawn as their own kingdom; a scaled-down partner keeps their technique names.
- Leaving or finishing co-op returns to the walk-in map, not the old town screen.
- Paving: no more grid lines, and uneven edges instead of ruled ones. The Eel Weir uses the timber dock, not a Nine Peaks
  boathouse. The low-health pulse is stronger.
- The rejected fight press is a swing sent a moment early; the game already handles it, so nothing changed.
- Entering the game is about 1 s faster on a first visit in a throttled browser. Return visits are unchanged.
- Plans written: the continent (`docs/KINGDOM_MAP.md`) and the road to the third kingdom (`docs/NEW_AREAS.md`).
- **Checked:** full suite; in a browser, both towns, a solo fight in each kingdom and a two-player co-op with mixed kingdoms.
  **Not checked:** a real phone, the live site, the weir and pulse on screen.

## 2026-12-25 · Combined the planning-chat notes
- **By:** Claude Code
- Merged `claude/wayfarer-planning-chat-save`: two lasting choices, its log entry, two open decisions and the leftover ideas.
- Already built, so left out: class-specific weapon names (`Equipment.weaponName`), co-op combos between classes
  (`DuoCombos`) and a pair bond (the milestones that unlock Rally).
- **Checked:** those three in the code; notes only, so no tests ran.

## 2026-12-25 · Faster server replies, and two bugs from the list
- **By:** Claude Code
- A solo command now makes 3 database queries instead of 9 (4 when the leaderboard changes). The database is remote, so this cuts
  the lag on every strike, purchase and quest step. Loading a hero takes 2 instead of 4.
- Fixed: duels (Vigil, Heart Demon, rivals) no longer show road signs; co-op help on phones names the on-screen buttons.
- Measured, no change needed: the first load is 1.2 MB, and off-screen map art is already hidden.
- **Checked:** full suite; the Vigil in a browser (title right, signs gone), before a last one-line change that also hides its campfire. Not measured on the live site or a real phone, and
  the co-op help text was not opened on a phone.

## 2026-12-24 · Stats screen: time played and fight records
- **By:** Claude Code
- Menu > Stats, per hero: time played, foes, falls, fights, streaks, bosses, damage, dodges, techniques, coins, loot and more.
  Time counts only while the tab shows and was touched in the last two minutes, measured on the server clock.
- Kept as `stat:` flags in the save (`src/HeroStats.java`), so no database change. Foes and falls are all time; the rest
  start now.
- **Checked:** full suite with the new `HeroStatsTest`; the screen and the clock in a browser with a Cindergard hero and a
  Nine Peaks hero (phone emulation), no console errors. Not checked on a real phone.

## 2026-12-24 · The capital and Cloud Gate rebuilt as real towns
- **By:** Claude Code
- New `town-plans.js`: painted walls, towers and gates, streets with buildings in rows, a market square, a smithy yard, a training
  yard, gardens, people at work, patrols and strolling townsfolk. It uses painted art that was made but never used. The capital was
  a plaza with nine buildings. Its code-drawn gate is now only in the opening scene, as a fallback.
- All towns: heroes walk behind buildings, which fade when they cover you; benches and lanterns no longer sit on roofs; suburbs no
  longer cover a town or its entrance. "Guide me" leads to the right door. Purple shadows removed from 11 pictures.
- **Checked:** walked to every door, person and waystone in all 11 towns, and through every gate of the two new ones, with heroes of
  both kingdoms; entered and left the keep; opened the mountain roads at phone size; no console errors. Full suite passed (214).
- **Not checked:** speed on a real phone or computer. Some undiscovered map finds may have moved, because town sizes changed.
- **Pushed:** the work branch, `main` and `rework`.

## 2026-12-23 · Saved an earlier planning chat before deletion
- **By:** Claude Code
- The chat was a long planning session: a build-order roadmap, the Cindergard naming and rank lines, the grind-and-story rule,
  and hosting questions. Nearly all of it is already built or noted. Checked against the code: bulk selling with rare select and
  scroll kept, level-ups that heal only the gain, no item level cap below 100, sub-areas, four character slots, 6-character
  party codes, rival fights, NPC quests, the Endless Tower, and the three gathering areas under the chat's names.
- Added only what the notes lacked: two open decisions and a "may be done" item to `QUEUE.md`, and two lasting choices to
  `DECISIONS.md`. Left out the chat's sub-area and rank names, which the game already replaced with its own.
- **Checked:** notes only; no game files changed and no tests ran.
- **Pushed:** `claude/wayfarer-planning-chat-save` only.

## 2026-12-23 · Browser-check fixes sent live
- **By:** Claude Code
- Andrew approved it. Fast-forwarded `main` and `rework` to `claude/dazzling-tesla-t7iiwr` after the full test suite passed on
  the final code. The live site itself was not opened from the cloud session.

## 2026-12-23 · Repo notes organized
- **By:** Claude Code
- Andrew approved the list. Merged the capital blueprint into `docs/KINGDOM_MAP.md`, without its technical frame and build order
  (written for the old separate city map). Deleted 12 finished art prompt files: `ART_ASSETS` and packs G, H, I and Parts 2 to 9.
- Before deleting, checked every image name against the game: all of G to I and Parts 2 to 9 are in. The first packs had 16 unmade
  names; the 6 with no replacement are in `PART-12.md` section H, and the audio wish list is in `docs/MASTER_PLAN.md`.
- Added today's testing tips to `docs/BROWSER_CHECKS.md`.
- **Checked:** links, and that only notes changed. **Pushed:** `claude/dazzling-tesla-t7iiwr` only.

## 2026-12-23 · Browser checks of the untested screens, and the faults they showed
- **By:** Claude Code
- Combined the notes from `claude/amazing-cannon-q0p743` and `claude/keen-edison-zck6zy` on `claude/dazzling-tesla-t7iiwr`.
- **Fixed:** the Vigil foe was drawn as a bandit (now the mirror figure); the boss bar covered the hero's bars; labels on the
  Path screen overlapped their buttons; "Save loadout" was refused because every technique started selected; the ? and
  full-screen buttons covered the last fight slots (hidden in fights); phone controls covered the technique bar (now at the
  screen edges); the CHARGE button showed in co-op, where it does nothing; the co-op log covered the technique bar; some
  techniques had no icon; character creation used "Mage" where the kingdom says "Taoist".
- **Checked in a browser:** 3-step creation, Path, Build and loadout, the rites, the Vigil and Heart Demon fights won with a
  charged strike and a broken Spirit Shield, the touch charge button, co-op Flow pips, natal weapon stages 1 and 2, every
  technique kind, all four ultimates, and the technique poses of all eight heroes. Both kingdoms, desktop and phone size. The
  `kd` placeholder boxes did not appear: the sheet loaded each time. `RitesSim` was rerun: plain play still wins 100%.
- **Not checked:** real phones, speed, and natal stage 3. High-level heroes were made by editing throwaway local saves.
- **Tests:** full suite passed (214). Two small client edits (co-op log, CHARGE button) came during that run; the script and
  cache tests were rerun after them.
- **Pushed:** `claude/dazzling-tesla-t7iiwr` only. Not live.

## 2026-12-23 · Pushing no longer needs an OK
- **By:** Claude Code. Andrew approved it: tested work is pushed without asking, live included, unless it could seriously break things.
- Rules only, no game change.
- **Pushed:** `claude/amazing-cannon-q0p743`.

## 2026-12-23 · Saved the combat-rework chat before deletion
- **By:** Claude Code
- Compared the chat with the notes; nearly all was already imported. Added three dropped attempts and Andrew's working
  preferences to `DECISIONS.md`. No requests were added to `QUEUE.md`: every open one is already there.
- **Checked:** notes only; no game files changed.
- **Pushed:** `claude/amazing-cannon-q0p743` only.

## 2026-12-23 · Saved the 2026-12-21 checklist chat
- **By:** Claude Code
- Everything that chat built is already on `claude/amazing-cannon-q0p743` (branch `claude/keen-edison-zck6zy` is fully inside it
  and inside `main`) and is described in `docs/OLD_LOG.md`: charged strike, boss Spirit Shield, the Vigil, technique evolutions,
  teachers and the four-slot loadout, co-op Flow, 3-step character creation, the Rites of Blessing and Valour, the loading
  pass (caching, gzip, loading screen), and wiring of Parts 10 A to H.
- Added only the open requests, decisions and failed attempts that the notes lacked, to `QUEUE.md` and `DECISIONS.md`.
- **Checked:** compared with the newest notes and code. Already fixed there: `blob:` in the CSP, versioned script and art
  caching, ground lattice and borders (Part 11), shore cells and painted Flow pips; the old `OPUS_HANDOFF_2.md` is gone.
  Notes only; no game code changed and no tests ran.
- **Pushed:** `claude/keen-edison-zck6zy` only.

## 2026-12-23 · Notes matched to the brain's standards
- **By:** Claude Code
- Renamed the combat and cultivation docs, split `DESIGN_REVIEW.md` between `docs/MASTER_PLAN.md` and `DECISIONS.md`, trimmed
  the old art wish list, and updated what is built in the design docs. Queued the unbuilt class mechanics.
- Deleted `tools/wayfarer-test-scripts.tar.gz` after saving what was useful in `docs/BROWSER_CHECKS.md`.
- **Checked:** links, and that no game file changed. Ran the saved helper against a local server in both kingdoms and at phone
  size, with no console errors. The Java tests were not rerun.
- **Pushed:** `claude/amazing-cannon-q0p743` only.

## 2026-12-23 · Imported the previous chat's handoff
- **By:** Claude Code
- Added what the notes were missing: the 2026-12-22 entry below, known problems and open requests in `QUEUE.md`, and combat
  choices in `DECISIONS.md`. Commits and the main combat numbers were checked against the repo; the known problems were not reproduced.

## 2026-12-23 · Notes cleanup
- **By:** Claude Code
- Removed or merged the old handoff, roadmap, checkpoint and plan files. Open work is in `QUEUE.md`, unbuilt ideas are in
  `docs/MASTER_PLAN.md`, shared rules are in `AGENTS.md`, and older session notes are in `docs/OLD_LOG.md`.
- Rewrote `README.md` and fixed links. The removed files are still in Git history.
- **Checked:** the full test suite passed before the cleanup (214 tests). Notes only; the game was not played.
- **Pushed:** `claude/amazing-cannon-q0p743` only.

## 2026-12-23 · Standard project files
- **By:** Claude Code
- Added `AGENTS.md`, `QUEUE.md`, `LOG.md` and `DECISIONS.md`. Moved open work and decisions out of `docs/MASTER_PLAN.md`.
- **Checked:** open items compared with the latest handoff notes and commits. Docs only; the game was not run.
- **Pushed:** `claude/amazing-cannon-q0p743`, `main` and `rework`.

## 2026-12-22 · Combat rework, big towns and town life
- **By:** Claude Code (entry added 2026-12-23 from its handoff; details in `docs/OLD_LOG.md`)
- **Art and loading:** Part 11 art, soft painted roads, blended biomes, script caching and a faster first screen (8.6 s to
  5.8 s locally).
- **Town life:** cooking, hands-on gathering and townsfolk bonds.
- **Towns:** a city-sized capital, village outskirts, painted paving and survey sites.
- **Combat:** strikes reach from any distance, three-hit chains with a finisher, quick and heavy enemy attacks, stagger,
  two-hit enemy combos, ranged foes, directional dodge, buffered techniques and danger cues. Co-op got the client-side parts.
- **Checked, as reported:** the full suite passed at `94b09a9`; bots cleared every area with all four classes in both
  kingdoms; screenshots in a slow cloud browser, including one phone-sized fight.
- **Not checked:** timing at real speed, a real ranged enemy, stagger in a browser, real phones, Render.
