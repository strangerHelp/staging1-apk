"""Check 64-bit ELF LOAD alignment in an APK or AAB (Python standard library only)."""
import struct
import sys
import zipfile


def check(path):
    failures = []
    checked = 0
    with zipfile.ZipFile(path) as archive:
        for name in archive.namelist():
            if not name.endswith(".so") or not any(abi in name for abi in ("/arm64-v8a/", "/x86_64/")):
                continue
            data = archive.read(name)
            if data[:5] != b"\x7fELF\x02":
                raise ValueError(f"Expected a 64-bit ELF: {name}")
            endian = "<" if data[5] == 1 else ">"
            offset = struct.unpack_from(endian + "Q", data, 32)[0]
            size, count = struct.unpack_from(endian + "HH", data, 54)
            segments = [offset + i * size for i in range(count)
                        if struct.unpack_from(endian + "I", data, offset + i * size)[0] == 1]
            aligned = all(struct.unpack_from(endian + "Q", data, segment + 48)[0] >= 16384
                          for segment in segments)
            checked += 1
            print(f"{'PASS' if aligned else 'FAIL'} {name}")
            if not aligned:
                failures.append(name)
    if not checked:
        raise ValueError("No 64-bit native libraries found")
    print(f"Checked {checked} libraries; {len(failures)} alignment failures.")
    return bool(failures)


if __name__ == "__main__":
    sys.exit(check(sys.argv[1]))
