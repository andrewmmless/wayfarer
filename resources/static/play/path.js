// Names for how well a manual is known. The Path page itself is SCREENS.path in menus.js.
// Part of the 2D client: plain scripts loaded in order by index.html, sharing globals.
const Cultivation_USES=4;
/** Mastery rank from stars: Novice, Proficient, Expert, Master, Grandmaster, Transcendent. Divine is reserved for later. */
function Cultivation_RANK(st){return ['Novice','Novice','Proficient','Proficient','Expert','Expert','Master','Master','Grandmaster','Grandmaster','Transcendent'][Math.max(0,Math.min(10,st))];}
