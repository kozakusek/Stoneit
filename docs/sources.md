# Habit tracker: design decisions and sources

Dec 30, 2026

The app succeeds when a person no longer needs it. Retention is not a goal, so support is designed to fade and habits are designed to leave the list.

The evidence is strongest for recording progress, for tying a habit to an existing routine, and for not resetting anything after a missed day. It is weakest for colour, where studies are small and disagree.

Two parts of the design came directly from the research. New habits start from a routine (“right after dinner”) with reminders off, and any reminder the person adds can fade out on a schedule they choose.

Cutting something down has its own mechanism. Building a habit relies on a routine that triggers it, while cutting down relies on noticing the moment and having something else to do.

No ADHD-specific study was read for this document. The ADHD choices rest on W3C cognitive accessibility guidance and need testing with people who have ADHD.

## Making the app unnecessary

| Decision in the design | What was found | Source | Strength |
| --- | --- | --- | --- |
| “Let it fade” lowers one habit’s reminders step by step, at a pace the person picks | Fading reminders led to greater habit strength than the alternatives tested | [Reinsch et al. 2025](https://aisel.aisnet.org/amcis2025/health_it/sig_health/5) | Weak: pilot with 18 people |
| Fading is offered, never automatic. It can be stopped or reversed | Product judgement: the person controls all reminders | None | Judgement |
| One question every four weeks: “Do you go for a walk without having to think about it?” | Each of four single questions on automaticity held up as a valid measure, across 16 datasets and 16,838 people | [Single-item automaticity study](https://openresearch.surrey.ac.uk/permalink/44SUR_INST/15d8lgh/alma99920766302346) | Good. The app’s own wording is untested |
| The question decides, not a count of days | Time to plateau ranged from 18 to 254 days | [Lally et al. 2010](https://core.ac.uk/download/70653523.pdf) | Moderate |
| Before a habit leaves for good, it rests for four weeks without list or reminders. One question follows | People who stopped using a habit app often dropped the behaviours too | [Renfree et al. 2016](https://core.ac.uk/download/79500911.pdf) | Weak to moderate: 16 interviews, partly explained by life events |
| A resting or finished habit comes back in one tap with its record | Follows from the same finding | [Renfree et al. 2016](https://core.ac.uk/download/79500911.pdf) | Reasoned |
| “After dinner, read” is saved as a when-then plan | Plans of this form improved goal attainment, with a medium-to-large effect (d = 0.65) across 94 tests | [Gollwitzer and Sheeran 2006](https://kops.uni-konstanz.de/entities/publication/2e749bfb-8533-437c-8203-7e788c910c5f) | Strong: meta-analysis |

The four-week lengths for the question and the rest period are judgement. No study read here sets them.

## Cutting something down

| Decision in the design | What was found | Source | Strength |
| --- | --- | --- | --- |
| “I want one now” is the main button, so noticing comes before the act | Watching for slips was the most effective way people controlled strong habits in daily life. It did not weaken the habit itself | [Quinn et al. 2010](https://journals.sagepub.com/doi/abs/10.1177/0146167209360665) | Moderate: two diary studies and an experiment |
| The plan names something to do instead: “When I want a coffee after lunch, I make mint tea” | Replacement plans removed the old habit’s head start in the mind. They did not make the new response automatic | [Adriaanse, Gollwitzer et al. 2011](https://pubmed.ncbi.nlm.nih.gov/21317315/) | Moderate: three experiments on thinking, not behaviour |
| The app never writes a plan as “I will not” | Plans of the form “if X, then not Y” rebounded and strengthened the habit, most of all when it was strong | [Adriaanse, van Oosten et al. 2011](https://dare.uva.nl/id/d9aa7eef-508b-49a5-bfb9-630a4e8e8cb8) | Moderate: snacking studies |
| One moment and one swap at a time | Three plans at once did not reduce snacking. One plan did, but so did simply thinking of alternatives | [Verhoeven et al. 2013, summary](https://bps.org.uk/research-digest/less-more-when-it-comes-beating-bad-habits) | Weak: 63 young women |
| An optional ten-second pause with “Not this time” listed first | People turned back in 36% of attempts to open a chosen app. The option to back out helped most and the delay helped too | [Grüning et al. 2023](https://pmc.ncbi.nlm.nih.gov/articles/PMC9974409) | Moderate: 280 people, phone apps only |
| No motivational text during the pause | The message asking people to reflect had no effect | [Grüning et al. 2023](https://biomed.reviewer.ly/app/publication/acca04da-db72-4607-9e12-26ab2530c8f3) | Moderate |
| Passing a limit is stated as a fact, beside the days that went well | People who broke their own drinking limit felt more guilt the next morning. The authors suggest guilt can lead to more drinking | [Muraven et al., APA summary](https://www.apa.org/monitor/oct05/limit) | Moderate for guilt, disputed for what follows |
| Setting a limit and recording against it is the core | An alcohol app built on goals and tracking showed no clear effect in its main analysis (0.98 units a week less, not significant). Another planned analysis found 2 units less | [Oldham et al. 2024](https://pmc.ncbi.nlm.nih.gov/articles/PMC11056393) | Mixed: 5,602 people |
| The closing question asks about the pull, not about automatic behaviour. The plan stays one tap away | Old habit associations may remain after the behaviour stops | [Gardner and Lally](https://discovery-pp.ucl.ac.uk/10123713/1/Lally_Breaking%20habits%20or%20breaking%20habitual%20behaviours%20ACCEPTED.pdf) | Moderate: review of qualitative studies |
| Every plan for cutting down carries a short reminder to ask a doctor. It never stops anyone saving | Stopping suddenly can be very dangerous for someone dependent on alcohol | [NHS](https://www.nhs.uk/conditions/Alcohol-misuse) | Clinical guidance |
| People can set a limit on anything. The app blocks nothing | Product judgement: blocking adds complexity and may put people off | None | Judgement |

Step sizes, the ten-second pause and the four-week rest are judgement. No study read here compares them for everyday habits.

## Motivation and habit

| Decision in the design | What was found | Source | Strength |
| --- | --- | --- | --- |
| Recording is one tap, from the app, a widget or a notification | Prompting people to monitor progress improved goal attainment across 138 randomised studies. Effects were larger when progress was physically recorded | [Harkin et al. 2016](https://eprints.whiterose.ac.uk/id/eprint/87431/) | Strong: meta-analysis |
| New habits ask “Right after what?” before offering a reminder | Event-based cues increased automaticity. Reminders helped repetition but hindered habit development | [Stawarz et al. 2015](https://discovery.ucl.ac.uk/id/eprint/1468224/) | Moderate: one 4-week study |
| Suggested cues are routines, such as waking or dinner | Participants picked situations rather than clock times, because times need active monitoring | [Lally et al. 2010](https://core.ac.uk/download/70653523.pdf) | Moderate |
| A missed day changes nothing already recorded | One missed opportunity did not materially affect habit formation. Time to plateau had a median of 66 days and a range of 18 to 254 | [Lally et al. 2010](https://core.ac.uk/download/70653523.pdf) | Moderate: 39 of 96 people gave a good curve fit |
| No streak counter anywhere | Showing a broken streak lowered later engagement, whatever the person had actually done. Intact streaks do raise engagement, so the app gives that up | [Silverman and Barasch 2023](https://udspace.udel.edu/items/42ce576b-8e1f-429a-8541-e29e48dbcfbb) | Good: seven studies |
| No points, badges or confetti. Feedback states facts, such as “4 of 6 today” | Tangible and expected rewards undermined intrinsic motivation across 128 studies. Positive feedback raised it | [Deci, Koestner and Ryan 1999](https://pubmed.ncbi.nlm.nih.gov/10589297/) | Strong, though the reward findings have been disputed. Badges in an app are an extrapolation |
| Progress can be shared with chosen people | Monitoring worked better when outcomes were reported or made public | [Harkin et al. 2016](https://eprints.whiterose.ac.uk/id/eprint/87431/) | Strong for reporting, untested for this format |
| Sharing starts as private for each habit, with no ranking | Product judgement, to respect privacy and avoid comparison | None | Judgement |
| Every reminder is the person’s choice. Reminders due together are grouped, with a suggested limit of three a day that can be changed or removed | Batching all phone notifications into three deliveries improved mood, attention and sense of control. Receiving none raised anxiety | [Fitz et al. 2019](https://scholars.duke.edu/publication/1402953) | Moderate: 237 people, all apps rather than one |

## Colour and shape

| Decision in the design | What was found | Source | Strength |
| --- | --- | --- | --- |
| Muted colours, with stronger colour only on what has been recorded | More saturated colours were linked to higher arousal in both studies | [Wilms and Oberfeld 2018](https://pubmed.ncbi.nlm.nih.gov/28612080/), [Valdez and Mehrabian 1994](https://pubmed.ncbi.nlm.nih.gov/7996122/) | Moderate for saturation. The two studies disagree on brightness |
| No yellow | Autistic boys preferred yellow less, and green and brown more, than other boys | [Grandgeorge and Masataka 2016](https://pmc.ncbi.nlm.nih.gov/articles/PMC5179595) | Weak: 29 autistic boys, France only |
| Blue for building up, sand for keeping under a limit | Blue with orange is among the safest pairs for colour-blind readers | [Datawrapper guide](https://www.datawrapper.de/blog/colorblindness-part2) | Good practice |
| Goals are round stones and limits are upright blocks. Done is filled, not done is hollow | Colour should never carry information alone | [Okabe and Ito](https://jfly.uni-koeln.de/color/) | Good practice. Needed here: the blue and sand have almost the same lightness |
| No red for a missed day or a passed limit | Product judgement, consistent with the broken-streak findings | None | Judgement |
| Rounded shapes throughout | People preferred curved objects to sharp-angled ones | [Bar and Neta 2006](https://pubmed.ncbi.nlm.nih.gov/16913943/) | Moderate. It shows preference, not calm |

Text contrast in both themes measures between 5.7:1 and 14.1:1. The usual accessibility minimum is 4.5:1.

## Layout and motion

| Decision in the design | What was found | Source | Strength |
| --- | --- | --- | --- |
| Three animations, each started by a tap. Nothing loops or moves by itself | Irrelevant animation made tasks more demanding, and autistic users were more distracted or annoyed | [Uitdenbogerd et al. 2022](https://arxiv.org/abs/2211.11993v1) | Moderate. It tested irrelevant animation, not feedback after a tap |
| Android’s “Remove animations” setting is respected | Follows from the same finding | [Uitdenbogerd et al. 2022](https://arxiv.org/abs/2211.11993v1) | Reasoned |
| Rows keep their place when a habit is done | People with cognitive disabilities often need predictable behaviour | [W3C cognitive accessibility draft](https://www.w3.org/TR/2020/WD-coga-usable-20201211/Overview.html) | Guidance |
| Evening check-in asks one question at a time, only about what is missing | W3C patterns: avoid too much content, limit interruptions | [W3C, Making Content Usable](https://www.w3.org/TR/coga-usable/) | Guidance |
| Every entry can be undone at once and edited later | W3C pattern: make it easy to undo errors | [W3C, Making Content Usable](https://www.w3.org/TR/coga-usable/) | Guidance |
| Every icon has a name beside or below it, except the obvious plus, pencil, back and close | W3C pattern: use icons that help the user | [W3C, Making Content Usable](https://www.w3.org/TR/coga-usable/) | Guidance |

## Proportion and a human hand

The layout does not use the golden ratio, because studies do not support it as a rule. The hand-drawn look is limited to stones, icons, marks and headings. Controls and layout stay regular.

| Decision in the design | What was found | Source | Strength |
| --- | --- | --- | --- |
| Spacing and type follow clear steps, not 1.618 | Three experiments with triangles found no preference for the golden ratio. More compact shapes were preferred | [Golden ratio and triangles, 2012](https://pmc.ncbi.nlm.nih.gov/articles/PMC3485848) | Moderate: 128 students, triangles only. Results with rectangles are mixed |
| Screens keep a familiar structure | Simple and familiar websites were judged most appealing, within a fraction of a second | [Tuch et al. 2012](https://research.google/pubs/pub38315/) | Good, for websites |
| Corners differ by role, and most boxes around lists are gone | One corner size on everything and a card for every item are listed as signs of AI-made design | [Codex Design guide](https://codexdesign.io/guides/ai-ui-design-tells), [Noqode](https://www.noqode.fr/en/blog/design-ia-generique) | Designer opinion |
| Icons, stones and rules are drawn unevenly, with open lines and colour that slips outside the outline | Handmade style is marked by uneven line weight, incomplete paths and imperfect fills. Warmth that hides what a product is undermines trust | [Nielsen Norman Group](https://nngroup.com/articles/handmade-designs) | Expert opinion |
| Headings use Shantell Sans. All other text stays in Atkinson Hyperlegible, and a “Plain headings” switch uses it for headings too | The typeface is based on the handwriting of Shantell Martin, a dyslexic artist who wanted easy, playful reading | [Story of Shantell Sans](https://material.io/blog/shantell-martin-variable-font) | Origin only. No reading study was found |

## Control for the person using it

| Decision in the design | What was found | Source | Strength |
| --- | --- | --- | --- |
| Three usual times first, then a clock for any time | People with ADHD valued a limited set of options, and some also wanted finer control | [FocusView](https://arxiv.org/pdf/2511.01248), [earlier version](https://arxiv.org/pdf/2507.13309) | Weak: a video tool, not a habit app |
| Six kinds of custom schedule, each shown on a calendar before saving | Product judgement: showing the resulting days avoids surprises | None | Judgement |
| “Edit or remove entries” sits on the main screen. A removed entry stays in place with “Put back” | W3C pattern: make it easy to undo errors | [W3C, Making Content Usable](https://www.w3.org/TR/coga-usable/) | Guidance |
| Personal settings sit on one screen with a live preview | Same reasoning as the limited set of options | [FocusView](https://arxiv.org/pdf/2511.01248) | Reasoned |

## Technical limits

| Need | Approach | Why |
| --- | --- | --- |
| Backup to Google Drive | Save a backup file through Android’s own file picker, where Drive appears as a place to save | [Drive API terms](https://developers.google.com/drive/api/terms) require Google’s written consent for app backups. The [file picker](https://developer.android.com/guide/topics/providers/document-provider) needs no Drive API and also works with other clouds |
| Moving to a new phone | Android Auto Backup, on by default | [Free, up to 25 MB per app, and end-to-end encrypted from Android 9](https://developer.android.com/identity/data/autobackup) with a screen lock. It keeps only the latest copy |
| Sharing without a server | Nearby Connections when phones are close, an encrypted file sent through any messenger when they are not | [Nearby Connections](https://developers.google.com/nearby/connections/overview) works offline and is encrypted, but only between devices near each other. Live syncing at a distance would need some server |
| Reminders at an exact time | Approximate by default. Ask for the exact-alarm permission only when a habit has set times | [Exact alarms are denied by default](https://developer.android.com/about/versions/14/changes/schedule-exact-alarms) for most new apps since Android 14 |

## What to test with people

- [ ] Do people with ADHD keep recording after two weeks without a streak?
- [ ] Do autistic users find the settling stone pleasant, neutral or distracting?
- [ ] Can people with colour blindness tell a goal from a limit at a glance?
- [ ] Does the growing pile of stones start to feel like a score to protect?
- [ ] Is a habit still going three months after it left the app?
- [ ] Do people answer the monthly question honestly, or to please the app?
- [ ] Do people still open the app before the coffee after a month, or only record it afterwards?
- [ ] Does the pause feel helpful or like being told off?
- [ ] Are the hand-drawn headings easy to read for people with dyslexia, low vision or autism?
- [ ] Can people find how to remove a wrong entry without help?

## How the sources were read

Stawarz, Lally, Silverman, Grandgeorge and Renfree were read from their paper or repository page. The other studies were read as abstracts, and the W3C patterns by name from the document’s contents list.
