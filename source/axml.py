import struct, sys

class Axml:
    def __init__(self, data):
        self.data=data
        self.strings=[]
        self._parse_string_pool()
    def u16(self,o): return struct.unpack_from('<H',self.data,o)[0]
    def u32(self,o): return struct.unpack_from('<I',self.data,o)[0]
    def s32(self,o): return struct.unpack_from('<i',self.data,o)[0]
    def _parse_string_pool(self):
        # find string pool chunk after main header
        o=8
        while o+8<=len(self.data):
            typ=self.u16(o); hsz=self.u16(o+2); sz=self.u32(o+4)
            if typ==0x0001:
                self.strings=self._decode_pool(o,hsz,sz); return
            if sz==0: break
            o+=sz
    def _decode_pool(self,o,hsz,sz):
        sc=self.u32(o+8); stc=self.u32(o+12); flags=self.u32(o+16); start=self.u32(o+20)
        utf8=bool(flags & 0x100)
        offs=[self.u32(o+hsz+i*4) for i in range(sc)]
        base=o+start
        out=[]
        for off in offs:
            p=base+off
            if utf8:
                x=self.data[p]; p+=1
                if x & 0x80:
                    x=((x & 0x7f)<<8)|self.data[p]; p+=1
                n=x
                if n & 0x80:
                    n=((n & 0x7f)<<8)|self.data[p]; p+=1
                out.append(self.data[p:p+n].decode('utf-8','replace'))
            else:
                n=self.u16(p); p+=2
                if n & 0x8000:
                    n=((n & 0x7fff)<<16)|self.u16(p); p+=2
                out.append(self.data[p:p+n*2].decode('utf-16le','replace'))
        return out
    def string(self,i):
        return self.strings[i] if 0<=i<len(self.strings) else ''
    def chunks(self):
        o=8
        while o+8<=len(self.data):
            typ=self.u16(o); hsz=self.u16(o+2); sz=self.u32(o+4)
            if sz<8 or o+sz>len(self.data): break
            yield o,typ,hsz,sz
            o+=sz
    def find_permissions(self):
        stack=[]; found=[]
        for o,typ,hsz,sz in self.chunks():
            if typ==0x0102:
                name=self.string(self.u32(o+20))
                attr_start=self.u16(o+24); attr_size=self.u16(o+26); attr_count=self.u16(o+28)
                perm=None
                if name=='uses-permission':
                    abase=o+16+attr_start
                    for k in range(attr_count):
                        a=abase+k*attr_size
                        aname=self.string(self.u32(a+4))
                        if aname!='name': continue
                        raw=self.u32(a+8)
                        if raw!=0xFFFFFFFF:
                            perm=self.string(raw)
                        else:
                            dtype=self.data[a+15]
                            if dtype==0x03:
                                perm=self.string(self.u32(a+16))
                stack.append((o,name,perm))
                if name=='uses-permission':
                    found.append({'start':o,'end':None,'name':name,'perm':perm})
            elif typ==0x0103:
                if stack:
                    so,sname,sperm=stack.pop()
                    if sname=='uses-permission':
                        for f in reversed(found):
                            if f['start']==so and f['end'] is None:
                                f['end']=o; break
        return found
