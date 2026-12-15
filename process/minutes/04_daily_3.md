# Daily Scrum 3

Date/Time: Mon Dec 14, 2026, 9:00 PM – 9:20 PM
Attendees: Krivan, Samved, Adam, Abdullah

## Status
- Adam: Reviewed and approved the test case documentation and the test execution report.
- Krivan and Samved: Completed T-12. Paired on fixing all 19 open defects (D-01 to D-19) in 8 commits on main (db41be7 to 0c37c5a). Retest from a fresh state: 28 of 31 tests pass (was 6 of 31).
- The 3 tests still failing (ROSTER-006 step 3, LOOKUP-002 a/b, LOOKUP-003 a) are NI-01 (roster.json) and NI-02 (full-name lookup), features v0.5 doesn't have. Not defects.
- Known limits: the D-08 evidence package doesn't include per-step times (lookup, capture, decision) since the app doesn't record them. Because of the D-12 fix, MATCH-003 has to run each image in its own session.
- Blockers: none.

## Actions
- T-10, T-11 and T-12 marked Completed
- Final PDFs of both reports to be uploaded to Canvas
- NI-01, NI-02 and the D-08 per-step times to be added to the product backlog at the Sprint Review
- Sprint Review and Retrospective on Tue Dec 15
