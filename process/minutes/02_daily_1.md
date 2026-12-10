# Daily Scrum 1

Date/Time: Wed Dec 9, 2026, 11:20 PM – 11:35 PM
Attendees: Krivan, Samved, Adam, Abdullah

## Status
- Samved: Completed T-1. Cause: in ZipService.importRosterZip the Files.exists check was commented out and replaced with an unconditional `if (true) throw new FileNotFoundException(...)`, so every import failed with "Roster ZIP file not found". Fix: removed the always-throw and restored the Files.exists check. sample_usb/roster.zip now imports, and a missing file still shows the error. Documented as TC-ICU-ROSTER-001.
- Samved: While retesting, found that only 3 of the 4 students in roster.csv were imported. Logged as a new defect, to get its own test case under T-2.
- Krivan: Reviewed the fix and the test case with Samved. Agreed to use it as the team format for test cases and results. Starting T-4 (OCS Export).
- Adam: Starting T-7 (Lookup).
- Abdullah: Starting T-8 (Live-Capture Image Retry).
- Blockers: none. Testing is unblocked.

## Actions
- T-1 marked Completed
- T-2, T-4, T-7, T-8 moved to In progress
- Test case ID format agreed: TC-ICU-<AREA>-<NNN> (e.g. TC-ICU-ROSTER-001)
- Samved to write TC-ICU-ROSTER-002 for the 3-of-4 import defect
