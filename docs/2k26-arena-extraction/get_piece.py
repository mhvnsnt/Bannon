import libtorrent as lt
import time, sys

TOR = "/dev/shm/2k26/wwe2k26-gamedrive.torrent"
SAVE = "/dev/shm/2k26"
PIECE = 3088
TIMEOUT = 45 * 60

ses = lt.session({"enable_dht": True, "enable_lsd": True, "enable_upnp": True, "enable_natpmp": True, "listen_interfaces": "0.0.0.0:6881"})
info = lt.torrent_info(TOR)
print("pieces:", info.num_pieces(), "piece_len:", info.piece_length(), flush=True)
atp = lt.add_torrent_params()
atp.ti = info
atp.save_path = SAVE
atp.flags &= ~lt.torrent_flags.auto_managed
h = ses.add_torrent(atp)
for tr in ["udp://tracker.opentrackr.org:1337/announce",
           "udp://open.stealth.si:80/announce",
           "udp://tracker.torrent.eu.org:451/announce"]:
    h.add_tracker({"url": tr})
prios = [0] * info.num_pieces()
prios[PIECE] = 7
h.prioritize_pieces(prios)
h.resume()
t0 = time.time()
while time.time() - t0 < TIMEOUT:
    st = h.status()
    if h.have_piece(PIECE):
        print("DONE piece 3088 present", flush=True)
        break
    print(f"t={int(time.time()-t0)}s state={st.state} peers={st.num_peers} down={st.download_rate/1024:.0f}KB/s progress={st.progress:.5f}", flush=True)
    time.sleep(30)
else:
    print("TIMEOUT piece 3088 not downloaded", flush=True)
print("have_piece:", h.have_piece(PIECE), flush=True)
