import sys
sys.path.insert(0, "/home/hatch/workspace/.mega-venv/lib/python3.12/site-packages")
from mega import Mega
m = Mega()
links = {
    "Kelly Kelly 2K26 Backport (14197)": "https://mega.nz/file/GyIBTb4a#mvj0S-RR3dHWxof_EuYOp0pBzYdYD7D83b9s4upBPrc",
    "HBK SS97 Backport (14196)": "https://mega.nz/file/vm5QxB6b#sopXsFKH0VwnxZCJYrym_T2FyBUDGxkfos_XVWHnWBw",
    "Eddie SS05 Backport (14195)": "https://mega.nz/file/C3IQkLKa#Vh-vDC9ScWBWlAbimlbKDNmmz5J7Let8pRi-ciCcaqk",
    "2k26 Backporter tool (14498)": "https://mega.nz/file/hLwn3RqB#HVJ4sWeWsslb9GT7pHRy5gK_M_uuIDA1qgXYiYWDx3I",
}
for name, url in links.items():
    try:
        info = m.get_public_url_info(url)
        print(f"{name}: name={info.get('name')} size={info.get('size')} bytes ({(info.get('size') or 0)/1048576:.1f} MB)")
    except Exception as e:
        print(f"{name}: ERROR {type(e).__name__}: {e}")
