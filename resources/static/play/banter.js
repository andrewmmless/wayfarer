// What foes who can talk say in a fight: one line as it starts (not every time) and one when they are half beaten. Beasts never speak.
// Each entry: names it fits, opening lines, half-beaten lines. The first match wins, so named foes come before their kind.
const BANTER=[
  [/^Black Wind Bandit King$/,['"You walked all this way to be robbed?"'],['"The wind changes. It always changes!"']],
  [/^Admiral Mok/,['"My river. My toll. Your head will do."'],['"All hands! ...Where are my hands?"']],
  [/^The Fallen Abbot$/,['"I swept these steps for forty years. Then I looked up."'],['"Do not pity me. Strike properly."']],
  [/^The Ashen Moon Envoy$/,['"The moon sends its regrets."'],['"You were not in the reading."']],
  [/^The Ashen Moon Sovereign$/,['"Kneel, or be remembered as ash."'],['"So. There is still one worth the trouble."']],
  [/^Orc Chieftain$/,['"Little torch in my big dark."'],['"Good! GOOD! Again!"']],
  [/^Shaft Overseer$/,['"Nobody clocks out."'],['"Behind schedule. Behind schedule!"']],
  [/^Drowned Castellan$/,['"State your business with the drowned."'],['"The gate holds. The gate... held."']],
  [/^Lich Acolyte$/,['"I died studying. You will do it faster."'],['"That was my good hand."']],
  [/^Snare Captain Vole$/,['"Mind the grass. Too late."'],['"Traps don\'t bleed. I should have stayed a trap."']],
  [/^Raider Chief Orsk$/,['"Fast horse, slow you."'],['"Ha! The grass likes you."']],
  [/^Drumcaller Sessa$/,['"Hear that? It is your heart, a beat late."'],['"You broke my rhythm. Nobody breaks my rhythm."']],
  [/^Snare Warden Ulf$/,['"Everything out here has a price tag. You too."'],['"Cold hands. Only cold hands."']],
  [/^Garrick of the Iron Snare$/,['"I have a wall at home with a gap on it."'],['"The lynx was easier."']],
  [/Bandit|Black Wind/,['"Purse first. Then we talk."','"Wrong road, friend."','"Look, boots! In my size!"','"Nothing personal. The boots are personal."'],['"Nobody said you could fight!"','"Can we go back to the talking?"','"I have a cousin in farming..."']],
  [/Pirate/,['"River tax!"','"You look like you float."','"Finders keepers. I found you."'],['"I should have stayed on the boat!"','"Who taught you that?"']],
  [/Rogue Disciple/,['"The sect threw me out. Their loss. Yours too."','"I know that stance. It has a hole in it."'],['"That is not in the manual!"','"Elder Brother never hit this hard."']],
  [/Corrupted Monk/,['"I keep one vow. Guess which."','"Breathe in. Last one."'],['"Pain is a teacher. Quiet, teacher!"']],
  [/Assassin/,['"You were not meant to see me."','"Paid in advance. Sorry."'],['"They should have paid more."']],
  [/Ashen Moon|Dark Cultist/,['"The moon is hungry tonight."','"Hold still. It is an honour."','"We have a robe in your size."'],['"The omens said you would trip!"','"Moon? Moon, are you watching?"']],
  [/Goblin/,['"Shiny! Shiny has legs!"','"You big. Big is slow."'],['"Goblin was joking!"','"Take it back! Take all of it back!"']],
  [/Orc Grunt/,['"Chief said hit things. You are a thing."','"Small. Loud. Lunch."'],['"Thing hits back. Chief did not say."']],
  [/Skeleton Knight|Shadow Knight/,['"I still have an oath. I forget to whom."','"Draw. It is only polite."'],['"Ah. I remember this part."']],
  [/Poacher|Trapper/,['"You\'ve scared off a month\'s pay."','"Stand still. It\'s kinder."'],['"You\'re worth less than the pelts!"','"I only set the traps!"']],
  [/Raider/,['"Race you to the horizon. You start lying down."','"The plains take what is slow."'],['"My horse saw that. I will never hear the end of it."','"All right. You\'re not slow."']],
];
const Banter={
  last:'',
  /** A line for this foe at this moment ('open' or 'half'), or '' for those who do not talk. Never the same line twice running. */
  line(name,when){const e=BANTER.find(b=>b[0].test(name||''));if(!e)return'';const all=when==='half'?e[2]:e[1],pool=all.length>1?all.filter(l=>l!==this.last):all;return this.last=pool[Math.floor(Math.random()*pool.length)];},
};
