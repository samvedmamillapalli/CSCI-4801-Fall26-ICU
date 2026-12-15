# Product Backlog

| ID | User Story | Done Criteria | Status |
|---|---|---|---|
| PB-1 | As an instructor, I want every defect in ICU v0.5 identified and documented against the approved P2 spec, so that I know where the prototype fails before it is used in real exams. | Test cases written for all features, all tests run, every failure documented, PO reviewed and approved. | Completed |
| PB-2 | As an instructor, I want the documented defects fixed, so that ICU correctly verifies students on exam day. | Each fixed bug's test passes on retest and the fix is merged to main. | Completed |
| PB-3 | As an instructor, I want to import a roster supplied as roster.json, so that I can use either roster format the spec allows. | A roster ZIP with roster.json imports the same as one with roster.csv. TC-ICU-ROSTER-006 step 3 passes. | Not started |
| PB-4 | As a TA, I want to look up a student by full name, so that I can find them without knowing their ID or email. | "First Last" and "Last, First" both find the student. TC-ICU-LOOKUP-002 (a, b) and TC-ICU-LOOKUP-003 (a) pass. | Not started |
| PB-5 | As an OCS reviewer, I want the evidence package to include the lookup, capture and decision times, so that I have the full timeline of a case. | The times are recorded during verification and appear in each case's file in the export ZIP. | Not started |
| PB-6 | As a TA, I want no score shown when a student has no photo on file, so that I'm not misled by a 0.00 score. | The app shows Review with the reason and no score line. | Not started |
