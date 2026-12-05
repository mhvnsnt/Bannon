// PS-8 proof harness builder — esbuild with a stub plugin. Everything the
// part browser touches is real; only the heavy siblings are stubbed.
import * as esbuild from 'esbuild';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const proofDir = path.dirname(fileURLToPath(import.meta.url));

const componentStub = (name) => `
import React from 'react';
export const ${name} = () => React.createElement('div', { style: { padding: 16, color: '#888', fontSize: 12 } }, '${name} (stubbed for PS-8 proof)');
export default ${name};
`;

const STUBS = {
    '../components/MovesetBrowser': componentStub('MovesetBrowser'),
    '../components/ArenaCustomizer': componentStub('ArenaCustomizer'),
    '../components/AgentBehaviorRepository': componentStub('AgentBehaviorRepository'),
    '../components/ThreePreview': componentStub('ThreePreview'),
    '../components/wwe2k/PersonasScreen': componentStub('PersonasScreen'),
    '../components/wwe2k/EntranceEditor': componentStub('EntranceEditor'),
    '../components/wwe2k/ShowCreator': componentStub('ShowCreator'),
    '../components/wwe2k/MITBCreator': componentStub('MITBCreator'),
    '../components/wwe2k/VideoCreator': componentStub('VideoCreator'),
    '../components/wwe2k/ImageCreator': componentStub('ImageCreator'),
    '../components/wwe2k/SignsCreator': componentStub('SignsCreator'),
    '../components/wwe2k/MatchCreator': componentStub('MatchCreator'),
    '../components/wwe2k/VictoryCreator': componentStub('VictoryCreator'),
    '../components/wwe2k/ChampionshipCreator': componentStub('ChampionshipCreator'),
    '../components/wwe2k/CommunityCreations': componentStub('CommunityCreations'),
    '../lib/supabase': `
export const supabase = {
    auth: {
        getSession: async () => ({ data: { session: null } }),
        onAuthStateChange: () => ({ data: { subscription: { unsubscribe: () => {} } } }),
    },
    from: () => ({
        select: () => ({ eq: () => ({ single: async () => ({ data: null, error: { message: 'stub: no session' } }) }) }),
        upsert: async () => ({ error: null }),
        update: () => ({ eq: async () => ({ error: null }) }),
        insert: async () => ({ error: null }),
    }),
};
`,
    'firebase/firestore': `
export const doc = () => ({});
export const setDoc = async () => {};
`,
    '../firebase': `export const db = {};`,
};

const stubPlugin = {
    name: 'ps8-stubs',
    setup(build) {
        build.onResolve({ filter: /.*/ }, (args) => {
            if (STUBS[args.path]) return { path: args.path, namespace: 'ps8-stub' };
            return null;
        });
        build.onLoad({ filter: /.*/, namespace: 'ps8-stub' }, (args) => ({
            contents: STUBS[args.path],
            loader: 'jsx',
            resolveDir: proofDir,
        }));
    },
};

await esbuild.build({
    entryPoints: ['harness-entry.tsx'],
    bundle: true,
    outfile: 'harness.js',
    format: 'iife',
    platform: 'browser',
    target: ['chrome120'],
    jsx: 'automatic',
    loader: { '.json': 'json' },
    // api_tree files live outside proof/, so bare imports (react,
    // lucide-react) need the proof node_modules on the search path.
    nodePaths: [path.join(proofDir, 'node_modules')],
    plugins: [stubPlugin],
    logLevel: 'warning',
});
console.log('harness.js built');
