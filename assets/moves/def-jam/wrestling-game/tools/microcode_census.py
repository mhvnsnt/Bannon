#!/usr/bin/env python3
"""Census .o files for DEFINED __EAGLMicroCode symbols (value!=0 or size!=0).
RefPack-decompress -> ELF32 symtab parse. Usage: census.py <dir...> ; prints JSON summary + any DEFINED hits."""
import sys, os, struct, json
sys.path.insert(0, os.path.expanduser("~/workspace/defjam-work/w5b/j4"))
from eagl_refpack import refpack_decompress, find_refpack_offset, RefPackError

def syms(elf):
    if elf[:4]!=b'\x7fELF': return []
    e_shoff,=struct.unpack_from('<I',elf,32); e_shentsize,=struct.unpack_from('<H',elf,46); e_shnum,=struct.unpack_from('<H',elf,48); e_shstrndx,=struct.unpack_from('<H',elf,50)
    secs=[]
    for i in range(e_shnum):
        off=e_shoff+i*e_shentsize
        name,typ,flags,addr,offset,size,link,info,align,entsize=struct.unpack_from('<IIIIIIIIII',elf,off)
        secs.append((typ,offset,size,link,entsize))
    out=[]
    for typ,offset,size,link,entsize in secs:
        if typ!=2 or not entsize: continue
        strsec=secs[link]; stroff,strsize=strsec[1],strsec[2]
        for j in range(size//entsize):
            noff,value,sz,info,other,shndx=struct.unpack_from('<IIIBBH',elf,offset+j*entsize)
            if noff>=strsize: continue
            end=elf.find(b'\x00',stroff+noff)
            nm=elf[stroff+noff:end].decode(errors='replace')
            out.append((nm,value,sz,shndx))
    return out

def census(root):
    stats={'o':0,'parsed':0,'refpack_err':0,'refs':0,'defined':[]}
    for dp,_,fns in os.walk(root):
        for fn in fns:
            if not fn.endswith('.o'): continue
            stats['o']+=1; p=os.path.join(dp,fn)
            raw=open(p,'rb').read()
            if raw[:4]==b'\x7fELF':
                elf=raw
            else:
                try:
                    off=find_refpack_offset(raw); elf=refpack_decompress(raw[off:])
                except Exception as e:
                    stats['refpack_err']+=1; continue
            stats['parsed']+=1
            for nm,value,sz,shndx in syms(elf):
                if 'EAGLMicroCode' in nm:
                    stats['refs']+=1
                    if value!=0 or sz!=0:
                        stats['defined'].append({'file':p,'sym':nm,'value':value,'size':sz,'shndx':shndx})
    return stats

if __name__=='__main__':
    total={'o':0,'parsed':0,'refpack_err':0,'refs':0,'defined':[]}
    for r in sys.argv[1:]:
        s=census(r); print(r, {k:v for k,v in s.items() if k!='defined'}, 'defined:', s['defined'])
        for k in ('o','parsed','refpack_err','refs'): total[k]+=s[k]
        total['defined']+=s['defined']
    print('TOTAL', total)
