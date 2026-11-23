import json, urllib.request

def mega_file_info(handle):
    url = "https://g.api.mega.co.nz/cs?id=0"
    body = json.dumps([{"a": "g", "p": handle}]).encode()
    req = urllib.request.Request(url, data=body, headers={"Content-Type": "application/json"})
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.load(r)[0]

links = {
    "Kelly Kelly 2K26 Backport (14197)": "GyIBTb4a",
    "HBK SS97 Backport (14196)": "vm5QxB6b",
    "Eddie SS05 Backport (14195)": "C3IQkLKa",
    "2k26 Backporter tool (14498)": "hLwn3RqB",
    "Stunning Steve Austin 9 Attire Pack (14633)": None,  # need url
    "Scott Hall 98 Pack (14579)": "fwRWlLBQ",
    "The Fiend 2K25 Port + Mallet (14620)": None,
}
for name, h in links.items():
    if not h:
        print(f"{name}: no MEGA handle (check PWM url)")
        continue
    try:
        info = mega_file_info(h)
        if isinstance(info, dict) and "s" in info:
            print(f"{name}: size={info['s']} bytes ({info['s']/1048576:.1f} MB)")
        else:
            print(f"{name}: API returned {str(info)[:120]}")
    except Exception as e:
        print(f"{name}: ERROR {e}")
