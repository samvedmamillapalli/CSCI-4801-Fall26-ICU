"""Build the roster ZIP fixtures used by the I-C-U v0.5 test cases.

Run from the project root after SetupSampleData has created sample_usb/roster.zip:

    python3 tests/fixtures/make_fixtures.py

Reference photos inside the fixtures are copied from sample_usb/roster.zip, so a
capture file from sample_captures/ matches the fixture student that reuses the
same photo. Output goes to tests/fixtures/out/.

Every fixture roster starts with a filler student (9000 Filler Row). It keeps the
tests that use these fixtures independent of the first-row import defect
(TC-ICU-ROSTER-002). Tests never look up the filler student.
"""

import json
import os
import sys
import zipfile

ROOT = os.getcwd()
SAMPLE_ZIP = os.path.join(ROOT, "sample_usb", "roster.zip")
OUT = os.path.join(ROOT, "tests", "fixtures", "out")

HEADER = "Student_ID,First_Name,Last_Name,Email,Section_Number,Accommodation_Flags"
FILLER = "9000,Filler,Row,filler.row@university.edu,CS101-Z,"


def load_sample_photos():
    if not os.path.exists(SAMPLE_ZIP):
        sys.exit("sample_usb/roster.zip not found. Run edu.icu.SetupSampleData first.")
    with zipfile.ZipFile(SAMPLE_ZIP) as z:
        return {n[len("photos/"):-len(".jpg")]: z.read(n)
                for n in z.namelist() if n.startswith("photos/")}


def write_zip(name, files):
    path = os.path.join(OUT, name)
    with zipfile.ZipFile(path, "w", zipfile.ZIP_DEFLATED) as z:
        for entry, data in files.items():
            z.writestr(entry, data)
    return path


def roster(rows):
    return "\n".join([HEADER, FILLER] + rows) + "\n"


def main():
    os.makedirs(OUT, exist_ok=True)
    p = load_sample_photos()  # keys "1001".."1012"
    filler_photo = {"photos/9000.jpg": p["1011"]}

    # Lookup fixture: shared full name, shared last name, shared first name, shared ID prefix.
    write_zip("roster_lookup.zip", {
        "roster.csv": roster([
            "2001,Jordan,Lee,jordan.lee1@university.edu,CS101-A,",
            "2002,Jordan,Lee,jordan.lee2@university.edu,CS101-B,",
            "2003,Maria,Smith,maria.smith@university.edu,CS101-A,",
            "2004,Sam,Smith,sam.smith@university.edu,CS101-C,",
            "2005,Maria,Garcia,maria.garcia@university.edu,CS101-B,",
        ]),
        "photos/2001.jpg": p["1001"], "photos/2002.jpg": p["1002"],
        "photos/2003.jpg": p["1003"], "photos/2004.jpg": p["1004"],
        "photos/2005.jpg": p["1005"], **filler_photo,
    })

    # Rows missing required fields, plus a duplicate Student_ID (3101; the first row must win).
    write_zip("roster_bad_rows.zip", {
        "roster.csv": roster([
            "3101,Cara,Good,cara.good@university.edu,CS101-A,",
            "3102,Carl,,carl.blank@university.edu,CS101-A,",
            "3103,Dana",
            "3104,Drew,Good,drew.good@university.edu,CS101-B,",
            "3101,Cara,Duplicate,cara.duplicate@university.edu,CS101-C,",
        ]),
        "photos/3101.jpg": p["1001"], "photos/3102.jpg": p["1002"],
        "photos/3103.jpg": p["1003"], "photos/3104.jpg": p["1004"], **filler_photo,
    })

    # Photo matching: 3202 has no photo, photos/3299.jpg has no student.
    write_zip("roster_photos.zip", {
        "roster.csv": roster([
            "3201,Erin,Photo,erin.photo@university.edu,CS101-A,",
            "3202,Eli,Nophoto,eli.nophoto@university.edu,CS101-B,",
        ]),
        "photos/3201.jpg": p["1001"], "photos/3299.jpg": p["1002"], **filler_photo,
    })

    # Section numbers and Accommodation_Flags.
    write_zip("roster_meta.zip", {
        "roster.csv": roster([
            "3301,Eve,Adams,eve.adams@university.edu,CS101-A,",
            "3302,Finn,Baker,finn.baker@university.edu,CS101-B,NO_FACE_PICTURE",
            "3303,Gia,Chen,gia.chen@university.edu,CS101-C,EXTRA_TIME;NO_FACE_PICTURE",
        ]),
        "photos/3301.jpg": p["1001"], "photos/3302.jpg": p["1002"],
        "photos/3303.jpg": p["1003"], **filler_photo,
    })

    # A quoted field that contains a comma.
    write_zip("roster_quoted.zip", {
        "roster.csv": roster([
            '3401,Hal,"Smith, Jr.",hal.smith@university.edu,CS101-A,',
            "3402,Ivy,Plain,ivy.plain@university.edu,CS101-B,",
        ]),
        "photos/3401.jpg": p["1001"], "photos/3402.jpg": p["1002"], **filler_photo,
    })

    # Re-import of the sample course: 1003 changes name and email, 1013 is new.
    write_zip("roster_reimport.zip", {
        "roster.csv": roster([
            "1003,Charles,Brown,charles.brown@university.edu,CS101-A,",
            "1013,Lena,Novak,lena.novak@university.edu,CS101-C,",
        ]),
        "photos/1003.jpg": p["1003"], "photos/1013.jpg": p["1005"], **filler_photo,
    })

    # roster.json instead of roster.csv.
    records = [
        {"Student_ID": "9000", "First_Name": "Filler", "Last_Name": "Row",
         "Email": "filler.row@university.edu", "Section_Number": "CS101-Z", "Accommodation_Flags": ""},
        {"Student_ID": "3501", "First_Name": "Jade", "Last_Name": "Json",
         "Email": "jade.json@university.edu", "Section_Number": "CS101-A", "Accommodation_Flags": ""},
        {"Student_ID": "3502", "First_Name": "Kurt", "Last_Name": "Json",
         "Email": "kurt.json@university.edu", "Section_Number": "CS101-B", "Accommodation_Flags": ""},
    ]
    write_zip("roster_json.zip", {
        "roster.json": json.dumps(records, indent=2),
        "photos/3501.jpg": p["1001"], "photos/3502.jpg": p["1002"], **filler_photo,
    })

    # ZIP with photos but no roster file.
    write_zip("roster_no_csv.zip", {"photos/3601.jpg": p["1001"]})

    # A text file with a .zip extension.
    with open(os.path.join(OUT, "not_a_zip.zip"), "w") as f:
        f.write("This is a plain text file, not a ZIP archive.\n")

    # A zero-byte capture file.
    open(os.path.join(OUT, "empty_capture.jpg"), "wb").close()

    print("Fixtures written to", OUT)
    for name in sorted(os.listdir(OUT)):
        print("  ", name)


if __name__ == "__main__":
    main()
