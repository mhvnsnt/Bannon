// PS-8b proof harness entry — renders the real CreationSuite (with its heavy
// siblings stubbed: MovesetBrowser, ArenaCustomizer, the creator panels,
// Supabase, Firebase). The part browser, screens, layer stack, placement
// panel AND the real ThreePreview are the real code.
import React from 'react';
import { createRoot } from 'react-dom/client';
import CreationSuite from '../api_tree/src/pages/CreationSuite';

const root = document.getElementById('root');
if (!root) throw new Error('no #root');
createRoot(root).render(
    <React.StrictMode>
        <CreationSuite />
    </React.StrictMode>,
);
