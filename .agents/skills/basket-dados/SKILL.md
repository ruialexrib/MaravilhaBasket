---
name: basket-dados
description: Diagnose Excel and JSON exports, imports, backups, recovery and migration of MaravilhaBasket data.
---

Locate export and import operations in the Worker, the file picker in Main.java and the OOXML writer in Workbook.java. Check the README for the format.

- Use synthetic data with accents, XML characters, names beginning with =, repeated names with distinct IDs, empty lists and over 50 trips.
- Check Current list and History, Lisbon times and text values. Keep quantities in item names and never interpret names as formulas.
- Preserve format, version, exportedAt, items and trips, including identifiers, timestamps and states. Validate before writing. Repeated imports must leave existing entries unchanged and create no duplicates.
- Test invalid JSON, cancellation and size limits. Verify that exports exclude codes and sessions. Run Worker tests and build debug after Android changes.
- For an authorised migration, agree on a pause in writes, save private backups of both databases, compare counts and IDs after import and retain the source until validation. D1 backups share the database's failure risks. Additive imports cannot undo changes.
