# Daily Scrum 2

Date/Time: Sun Dec 13, 2026, 11:00 AM – 11:15 AM
Attendees: Krivan, Samved, Adam, Abdullah

## Status
- Samved: Completed T-2 (Roster Import, 6 cases incl. TC-ICU-ROSTER-002 for the first-row-dropped import defect), T-3 (Student Metadata Import, 2 cases) and T-13 (Image Match, 5 cases). Finished the first draft of the test execution report (T-11).
- Adam: Completed T-7 (Lookup, 6 cases).
- Abdullah: Completed T-8 (Live-Capture Image Retry, 2 cases).
- Krivan: Completed T-4 (OCS Export, 3 cases), T-5 (OCS Evidence Package, 2 cases), T-6 (Manual Override, 3 cases) and T-14 (Session Logs, 2 cases). Compiled all 31 cases into the first draft of the test case documentation (T-10).
- We left out cases for features v0.5 doesn't have (Accommodation_Flags, settable threshold, encryption) and the Wi-Fi case, so there are no System-Wide cases.
- T-9: the 11 extra defects found while running the cases (D-09 to D-19) were written up as defect reports in the execution report.
- Blockers: none.

## Actions
- Added T-13 (Image Match test cases, owner Samved) and T-14 (Session Logs test cases, owner Krivan) to the sprint backlog, since this work was missing from it
- T-2 to T-9, T-13 and T-14 marked Completed
- T-10 and T-11 stay In progress: first drafts done, waiting on PO review and approval
- Adam to review both reports
- Report files will not be committed to the repo. Per course guidance, only the final PDFs go on Canvas. The test fixture scripts in tests/fixtures/ are kept so the team can reproduce the setup
- T-12 (bug fixes, stretch) starts after both reports are approved
