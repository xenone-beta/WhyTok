"""Compare the original and modified class descriptors across multidex APKs."""
import zipfile, struct, hashlib, zlib, re, sys, collections
def classes(apk):
    seen=collections.Counter()
    with zipfile.ZipFile(apk) as z:
        names={n for n in z.namelist() if re.fullmatch(r'classes\d*\.dex',n)}
        for i in range(1,len(names)+1):
            name='classes%s.dex'%('' if i==1 else i)
            d=z.read(name)
            if d[:8]!=b'dex\n035\0' or hashlib.sha1(d[32:]).digest()!=d[12:32] or zlib.adler32(d[12:])!=struct.unpack_from('<I',d,8)[0]:
                raise ValueError('DEX checksum or format: '+name)
            def u(pos):
                return struct.unpack_from('<I',d,pos)[0]
            if max(u(64),u(72),u(80),u(88))>65536:raise ValueError('Reference overflow: '+name)
            for k in range(u(96)):
                p=u(u(60)+4*u(u(68)+4*u(u(100)+32*k)))
                while d[p]&128:p+=1
                seen[d[p+1:d.index(b'\0',p+1)]]+=1
        print(len(names),'DEX files,',sum(seen.values()),'classes')
    return seen
before,after=map(classes,sys.argv[1:3])
if before-after:raise ValueError('Missing classes: '+str(list(before-after)[:8]))
if any(after[c]>1 for c in after-before):raise ValueError('New duplicate classes')
if b'Lcat/narezany/margyt/WhyProfile;' not in after:raise ValueError('Missing profile module')
print('OK,',len(after-before),'new classes')
