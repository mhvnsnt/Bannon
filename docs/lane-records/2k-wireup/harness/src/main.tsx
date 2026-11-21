import React, { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import './index.css';

import { EntranceEditor } from './bannon/components/wwe2k/EntranceEditor';
import { ShowCreator } from './bannon/components/wwe2k/ShowCreator';
import { MITBCreator } from './bannon/components/wwe2k/MITBCreator';
import { VideoCreator } from './bannon/components/wwe2k/VideoCreator';
import { ImageCreator } from './bannon/components/wwe2k/ImageCreator';
import { SignsCreator } from './bannon/components/wwe2k/SignsCreator';
import { MatchCreator } from './bannon/components/wwe2k/MatchCreator';
import { VictoryCreator } from './bannon/components/wwe2k/VictoryCreator';
import { ChampionshipCreator } from './bannon/components/wwe2k/ChampionshipCreator';
import { CommunityCreations } from './bannon/components/wwe2k/CommunityCreations';
import { HUD2K, type HudState } from './bannon/components/wwe2k/HUD2K';
import { AttireScreen } from './bannon/components/wwe2k/AttireScreen';
import { BodyPartsScreen } from './bannon/components/wwe2k/BodyPartsScreen';
import { UpperBodyScreen } from './bannon/components/wwe2k/UpperBodyScreen';
import { LowerBodyScreen } from './bannon/components/wwe2k/LowerBodyScreen';
import { PersonasScreen, type Persona } from './bannon/components/wwe2k/PersonasScreen';
import { K2Shell } from './bannon/components/wwe2k/K2Shell';
import { MovesetBrowser } from './bannon/components/MovesetBrowser';
import { ArenaCustomizer } from './bannon/components/ArenaCustomizer';
import CreationSuite from './bannon/pages/CreationSuite';
import { createDefaultProfile, type SuperstarProfile } from './bannon/types/character';
import { User } from 'lucide-react';

/** Stand-in for the 3D model preview — the real app renders ThreePreview here. */
function PreviewPlaceholder({ name }: { name: string }) {
  return (
    <div style={{ position: 'absolute', inset: 0, display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', background: 'radial-gradient(ellipse at center, rgba(255,255,255,0.06) 0%, rgba(0,0,0,0.4) 75%)' }}>
      <User style={{ width: 160, height: 160, color: 'rgba(255,255,255,0.25)' }} strokeWidth={0.75} />
      <div style={{ marginTop: 16, fontSize: 13, fontWeight: 800, letterSpacing: '0.15em', color: 'rgba(255,255,255,0.4)' }}>{name}</div>
      <div style={{ marginTop: 4, fontSize: 11, color: 'rgba(255,255,255,0.3)' }}>3D preview goes here</div>
    </div>
  );
}

const ROUTES: { id: string; label: string }[] = [
  { id: 'entrance', label: 'Entrance Editor' },
  { id: 'show', label: 'Show Creator' },
  { id: 'mitb', label: 'MITB Creator' },
  { id: 'video', label: 'Video Creator' },
  { id: 'image', label: 'Image Creator' },
  { id: 'signs', label: 'Signs Creator' },
  { id: 'match', label: 'Match Creator' },
  { id: 'victory', label: 'Victory Creator' },
  { id: 'championship', label: 'Championship Creator' },
  { id: 'community', label: 'Community Creations' },
  { id: 'hud', label: 'Match HUD' },
  { id: 'attire', label: 'Attire Screen' },
  { id: 'body-parts', label: 'Body Parts' },
  { id: 'upper-body', label: 'Upper Body (2K26)' },
  { id: 'lower-body', label: 'Lower Body (2K26)' },
  { id: 'personas', label: 'Personas' },
  { id: 'moveset', label: 'Custom Moveset' },
  { id: 'caw', label: 'Creation Suite (full page)' },
  { id: 'arena', label: 'Arena Creator' },
];

const MOCK_HUD: HudState = {
  finisherMeter: 2,
  signatureReady: true,
  finisherReady: true,
  limbDamage: { head: 35, torso: 55, leftArm: 20, rightArm: 15, leftLeg: 40, rightLeg: 25 },
  vitality: 68,
  specialMeter: 74,
  paybackName: 'Resiliency',
  paybackReady: true,
  stamina: 68,
  cooldownSeconds: 0,
  danger: false,
  managers: [{ name: 'The Manager', vitality: 90 }],
};

const MOCK_PERSONAS: Persona[] = [
  { id: 'perk', name: 'Perk Spangled', attireLabel: 'Ring Attire 1', movesetId: 'perk_spangled' },
  { id: 'core', name: 'Stone Core', attireLabel: 'Ring Attire 1', movesetId: 'stone_core' },
  { id: 'damme', name: 'O. Godd Damme', attireLabel: 'Ring Attire 1', movesetId: 'o_godd_damme' },
  { id: 'wilde', name: 'Wildebeest', attireLabel: 'Ring Attire 1', movesetId: 'wildebeest' },
  { id: 'vato', name: 'Vato', attireLabel: 'Entrance Attire 1', movesetId: 'vato' },
  { id: 'cash', name: 'Big Cash', attireLabel: 'Ring Attire 2', movesetId: 'big_cash' },
];

function useRoute(): string {
  const [route, setRoute] = useState(() => window.location.hash.replace(/^#\/?/, '') || 'index');
  useEffect(() => {
    const onHash = () => setRoute(window.location.hash.replace(/^#\/?/, '') || 'index');
    window.addEventListener('hashchange', onHash);
    return () => window.removeEventListener('hashchange', onHash);
  }, []);
  return route;
}

function App() {
  const route = useRoute();
  const [profile, setProfile] = useState<SuperstarProfile>(() => createDefaultProfile());
  const [personaId, setPersonaId] = useState('perk');

  const patchProfile = (patch: Partial<SuperstarProfile>) =>
    setProfile((p) => ({ ...p, ...patch }));

  if (route === 'index') {
    return (
      <div style={{ background: '#0a0a0f', color: '#fff', minHeight: '100vh', padding: 32, fontFamily: 'system-ui, sans-serif' }}>
        <h1 style={{ fontSize: 28, marginBottom: 8 }}>Bannon 2K Wire-up — Harness</h1>
        <p style={{ color: '#999', marginBottom: 24 }}>Click a screen to preview it in the 2K shell.</p>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(220px, 1fr))', gap: 12 }}>
          {ROUTES.map((r) => (
            <a key={r.id} href={`#/${r.id}`} style={{ display: 'block', padding: '16px 20px', background: '#16161f', border: '1px solid #2a2a35', borderRadius: 8, color: '#fff', textDecoration: 'none', fontWeight: 600 }}>
              {r.label}
            </a>
          ))}
        </div>
      </div>
    );
  }

  switch (route) {
    case 'entrance': return <EntranceEditor />;
    case 'show': return <ShowCreator />;
    case 'mitb': return <MITBCreator />;
    case 'video': return <VideoCreator />;
    case 'image': return <ImageCreator />;
    case 'signs': return <SignsCreator />;
    case 'match': return <MatchCreator />;
    case 'victory': return <VictoryCreator />;
    case 'championship': return <ChampionshipCreator />;
    case 'community': return <CommunityCreations />;
    case 'hud': return <div style={{ background: '#101018', minHeight: '100vh', position: 'relative' }}><HUD2K state={MOCK_HUD} /></div>;
    case 'attire': return (
      <K2Shell title="ATTIRE" breadcrumb="Superstar / Attire" fullWidth
        wrestlerName="John Bannon" wrestlerInfo={['HEAVYWEIGHT']}
        counters={{ parts: [1, 128], images: [0, 96], layers: [0, 60] }}
        prompts={[{ key: 'A', label: 'Select', color: 'green' }, { key: 'B', label: 'Back', color: 'red' }]}>
        <AttireScreen profile={profile} onSelectSlot={() => {}} />
      </K2Shell>
    );
    case 'body-parts': return (
      <K2Shell title="BODY PARTS" breadcrumb="Superstar / Body"
        wrestlerName="John Bannon" wrestlerInfo={['HEAVYWEIGHT', "6'2\" · 250 LB"]}
        counters={{ parts: [0, 128], layers: [0, 40] }}
        preview={<PreviewPlaceholder name="JOHN BANNON" />}
        prompts={[{ key: 'A', label: 'Accept', color: 'green' }, { key: 'B', label: 'Back', color: 'red' }, { key: 'X', label: 'Random', color: 'blue' }, { key: 'Y', label: 'Save', color: 'yellow' }]}>
        <BodyPartsScreen profile={profile} onChange={patchProfile} />
      </K2Shell>
    );
    case 'upper-body': return (
      <K2Shell title="UPPER BODY" breadcrumb="Superstar / Attire / Upper Body"
        wrestlerName="John Bannon" wrestlerInfo={['HEAVYWEIGHT', "6'2\" · 250 LB"]}
        counters={{ parts: [85, 128], images: [0, 96], layers: [19, 60] }}
        preview={<PreviewPlaceholder name="JOHN BANNON" />}
        prompts={[{ key: 'A', label: 'Change part', color: 'green' }, { key: 'B', label: 'Back', color: 'red' }, { key: 'X', label: 'Remove part', color: 'blue' }, { key: 'Y', label: 'Save', color: 'yellow' }]}>
        <UpperBodyScreen profile={profile} onChange={patchProfile} />
      </K2Shell>
    );
    case 'lower-body': return (
      <K2Shell title="LOWER BODY" breadcrumb="Superstar / Attire / Lower Body"
        wrestlerName="John Bannon" wrestlerInfo={['HEAVYWEIGHT', "6'2\" · 250 LB"]}
        counters={{ parts: [85, 128], images: [0, 96], layers: [19, 60] }}
        preview={<PreviewPlaceholder name="JOHN BANNON" />}
        prompts={[{ key: 'A', label: 'Change part', color: 'green' }, { key: 'B', label: 'Back', color: 'red' }, { key: 'X', label: 'Remove part', color: 'blue' }, { key: 'Y', label: 'Save', color: 'yellow' }]}>
        <LowerBodyScreen profile={profile} onChange={patchProfile} />
      </K2Shell>
    );
    case 'moveset': return <MovesetBrowser activeSubcategoryId="moves_standing" />;
    case 'caw': return <CreationSuite />;
    case 'arena': return (
      <ArenaCustomizer
        settings={{ matTexture: 'canvas_dark', barricadeStyle: 'steel_barrier', rampLength: 'extended_runway', titantronScale: 1.25, sideTronCount: 4, lightingRig: 'neon_grid', pyroLaunchers: true } as any}
        onChange={() => {}}
      />
    );
    case 'personas': return (
      <K2Shell title="PERSONAS" breadcrumb="Superstar / Attire / Personas"
        wrestlerName="John Bannon" wrestlerInfo={['HEAVYWEIGHT']}
        preview={<PreviewPlaceholder name={MOCK_PERSONAS.find((p) => p.id === personaId)?.name ?? ''} />}
        prompts={[{ key: 'A', label: 'Select', color: 'green' }, { key: 'B', label: 'Back', color: 'red' }, { key: 'Y', label: 'Add persona', color: 'yellow' }]}>
        <PersonasScreen personas={MOCK_PERSONAS} activeId={personaId} onSelect={setPersonaId} onAdd={() => {}} />
      </K2Shell>
    );
    default:
      return (
        <div style={{ background: '#0a0a0f', color: '#fff', minHeight: '100vh', padding: 32 }}>
          <p>Unknown route: {route}</p>
          <a href="#/" style={{ color: '#e31837' }}>Back to index</a>
        </div>
      );
  }
}

createRoot(document.getElementById('root')!).render(<App />);
