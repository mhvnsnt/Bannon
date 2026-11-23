// VERBATIM EXTRACT from BANNON_v150.live.html (live host snapshot, see live_build_census.json)
// script block 154 of 274, 3518 chars, sha256 1db8ae72a8b155e7…
// DO NOT EDIT the body below; the harness loads it as-is.

window.BANNON_TRAINING_MINIGAMES = (function(){
  const MINIGAMES = [
    { id: 'sparring', name: 'Sparring', desc: 'Fight a partner to build Technique.' },
    { id: 'weightlifting', name: 'Weightlifting', desc: 'Spam the action button to lift and build Strength.' },
    { id: 'cardio', name: 'Cardio Sprints', desc: 'Run ropes back and forth to build Stamina.' },
    { id: 'heavybag', name: 'Heavy Bag', desc: 'Strike the bag to build Striking power.' }
  ];

  let activeMinigame = null;
  let score = 0;

  function start(id, playerFighter) {
    activeMinigame = id;
    score = 0;
    if (window.addEvent) window.addEvent(`Started Training: ${id.toUpperCase()}`, 'training');
    
    if (id === 'weightlifting') {
      // Spawn barbell prop in front of player
      if (window.BANNON_FULL_PROPS) window.BANNON_FULL_PROPS.spawnProp('dumbbell', playerFighter.x, playerFighter.z + 2);
    } else if (id === 'heavybag') {
      // Spawn heavy bag (cylinder)
      if (typeof THREE !== 'undefined' && typeof arenaGroup !== 'undefined' && arenaGroup) {
         const bag = new THREE.Mesh(new THREE.CylinderGeometry(0.3, 0.3, 1.5), new THREE.MeshStandardMaterial({color: 0x882222}));
         bag.position.set(playerFighter.x, 0.75, playerFighter.z + 2);
         arenaGroup.add(bag);
      }
    }
  }

  function registerRep() {
    if (!activeMinigame) return;
    score++;
    if (score % 5 === 0) {
      if (window.addEvent) window.addEvent(`Good rep! Score: ${score}`, 'training');
    }
    if (score >= 20) {
      if (window.addEvent) window.addEvent(`Training Complete! Built +2 Stats.`, 'training');
      if (window.BANNON_RPG) window.BANNON_RPG.grantXP((window.CAREER_ME||'BANNON'), 200);
      activeMinigame = null;
    }
  }

  return { MINIGAMES, start, registerRep, getActive: () => activeMinigame };
})();

window.BANNON_SETTINGS_MENU = (function(){
  const defaultSettings = {
    volume: 0.8,
    blood: true,
    cameraShake: true,
    hardcore: false,
    matchMusic: false,          // OFF by default — hear the crowd + commentary during matches
    graphicsQuality: 'High'
  };

  let currentSettings = { ...defaultSettings };

  function load() {
    try {
      const saved = localStorage.getItem('BANNON_SETTINGS');
      if (saved) currentSettings = { ...defaultSettings, ...JSON.parse(saved) };
    } catch(e){}
  }

  function save() {
    try { localStorage.setItem('BANNON_SETTINGS', JSON.stringify(currentSettings)); } catch(e){}
  }

  function toggleSetting(key) {
    if (typeof currentSettings[key] === 'boolean') {
      currentSettings[key] = !currentSettings[key];
    } else if (key === 'graphicsQuality') {
      const q = ['Low', 'Medium', 'High'];
      currentSettings[key] = q[(q.indexOf(currentSettings[key]) + 1) % q.length];
    }
    save();
    // MATCH MUSIC toggle is owned by the jukebox (it persists + applies live) — mirror it there.
    if (key==='matchMusic') { try{ if(window.BANNON_JUKEBOX && window.BANNON_JUKEBOX.setMatchMusic) window.BANNON_JUKEBOX.setMatchMusic(currentSettings.matchMusic); }catch(e){} }
    if (window.addEvent) window.addEvent(`Setting ${key} changed to ${currentSettings[key]}`, 'settings');
  }

  load();
  // on boot, sync the persisted match-music setting into the jukebox source-of-truth
  try{ if(window.BANNON_JUKEBOX && window.BANNON_JUKEBOX.setMatchMusic) window.BANNON_JUKEBOX.setMatchMusic(!!currentSettings.matchMusic); }catch(e){}

  return { get: () => currentSettings, toggle: toggleSetting, save, load };
})();
