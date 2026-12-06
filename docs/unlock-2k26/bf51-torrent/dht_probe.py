"""DHT + peer probe for the WWE 2K26 installed-game torrent (bf51 source).

Reads ONLY: performs a DHT get_peers lookup for the infohash, and if peers
are found, connects via magnet with ALL file priorities set to 0 so NOTHING
downloads (metadata only, in memory). Reports live peer/seed counts.
Safe on a full disk: no file data is written (save dir is only a placeholder).
"""
import libtorrent as lt
import time

INFOHASH_HEX = '941c3f0db1b1626e6870e9b3f95fc5a3ad06c2a6'
INFOHASH = lt.sha1_hash(bytes.fromhex(INFOHASH_HEX))

print('LT_VERSION:', lt.version, flush=True)

ses = lt.session({
    'listen_interfaces': '0.0.0.0:6890',
    'enable_dht': True,
    'enable_lsd': True,
    'alert_mask': lt.alert.category_t.all_categories,
})

# Let DHT bootstrap
time.sleep(10)
try:
    st = ses.dht_state()
    print('DHT_STATE:', st, flush=True)
except Exception as e:
    print('DHT_STATE_ERR:', repr(e), flush=True)


def extract_peers(alert, peers):
    """Pull peer endpoints out of any DHT alert, whatever attribute they use."""
    if hasattr(alert, 'peers'):
        try:
            v = getattr(alert, 'peers')
            plist = v() if callable(v) else v
            for p in plist:
                try:
                    peers.add((str(p.ip), int(p.port)))
                except Exception:
                    peers.add((str(p), 0))
        except Exception as e:
            print('PEER_EXTRACT_ERR:', repr(e), flush=True)


# Phase 1: DHT get_peers
ses.dht_get_peers(INFOHASH)
peers = set()
t0 = time.time()
while time.time() - t0 < 90:
    for a in ses.pop_alerts():
        name = type(a).__name__
        if 'dht' in name.lower():
            try:
                msg = a.message()
            except Exception:
                msg = ''
            print('DHT_ALERT:', name, '|', msg, flush=True)
            extract_peers(a, peers)
    time.sleep(2)
print('DHT_PEERS_COUNT:', len(peers), flush=True)
for ip, port in sorted(peers):
    print('DHT_PEER:', ip, port, flush=True)

# Phase 2: connect via magnet, zero file priorities, count seeders
if peers:
    magnet = 'magnet:?xt=urn:btih:' + INFOHASH_HEX
    params = lt.parse_magnet_uri(magnet)
    params.save_path = '/tmp/dht-probe-nothing'
    h = ses.add_torrent(params)
    got_meta = False
    t0 = time.time()
    while time.time() - t0 < 90:
        if h.has_metadata():
            got_meta = True
            break
        time.sleep(2)
    print('HAS_METADATA:', got_meta, flush=True)
    if got_meta:
        ti = h.get_torrent_info()
        nfiles = ti.num_files()
        h.set_file_priorities([0] * nfiles)
        print('NUM_FILES:', nfiles, 'TOTAL_SIZE:', ti.total_size(), flush=True)
        t0 = time.time()
        connected = False
        while time.time() - t0 < 90:
            st = h.status()
            if st.num_peers > 0:
                connected = True
                break
            time.sleep(5)
        print('CONNECTED_TO_PEERS:', connected, flush=True)
        time.sleep(25)
        st = h.status()
        print('FINAL num_peers=%d num_seeds=%d total_downloaded=%d' % (
            st.num_peers, st.num_seeds, st.total_downloaded), flush=True)
        seeders = 0
        for pi in h.get_peer_info():
            is_seed = pi.progress >= 1.0
            if is_seed:
                seeders += 1
            print('PEER_INFO:', pi.ip, pi.port,
                  'progress=%.3f' % pi.progress,
                  'SEED' if is_seed else 'leecher', flush=True)
        print('SEEDERS_CONNECTED:', seeders, flush=True)
        try:
            ses.remove_torrent(h, lt.options_t.delete_files)
        except Exception as e:
            print('REMOVE_ERR:', repr(e), flush=True)
    else:
        print('NO_METADATA_NO_PEER_DATA', flush=True)
else:
    print('NO_DHT_PEERS_FOUND', flush=True)

print('DONE', flush=True)
