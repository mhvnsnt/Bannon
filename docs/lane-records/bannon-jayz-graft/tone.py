import sys
from PIL import Image
import numpy as np
def skin_median(path, label):
    im=np.asarray(Image.open(path).convert('RGB')).astype(float)
    h,w,_=im.shape
    px=im.reshape(-1,3)
    # skin mask: R>G>B ordering, R not too dark/bright, saturation moderate
    r,g,b=px[:,0],px[:,1],px[:,2]
    m=(r>g+8)&(g>b+2)&(r>40)&(r<235)&((r-b)>15)&((r-b)<110)
    sel=px[m]
    med=np.median(sel,axis=0)
    print(f"{label}: {path} {w}x{h} skin px {len(sel)}/{len(px)} median RGB {med.round(1)}")
    return med
hm=skin_median('tex/head_diff.png','HEAD')
bm=skin_median('tex/body_color.jpg','BODY')
gain=hm/np.maximum(bm,1)
print("per-channel gain head/body:",gain.round(3))
print("mean gain:",round(float(gain.mean()),3))
