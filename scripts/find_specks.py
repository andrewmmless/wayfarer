"""Lists stray pixels in the Wilds hero and companion frames: python scripts/find_specks.py (about a minute)."""
import sys,glob,re,os
import numpy as np
from PIL import Image
from collections import deque
def comps(a):
    h,w=a.shape;lab=np.zeros((h,w),int);out=[];n=0
    for y,x in zip(*np.nonzero(a)):
        if lab[y,x]:continue
        n+=1;q=deque([(y,x)]);lab[y,x]=n;px=[]
        while q:
            r,c=q.popleft();px.append((r,c))
            for dr in(-1,0,1):
                for dc in(-1,0,1):
                    i,j=r+dr,c+dc
                    if 0<=i<h and 0<=j<w and a[i,j] and not lab[i,j]:lab[i,j]=n;q.append((i,j))
        out.append(px)
    return sorted(out,key=len,reverse=True)
if __name__=='__main__':
    for p in sorted(glob.glob('resources/static/play/art/wilds/hero-*.webp')+glob.glob('resources/static/play/art/wilds/companion-*.webp')):
        b=os.path.basename(p)[:-5];n=int(b[-1]) if re.search(r'(4|6)$',b) and b.startswith('hero') else 4 if b.startswith('comp') else 1
        im=np.array(Image.open(p).convert('RGBA'));cw=im.shape[1]//n
        for f in range(n):
            c=comps(im[:,f*cw:(f+1)*cw,3]>40)
            for k in c[1:]:
                ys=[y for y,_ in k];xs=[x for _,x in k]
                if len(k)>=4:print(b,'frame',f+1,len(k),'px at x',min(xs),max(xs),'y',min(ys),max(ys),'of',cw)
