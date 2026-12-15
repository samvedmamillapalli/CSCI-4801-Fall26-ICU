"""Make a capture file with a chosen similarity score against a reference photo.

    python3 tests/fixtures/make_capture.py <reference_photo> <score> <output_file>

Example, run from the project root after importing sample_usb/roster.zip:

    python3 tests/fixtures/make_capture.py icu_data/photos/1003.jpg 0.75 tests/fixtures/out/cap_075.jpg

v0.5 scores a capture by comparing it byte by byte with the reference photo
(matching bytes / longer length, rounded to 2 decimals). This script copies the
reference photo and changes bytes from the end until that ratio equals the
requested score. The output is the same length as the reference.
"""

import sys


def v05_score(ref, live):
    if ref == live:
        return 1.0
    matching = sum(1 for a, b in zip(ref, live) if a == b)
    return round(matching / max(len(ref), len(live)), 2)


def main():
    if len(sys.argv) != 4:
        sys.exit(__doc__)
    ref_path, target, out_path = sys.argv[1], float(sys.argv[2]), sys.argv[3]
    ref = open(ref_path, "rb").read()
    n = len(ref)
    keep = round(target * n)  # number of bytes left unchanged
    live = bytearray(ref)
    for i in range(keep, n):
        live[i] = (live[i] + 1) % 256
    live = bytes(live)
    got = v05_score(ref, live)
    if abs(got - target) > 1e-9:
        sys.exit(f"Could not reach score {target:.2f} (got {got:.2f}).")
    open(out_path, "wb").write(live)
    print(f"Wrote {out_path}: {n} bytes, expected v0.5 score {got:.2f}")


if __name__ == "__main__":
    main()
