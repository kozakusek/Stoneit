# Stoneit: app design

Dec 30, 2026

Stoneit is a calm Android habit app that works offline and aims to stop being needed. Every habit recorded adds a stone, which is where the name comes from. A trademark check is still to be done.

## Principles

- **Success is leaving.** Support fades as a habit settles. Retention is not a goal.
- **Recording takes one tap.** Everything recorded can be edited, removed or put back.
- **The person decides.** Every reminder, limit and schedule is theirs to change. The app blocks nothing.
- **Facts, not judgement.** No streaks, points, badges, confetti or red warnings.
- **Private by default.** No account and no server. Version 1 does not ask for internet access.
- **Calm and predictable.** Rows keep their place, and nothing moves unless it was tapped.

The evidence behind each choice is in the companion document, [design decisions and sources](sources.md). The [screens](screens/) are pictures of a [working prototype](prototype/).

## Similar apps

| App | What it shares | How Stoneit differs |
| --- | --- | --- |
| [Cairn: Gentle Habit Tracker](https://play.google.com/store/apps/details?id=com.shorb.cairn), Android | Stones for each recording, no punishment for missed days, limits, friends | Reminders that fade, a check that the habit runs alone, a plan for cutting down |
| [Outgrow](https://outgrowit.app/), iPhone | No streaks, weaning, graduating from the app | Android, no AI coach, custom schedules, cutting down |

## What ships when

The first version has to be good at recording a day and at reminding on the person’s terms. Everything that needs weeks of data, or a second person, comes after.

| Version | Contents |
| --- | --- |
| 1 | Today, one-tap recording, notes, editing and removing. Groups, icons, all schedules including custom ones. Reminders with start and end of day. Habit details and a weekly look back. Home screen widget. Light and dark. Make it yours. Save a copy to a file and restore it. |
| 2 | Reminders that fade, the four-week question, the trial without the app, “On their own”, “Nothing left to track”. The cutting-down mechanism. |
| 3 | Daily backup with a passphrase. Move to a new phone nearby. Sharing with chosen people, nearby or by an encrypted file. |

At-most limits work in version 1 as an ordinary schedule. Version 2 adds the plan around them: the moment, the swap and the stepping down.

Saving a copy is in version 1 so that nobody can lose their record while the rest is being built.

## Screens

The name in the last column is the artboard file on the [canvas](prototype/).

| Screen | Its one job | Version | Artboard |
| --- | --- | --- | --- |
| Today | Record what happened with one tap | 1 | Main, TodayDark |
| Edit or remove entries | Take back an accidental recording | 1 | TodayEntries |
| Entry sheet | Change the time, add a note, remove | 1 | LogSheet |
| End of day | Ask only about what is missing | 1 | Evening |
| Widget | Record without opening the app | 1 | Widget |
| New habit | Name it, tie it to a moment, choose how often | 1 | NewHabit |
| Clock | Pick any time when the three usual ones don’t fit | 1 | TimePicker |
| Your own schedule | Build and preview an unusual rhythm | 1 | Schedule |
| Habit details | See one habit’s record and correct it | 1 | HabitDetail |
| Look back | See the week across all habits | 1 | LookBack |
| Reminders | Set every reminder rule in one place | 1 | Reminders |
| Make it yours | Change look, text size, progress style, headings | 1 | Customise |
| Fading reminders | See and change how support steps down | 2 | HabitReminder |
| The question | Check whether the habit runs without thinking | 2 | HabitQuestion |
| Four weeks without the app | Try the habit alone | 2 | HabitTrial |
| On their own | Keep finished habits, bring one back | 2 | Settled |
| Nothing left to track | Say goodbye and save the record | 2 | Finished |
| Cut something down | Choose the moment, the swap and the pace | 2 | CutSetup, CutDetail |
| The pause | Ten seconds before recording, if switched on | 2 | CutMoment |
| Over the limit | State the fact, offer to keep or raise the limit | 2 | CutOver |
| Does it still pull at you? | Decide whether the plan can end | 2 | CutQuestion |
| People, Share with | Choose what each person sees, and preview it | 3 | People, ShareWith |
| Backup | Save, restore, move, export | 1 and 3 | Backup |

## Data

Only events are stored. Every count, goal and chart is worked out from them, so an edit or removal can never leave a wrong total behind.

| Record | Fields |
| --- | --- |
| Habit | id, name, icon, group, kind (goal or limit), cue (“right after…”), order, state (active, trying alone, on its own, archived), created |
| Schedule | habit, rule with its numbers and days, start date, end date |
| Entry | id, habit, instant, time zone offset, habit day, note, source (app, widget, notification), created, changed, removed at |
| Reminder | habit, kind (at a time, if not done by), time, days, alert style, fading pace, current step |
| Group | id, name, order |
| Cutting plan (version 2) | habit, moment, swap, start limit, target limit, step size, pace, pause on or off |
| Settings | look, colours, text size, progress style, movement, week start, usual times, day end, quiet hours, daily reminder cap |

### Schedule rules

| Rule | Example |
| --- | --- |
| Set times on chosen days | 08:00 and 20:00, Monday to Friday |
| At least N in a day, week or month | At least 3 walks a week |
| At most N in a day, week or month | At most 3 coffees a day |
| N days after the last time | Water the plants 5 days after last watering |
| Every N days, weeks or months | Every 2 weeks |
| Dates in the month | The 1st, the 15th, the last day |
| A weekday in the month | The second Tuesday, the last Friday |
| On and off | 5 days on, 2 days off |
| Two-week pattern | Week A: Monday and Thursday. Week B: Tuesday |

### Details that are easy to get wrong

- **A changed schedule applies from today.** The old schedule gets an end date, so past weeks are still judged by the rule that applied then.
- **The day can end late.** If “My day ends at” is 03:00, an entry at 01:30 belongs to the day before. The habit day is stored with the entry, so changing the setting later does not move old entries.
- **Travel keeps times as they were lived.** An entry at 14:20 in Warsaw still reads 14:20 after landing in Tokyo.
- **A date that does not exist moves to the last day.** “The 31st” is the 30th in April. The schedule preview shows this.
- **Removed entries can be put back.** They stay marked as removed for 30 days, then are deleted for good.
- **A rule changed in the middle of a week or month judges all of it.** Earlier weeks and months keep the old rule.
- **Only full weeks and months are judged.** A habit started on a Thursday is first judged the week after.
- **“5 days after the last time” is due from the start date** until it is first recorded. Later it stays due until recorded. It has no fixed days, so no day counts as met or missed.
- **Recording on another day does not move planned dates.** The entry is kept, and “every 2 weeks” stays on its dates.
- **Every month from the 31st comes back to the 31st.** After 30 April comes 31 May.
- **Two dates on the same day are one.** In April, “the 30th” and “the last day” ask for one recording.
- **The day ends at midnight** unless changed. Editing the time of an entry works out its day again.
- **Week A is the calendar week that contains the start date.** The day the week starts on is kept with the rule, so changing that setting does not move the pattern.
- **A rule changed and changed back on the same day** keeps its old dates.

## Behaviour

### Recording and removing

1. A tap on a habit saves an entry with the current time.
2. A message offers “Add note” and “Undo” for 10 seconds, or longer if the phone is set to give more time.
3. The entry sheet moves the time by 5 minutes, jumps to now, 15 minutes ago or 1 hour ago, or opens the clock.
4. “Edit or remove entries” is always visible on Today. A removed entry stays in place with “Put back” until the person leaves the screen.
5. The widget and notifications record in the same way and can be undone from Today.

Settled cases:

| Case | Decision |
| --- | --- |
| “3 of 5 recorded” | Counts goals only. A day without coffee must not look unfinished, so limits are left out. The pictures still count coffee. |
| A habit with nothing planned today | The row stays in place and says so. It is not counted, but can be recorded. |
| A weekly or monthly goal | Counted until it is met, and on any day it is recorded. |
| The pile | One stone for each counted goal, up to five. With more goals it keeps five stones and fills in proportion. |
| More than 12 times to show in a row | One stone or block, filled when the number is reached. The text carries the count. |
| Recording more than planned | The row shows the number, such as “3 today, goal met”. |
| Habits without a group | They come first, without a heading. |
| Undo | Marks the entry as removed, like “Remove”. It can still be put back in “Recorded today”. |
| Removed entries | They stay in place, struck through, until “Recorded today” is left. |
| Closing the sheet with the X or Back | Discards the changes. Only “Save” keeps them. A tap outside the sheet does nothing. |
| Time of an entry | Never later than now. The sheet says so when it holds the time back. |
| “1 hour ago” just after midnight | The entry moves to yesterday, and the sheet says which day it counts for. |
| An entry whose time is not changed | Keeps its day, even if “My day ends at” has changed since. |
| The app left open overnight | Today changes by itself when the day ends. |
| Times on screen | Follow the phone’s 12 or 24 hour setting. |

### Reminders

- A new habit starts with a cue (“Right after breakfast”) and its reminder off.
- Each habit can be reminded at a time, or only if it is not done by a time.
- The start of the day is 08:00 and the end is 21:00 until changed. The end-of-day reminder asks only about what is missing, and does not appear if nothing is.
- Reminders due together arrive as one notification.
- The daily cap is set by the person, from 1 to no limit. The app suggests 3.
- Quiet hours hold reminders back, and “Pause until tomorrow” stops them for the day.
- Recording a habit removes its waiting reminder.

### Letting go (version 2)

1. If “Let it fade” is on, the habit gets one reminder fewer per week at each step, until there are none. A step lasts 1, 2 or 4 weeks, as chosen, and can be stopped or reversed.
2. Every four weeks the app asks one question, such as “Do you go for a walk without having to think about it?”
3. The answers lead to keeping the reminder, fading it, or trying four weeks without the app.
4. A habit that holds moves to “On their own”. One tap brings it back.
5. When none are left, the app says so and offers to save the record.

### Cutting down (version 2)

- Setup asks for the moment, the swap, today’s amount and the target. Each step down is confirmed by the person.
- The app blocks no limit and hides no option. One line suggests asking a doctor before cutting down alcohol or medicine.
- The optional pause lasts 10 seconds, with “Not this time” first and “Have it” beside it. Passing is recorded too.
- Going over the limit is shown as a number, with the choice to keep or raise the limit.

### Sharing and backup (version 3)

- Nothing is shared until a person is added and a level is chosen for each habit: Private, Goal only or Progress. Notes are never shared.
- A preview shows exactly what the other person will see.
- Phones sync when they are near each other. For people far away, the app makes an encrypted update file to send in any messenger.
- A backup is one encrypted file, saved wherever the person chooses, including Google Drive. Without the passphrase it cannot be opened, and the app says so before it is set.

## Look and feel

Stones stand for goals and upright blocks for limits. A filled shape is done and a hollow one is not. Shape and fill carry the meaning, so nothing depends on telling two colours apart.

### Icon

The icon is one river pebble with two bands of a paler mineral. It is a single stone, not a stack, because stacked stones are already used by other habit apps. The bands sit off centre so the shape does not read as a pill.

| Part | Colour |
| --- | --- |
| Background | #C9DBE3 |
| Pebble | #2B5E78 |
| Bands | #E8D8C3 |

A one-colour version is included for phones that tint icons to match the wallpaper.

### Colours

| Use | Light | Dark |
| --- | --- | --- |
| Background | #E9EEED | #12191C |
| Panels | #F8FAF9 | #1C262A |
| Text | #1C2B31 | #DDE6E7 |
| Secondary text | #4C5F67 | #A3B4BA |
| Lines | #B9C6C8 | #3F5057 |
| Goals, main buttons | #2B5E78 | #8DBDD4 |
| Text on goals | #FFFFFF | #0E222B |
| Quiet goal fill | #C9DBE3 | #233F4C |
| Limits | #8F5A24 | #D8AB7C |
| Text on limits | #FFFFFF | #2A1B0B |
| Quiet limit fill | #E8D8C3 | #43352A |

The lowest text contrast is 5.7 to 1 in light and 7.2 to 1 in dark, measured across all three colour sets. The Violet and Graphite sets are in the Make it yours artboard. The app does not take colours from the wallpaper, because that could make goals and limits look alike.

### Type, shape and size

- Headings use Shantell Sans, a handwritten face. “Plain headings” changes them to Atkinson Hyperlegible Next, which is used everywhere else. Both fonts ship inside the app.
- Text is 15 to 18 for reading, 20 for groups, 28 for page titles and 38 for main titles. All of it grows with the phone’s text size.
- Corners are slightly uneven, as if cut by hand. Buttons use 13, 18, 14 and 20. Choices use 9, 13, 10 and 14. Panels use 8, 11, 9 and 12.
- Everything that can be tapped is at least 48 high and wide.

### Movement

| Movement | Time | Meaning |
| --- | --- | --- |
| Settle | 360 ms | It was recorded |
| Fill | 200 ms | The goal is met |
| Rise | 240 ms | There is something to act on |

Movement only follows a tap. With “Remove animations” on in Android, or movement off in the app, changes are instant.

### Words

Short, plain and factual. “2 of 6 today”, not “Keep going!”. A missed day is never mentioned unless the person looks for it.

## Technical choices

| Area | Choice | Why |
| --- | --- | --- |
| Language and screens | Kotlin with Jetpack Compose, Compose libraries [2026.12.00](https://developer.android.com/develop/ui/compose/bom) | The current stable set, and it follows system text size and theme |
| Android versions | Target 36, minimum 26. Build with the newest SDK that the Compose libraries ask for | [Google Play requires 36](https://support.google.com/googleplay/android-developer/answer/11926878) for new apps. 26 is where adaptive icons and notification channels begin |
| Storage | [Room 3](https://developer.android.com/jetpack/androidx/releases/room3), stable 3.0.3, with [KSP](https://github.com/google/ksp) 2.3.16 while building | A plain database on the phone, with checked queries and upgrades. KSP writes the database code and is not part of the app |
| Settings | DataStore | Small and safe to read while the app draws |
| Widget | [Glance](https://developer.android.com/jetpack/androidx/releases/glance), stable 1.2.0 | Same way of building as the app |
| Reminders | AlarmManager, approximate by default | Exact alarms are off by default since Android 14. The app asks for them only when a habit has a set time |
| Saving a copy | Android’s file picker | Drive appears there if installed, and no Google account link is needed |
| Phone’s own backup | On, with the database included | Moves to a new phone without setup |
| Nearby sync (version 3) | Nearby Connections | Works offline, but needs Google Play services |

### Rules for the code

- One app module, split into packages: data, schedule, reminders, ui, widget. More modules only when building becomes slow.
- The schedule and counting code is plain Kotlin with no Android in it, so it can be tested quickly and thoroughly.
- No internet permission in versions 1 and 2. This is checked by a test.
- No analytics, no crash reporting service, no ads.
- Reminders are set again after a restart, a time change, a time zone change and an app update.
- Every database change ships with an upgrade test.
- All text lives in resources from the first day, so Polish and English can ship together.

## Build order for version 1

Each step ends with something that runs on a phone.

1. **Base.** Project, icon, light and dark colours, fonts, one empty Today screen.
2. **Data and schedules.** Database, all schedule rules, counting, tests for every rule in the table above.
3. **Recording.** Today, one tap, Undo, Add note, entry sheet, edit or remove entries.
4. **Adding habits.** New habit, groups, icons, clock, custom schedule with preview.
5. **Reminders.** Per habit, start and end of day, quiet hours, cap, pause, notification buttons.
6. **Looking back.** Habit details and the weekly view.
7. **Make it yours.** Every option on that screen, including plain headings.
8. **Widget and saving a copy.** Record from the home screen, save to a file, restore.
9. **Try it with people.** At least five, including people with ADHD, autistic people and people who are colour blind.

## Open questions

- [ ] Is the name Stoneit free to use as a trademark? A German IT company is called Stone-IT, and a puzzle game is called Stone it! Check before the first Google Play release, because the package name can’t change after that.
- [ ] Free, paid once or open source? This decides the licence and the store listing.
- [ ] Is sending an update file good enough for friends far away, or is a small server acceptable in version 3?
- [ ] Should the doctor line also mention food?
- [ ] Which languages ship first? Polish and English are assumed.
