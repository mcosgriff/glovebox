# Volkswagen Jetta 1.4T, 2018 (Mk6)

How `app/src/main/assets/known-schedules/volkswagen-jetta-2018-1.4t.json` was made. The rules it follows are in
[known-schedules.md](../known-schedules.md). It is the [2018 Jetta's list](volkswagen-jetta-2018.md), whose page
says how the card is read, with the 1.4L's two belt checks added.

Source: the same card, `2019/MC-10168646-0001`, revised 11/26/2019, page 2, "Additional Maintenance Items".

- **Why a list of its own.** The card marks two rows "(*1.4L Jetta only)", which the 1.8T and the GLI's 2.0T don't
  have. So the list has `"engine": { "label": "1.4T", "displacementL": 1.4 }`. The [2018 Jetta list](volkswagen-jetta-2018.md)
  has no engine and is the one for every other 2018 Jetta (a 1.4T vehicle takes this one, by its engine's size).
- **The belt checks are reminders** (the owner's ruling of 2026-10-31, #551, B): "Coolant pump toothed belt: Check"
  and "Timing belt: Check", "At 150,000 miles, then every 20,000 miles (*1.4L Jetta only)". They are inspections, but
  both start past the grid's end (120,000), so the table can't show them: rule 7's exception. Each is in
  `additional` with `firstAtMiles` 150,000 and every 20,000, no months, no `service` line.
- Every other row, and the reminders, are the 2018 Jetta list's. Both gearbox rows are left out as there.
- **Not covered:** the same as the [2018 Jetta's page](volkswagen-jetta-2018.md).
