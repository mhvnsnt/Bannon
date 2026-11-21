// Minimal localhost forward proxy: bridges sandboxed Chromium (whose own
// outbound TCP is refused by the sandbox) to the sandbox's sanctioned
// egress proxy at 198.19.0.1:3128 — the same proxy curl uses. All browser
// traffic still flows THROUGH the egress proxy; nothing bypasses it.
// Raw-socket relay (no http.request validation issues): CONNECT tunnels
// byte-for-byte; plain HTTP requests are re-emitted upstream verbatim.
const http = require('http');
const net = require('net');
const UPSTREAM_HOST = '198.19.0.1';
const UPSTREAM_PORT = 3128;
const LISTEN_PORT = parseInt(process.argv[2] || '18080', 10);

const server = http.createServer((req, res) => {
  // Plain HTTP via proxy: req.url is an absolute URI. Relay raw upstream.
  const upstream = net.connect(UPSTREAM_PORT, UPSTREAM_HOST, () => {
    let head = `${req.method} ${req.url} HTTP/1.1\r\n`;
    for (let i = 0; i < req.rawHeaders.length; i += 2) {
      head += `${req.rawHeaders[i]}: ${req.rawHeaders[i + 1]}\r\n`;
    }
    head += '\r\n';
    upstream.write(head);
    req.pipe(upstream);
  });
  upstream.on('data', (chunk) => { try { res.socket.write(chunk); } catch (_) {} });
  upstream.on('error', () => { try { res.writeHead(502); res.end('upstream error'); } catch (_) {} });
  upstream.on('end', () => { try { res.end(); } catch (_) {} });
  req.on('error', () => { try { upstream.end(); } catch (_) {} });
});

server.on('connect', (req, clientSocket, head) => {
  const [host, port] = req.url.split(':');
  const upstream = net.connect(UPSTREAM_PORT, UPSTREAM_HOST, () => {
    upstream.write(`CONNECT ${host}:${port} HTTP/1.1\r\nHost: ${host}:${port}\r\nProxy-Connection: keep-alive\r\n\r\n`);
  });
  let established = false;
  let buf = Buffer.alloc(0);
  upstream.on('data', (chunk) => {
    if (established) { clientSocket.write(chunk); return; }
    buf = Buffer.concat([buf, chunk]);
    const idx = buf.indexOf('\r\n\r\n');
    if (idx === -1) return;
    const headText = buf.slice(0, idx).toString();
    const rest = buf.slice(idx + 4);
    if (/^HTTP\/1\.[01] 200/.test(headText)) {
      established = true;
      // Stop this data handler before piping, or bytes get written twice.
      upstream.removeAllListeners('data');
      clientSocket.write('HTTP/1.1 200 Connection Established\r\n\r\n');
      if (rest.length) clientSocket.write(rest);
      if (head && head.length) upstream.write(head);
      upstream.pipe(clientSocket);
      clientSocket.pipe(upstream);
    } else {
      clientSocket.write('HTTP/1.1 502 Bad Gateway\r\n\r\n');
      clientSocket.end();
      upstream.end();
    }
  });
  upstream.on('error', () => { try { clientSocket.end(); } catch (_) {} });
  clientSocket.on('error', () => { try { upstream.end(); } catch (_) {} });
});

server.listen(LISTEN_PORT, '127.0.0.1', () => {
  console.log('forward proxy listening on 127.0.0.1:' + LISTEN_PORT + ' -> ' + UPSTREAM_HOST + ':' + UPSTREAM_PORT);
});
