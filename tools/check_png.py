"""Todo PNG do mod precisa estar inteiro: um bloco corrompido vira textura roxa e preta no jogo."""
import pathlib
import struct
import sys
import zlib

bad = []
for path in pathlib.Path(sys.argv[1]).rglob("*.png"):
    data = path.read_bytes()
    at, ended = 8, False
    while data[:8] == b"\x89PNG\r\n\x1a\n" and at + 12 <= len(data) and not ended:
        size = struct.unpack(">I", data[at:at + 4])[0]
        kind = data[at + 4:at + 8]
        body = data[at + 4:at + 8 + size]
        if at + 12 + size > len(data) or zlib.crc32(body) != struct.unpack(">I", data[at + 8 + size:at + 12 + size])[0]:
            break
        ended = kind == b"IEND"
        at += 12 + size
    if not ended:
        bad.append(str(path))
if bad:
    sys.exit("PNG corrompido: " + ", ".join(bad))
