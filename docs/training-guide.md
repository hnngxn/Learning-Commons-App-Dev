# Learning Commons Staff Points — Training Guide

## Verification status

These instructions describe draft integration PR #71, verified locally with
sample data on December 1, 2026. They are ready for teammate acceptance testing;
release, migration approval and the final video are still pending.

## Point rules

- Bonuses increase points; infractions decrease points.
- Always enter the amount as a positive whole number. The event decides the sign.
- Each event has a configured allowed range, displayed on the entry form.
- Staff working in multiple positions or programs share one balance.
- New hires start at 65 points and returning staff at 70 after a confirmed reset.
- The raise threshold is 125 points. The dashboard shows probation at 1–40,
  good standing at 41–124 and termination status at 0 or below.

## Enter, review and submit

1. From Home, choose **Start new entry**.
2. Select the staff member and bonus/infraction event. Confirm the person's position.
3. Enter an amount within the displayed range and the event date.
4. Enter **Additional details** for an infraction, and the **Entered by** name.
5. Choose **Review entry**. Check the staff, event, amount and estimated total.
6. **Back** restores your values for editing. **Submit entry** saves the point entry.
7. The receipt shows a record ID and the saved balance. Refreshing it does not
   submit another adjustment. **Enter another** reopens a form for the same staff member.

Email notifications are not connected. The receipt does not imply an email was sent.

## View balances and history

Home → **Eligibility dashboard** shows real staff totals and status. Use its
name/position/status filters and **Search**. Home → **Event history**, or the
receipt's **View event history**, lists the saved entries and reversal offsets.

## Reverse an incorrect entry

1. Open **Event history** and select **Reverse** beside the incorrect entry.
2. Check the student, position, original points and offset. The current and projected
   totals are displayed; the final total is recalculated when the reversal saves.
3. Enter the required **Reason for reversal** (up to 255 characters).
4. **Cancel** returns to history without changing points. **Reverse this entry** saves.
5. Check **Entry reversed**, then return to history. The original is marked REVERSED
   and its signed offset/reason appears separately. It cannot be reversed a second time.

![Reversal preview with sample data](screenshots/point-reversal.png)

## Semester reset

1. Home → **Semester reset** opens the current staff roster.
2. Select the new semester and year. The last recorded reset is shown when available.
3. Each row defaults to **Returning (70)**. Select **New hire (65)** or
   **Not continuing** where appropriate. Not continuing leaves the balance unchanged.
4. Name/program/position filters apply immediately. Hidden rows retain their choices;
   **Clear** restores the full roster without resetting any choices.
5. Choose **Reset points**. The dialog counts all roster choices, including hidden rows.
6. **Cancel** or Escape closes the dialog without saving. Review the counts and choose
   **Yes, reset … staff** to apply the reset.
7. The saved receipt shows the previous and starting balances for continuing staff.
   Refreshing does not reset them again. A second reset for the same semester is rejected.

![Reset roster with sample data](screenshots/semester-reset.png)

![Reset confirmation with hidden selections included](screenshots/reset-confirmation.png)

## Availability and handoff

Bulk intake and email delivery are separate features and are not demonstrated by
this guide. Do not use an existing database with conflicting migrations for this
integration branch; developers should follow the integration review guide.

The team should follow these steps once more on the accepted release build and
record the final demonstration using sample data. See
[saurav-final-review.md](saurav-final-review.md) for a short demo segment and
current PR/test details.
