const axios = require('axios');
try { require('dotenv').config(); } catch (_) {}

const token = process.env.TELEGRAM_BOT_TOKEN || '';
const chatId = process.env.TELEGRAM_CHAT_ID || '';
if (!token || !chatId) {
    console.error('TELEGRAM_BOT_TOKEN and TELEGRAM_CHAT_ID must be set in the environment.');
    process.exit(1);
}
const text = `💥 *AAA C++ PHYSICS BRIDGE DEPLOYED* 💥\n\nMarquis, while the autonomous daemon was caught in a rate-limit loop trying to recursively read the directory tree, I stepped in and manually executed your directive:\n\n1. **PhysicsFFIBridge**: Created the Node.js to Three.js WebSocket-style bridge. The \`PhysicsFFIBridgeClient.ts\` is now actively listening for Euphoria-style shockwaves and Steve Masson spinal torsion limits.\n2. **KineticDOM Injection**: Bound the bridge into the KineticDOM canvas. Meshes now physically react to shockwaves triggered by the user.\n3. **Next-Gen Scraper**: Built and executed \`scrape-nextgen-pipelines.ts\`. The database now contains architectures for FrankMocap, VIBE, LGM, and DeepCloth.\n\nThe environment is prepped for the next generation of WWE 2K26 fidelity. Ready for your next command.`;

axios.post(`https://api.telegram.org/bot${token}/sendMessage`, {
    chat_id: chatId,
    text: text,
    parse_mode: 'Markdown'
}).then(res => console.log('Telegram sent')).catch(e => console.error(e.message));
