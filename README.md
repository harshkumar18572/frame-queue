# Frame Queue

A wedding photographer is ready for the parents' portrait, but one parent is away. **Hold group** keeps that photo on the list and shows the next available group. When the parent returns, the helper can call the group back without losing track of finished photos.

![Parents on hold and cousins next](hold.png)

## Try it in 30 seconds

1. Run `FrameApp`. The demo starts with the couple and parents.
2. Click **Hold group**. Call the cousins and click **Photo taken** after their portrait.
3. Friends are next. Before calling them, select **Couple + parents** in the dropdown and click **Group is back**. The parents have priority again.
4. Click **Photo taken** for the parents and then for Friends. Check **3 of 3 taken**.
5. Try **Undo last photo** if a shot needs a retake. **Load demo** starts over.

![Parents return to the front after the cousins' portrait](returned.png)

Both images were captured off-screen from the running Swing panel using synthetic labels.

For a new session, click **New list**, then enter each group in priority order using **Add group** or Enter. Use short, unique labels such as Team A. The dropdown lists groups on hold. If every remaining group is waiting, find one of them before continuing.

## Setup

Extract the ZIP and open the folder containing this README in IntelliJ IDEA. Select JDK 21 as the Project SDK. Run the main method in `src/FrameApp.java`. If IntelliJ does not detect the source folder, mark `src` as Sources Root. For tests, run FrameTest with the project folder as its working directory. Only the standard JDK is required.

From the project folder, compile and test, then launch the window on a graphical desktop.

```sh
javac -Xlint:all -Werror -d out src/ShotList.java src/FrameApp.java src/FrameTest.java
java -Djava.awt.headless=true -cp out FrameTest
java -cp out FrameApp
```

When only the JDK compiler module is available, use this equivalent compile command instead of the first line.

```sh
java -m jdk.compiler/com.sun.tools.javac.Main -Xlint:all -Werror -d out src/ShotList.java src/FrameApp.java src/FrameTest.java
```

## Read the Java logic

Start with `src/ShotList.java`. An `ArrayList<String>` can grow as the helper adds groups. Three private lists store the original plan, groups waiting for someone and photos taken in capture order. The screen uses methods to change these lists.

1. Add each label to the end of the plan. Ignore case and extra spaces when checking for duplicates.
2. In `nextGroup()`, scan the plan from the beginning. Skip groups already waiting or photographed. Return the first eligible label.
3. For a hold, add the label to the waiting list. For a finished photo, append it to the taken list.
4. Remove a returning group from waiting. Its original position in the plan never changes.
5. If the scan returns null, distinguish an empty plan, an unresolved hold and a finished session.

The three lines in `sample.txt` are the initial groups. The test loads them through the form, follows steps 2–4 above and compares each screen prompt with `expected.txt`.

| Action | Next prompt |
| --- | --- |
| Start | Call Couple + parents |
| Hold group | Call Couple + cousins |
| Photo taken | Call Friends |
| Group is back | Call Couple + parents |
| Photo taken | Call Friends |
| Photo taken | All photos taken |

## Acceptance checks

FrameTest runs 26 checks including the sample and Swing controls.

- A hold must preserve the unfinished portrait and let another group proceed.
- Returning the second of two held groups must release only the selected group.
- If all unfinished groups are held, disable capture and keep the return control available.
- Undo must reopen the last photo in capture order. Adding a group after completion must reopen the plan.
- Reject blanks, duplicate labels, invalid characters and labels over 24 characters without changing the plan. Accept a 24-character label.
- An empty list must never report completion. Reset must restore the sample.

## Limits and cost

This is a single-helper checklist. The helper confirms readiness and capture manually. It cannot inspect photos or detect missing guests. Closing the window, New list and Load demo discard the current session. Use generic labels only. Labels start with an English letter or digit and may also contain spaces, +, &, apostrophes and hyphens.

With n groups, the lists use O(n) space. A full scan or board refresh can take O(n²) time because each contains check can search a list. This is intended for short portrait lists.

## Sources and tradeoffs

- [Adobe wedding photography guide](https://www.adobe.com/creativecloud/photography/hub/guides/wedding-photoshoot-ideas.html) highlights deciding who should appear in each portrait and when they should arrive.
- [Laurie Wilson Photography](https://www.lauriewilsonphotography.com/journal/2023/6/20/the-abcs-of-formal-portraits-on-your-wedding-day) describes ordering family groups to use limited portrait time and prioritizing people who have trouble standing.
- [Wojciech Koza Photography](https://sligo-photographer.com/2026/12/family-photographs-with-the-people-you-choose-a-wedding-group-list-by-name/) describes a helper gathering the next group from a prepared list.
- [Oracle JDK 21 ArrayList](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/ArrayList.html) explains resizing, removal and the cost of list operations.

Moving a missing group to the end is easy, but it loses the original priority. Keeping a separate hold list preserves that priority at the cost of extra lookups. A returning group can change the prompt immediately, so check the displayed group before marking a photo taken.
