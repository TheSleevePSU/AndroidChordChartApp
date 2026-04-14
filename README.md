# Chord Chart App

An Android app for musicians to display chord charts on stage. Designed to be placed on the floor or a music stand — the sole UX goal is **maximum readability at a glance**: the largest possible font, pure black-and-white contrast, and dead-simple navigation with one hand (or a foot).

## Features

### Chord Chart Display
- Reads `.md` (Markdown) chord chart files from a folder on your device
- Auto-sizes chord text to fill the screen — a two-chord song gets a massive font, a ten-section song gets a smaller one
- Title and section headings (Verse, Chorus, etc.) render at a fixed, configurable size so only the chords themselves resize
- Pure black background / white text in dark mode; pure white / black in light mode — no grays in the critical reading path
- Falls back to vertical scrolling if a song is too long to fit at the minimum font size

### Navigation
- **Swipe left/right** to move between songs
- **Tap the left or right third** of the center half of the screen to navigate (the top and bottom quarters of the screen are intentional dead zones to prevent accidental navigation)
- **3-dot menu** (top-right corner) → Open Folder / Settings
- **Queue button** (bottom-right corner) → full song list and set list selector

### Song Queue & Set Lists
- All `.md` song files in the selected folder load alphabetically by default
- Files named `setlist_*.md` are treated as set lists — plain text files with one song name per line
- Tap a set list in the queue to reorder songs to match it
- Tap "All Songs (alphabetical)" to clear the active set list
- Current song position persists across app restarts

### Settings
- **Dark mode** toggle
- **Label font size** — fixed size for song title and section headings (default 14sp)
- **Chord font minimum / maximum** — bounds for the auto-sizing algorithm
- **Font choice** — System Default, Serif, Monospace, or Sans-Serif, each with a live chord preview

---

## Song File Format

Songs are plain Markdown files (`.md`). The parser understands:

```markdown
# Song Title

## Verse
D A Bm G

## Pre-Chorus
F#m D G E

## Chorus
A D E D

## Bridge
Bm G D A
```

- `# Title` — song title (H1)
- `## Section Name` — section heading (H2): Verse, Chorus, Bridge, etc.
- Any other non-blank line — chord tokens, space-separated

Chords on multiple lines within a section are joined with a space. Tokens like `Emadd9` and `Bb/D` are never split across lines.

### Set List Files

A set list is a `.md` file whose name starts with `setlist_`:

```
setlist_friday_night.md
setlist_acoustic_set.md
```

Contents are one song name per line (matching the `# Title` from each song file, or the filename without `.md` if no title is present):

```
With Or Without You
Africa
Turn the Page
Welcome to Paradise
```

---

## Getting Started

1. Install the APK on your Android device (min SDK 26 / Android 8.0)
2. Open the app — you'll see an empty state with instructions
3. Tap the **3-dot menu → Open Folder** and select the folder containing your `.md` chord chart files
4. The app loads all songs and displays the first one
5. Swipe or tap to navigate

The selected folder and your last song position are remembered across restarts. Folder access uses Android's Storage Access Framework (SAF), so no storage permissions are required on Android 9+.

---

## Building from Source

### Prerequisites
- Android Studio Meerkat or newer
- Android SDK 35
- JDK 17 (bundled with Android Studio)

### Build

```bash
./gradlew assembleDebug
```

The APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

### Install via ADB

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin |
| UI | Jetpack Compose + Material3 |
| Architecture | MVVM (`AndroidViewModel` + `StateFlow`) |
| Persistence | DataStore Preferences |
| File access | Android SAF (`ACTION_OPEN_DOCUMENT_TREE`) |
| Font sizing | `SubcomposeLayout` binary search (8 iterations, <1sp resolution) |
| Chord wrapping | `FlowRow` + `softWrap = false` per token |
| Build system | Gradle Kotlin DSL + version catalog |
| Min SDK | 26 (Android 8.0) |
| Target SDK | 35 |

---

## Project Structure

```
app/src/main/java/com/chordchart/app/
├── MainActivity.kt                  # Fullscreen immersive mode setup
├── data/
│   ├── model/
│   │   ├── Song.kt                  # Song + SongSection data classes
│   │   └── AppSettings.kt           # Settings model + FontChoice enum
│   ├── parser/
│   │   └── ChordChartParser.kt      # Pure Kotlin markdown parser (unit-tested)
│   ├── repository/
│   │   └── SongRepository.kt        # SAF folder traversal, set list application
│   └── datastore/
│       └── SettingsDataStore.kt     # DataStore Preferences read/write
├── viewmodel/
│   └── MainViewModel.kt             # StateFlows, navigation, folder selection
└── ui/
    ├── AppRoot.kt                   # Theme wrapper + SAF launcher
    ├── theme/
    │   └── ChordChartTheme.kt       # Pure black/white color schemes
    ├── screen/
    │   ├── ChordChartScreen.kt      # Gestures, menu, queue button
    │   ├── SettingsScreen.kt        # Settings UI
    │   └── EmptyState.kt            # No-folder placeholder
    └── component/
        ├── ChordChartContent.kt     # SubcomposeLayout font binary search
        ├── ChordLine.kt             # FlowRow chord token layout
        └── SongQueueSheet.kt        # Bottom sheet song/set list picker
```

---

## License

MIT
