# Changes: version 1.2 (code 3) to 1.3 (code 4)

27 December 2026. Compared with commit `30657d5`.

## 1. Game screen (`Game.kt`)

### Bugs fixed
- Guessing correctly did nothing: the game had no ending. There is now a result card with the answer.
- Rotating the phone (or Android closing the app in the background) restarted the game with a new answer. The answer, guesses, typed text and "gave up" state are now kept.
- Weights were shown 10 times too high (Bulbasaur: "69kg" instead of "6.9 kg").
- Heights were written with a fake extra decimal ("0.70m"). They now read "0.7 m".
- The row of seven 50 dp hint cells was wider than many phones. Hints are now two rows of four cells that share the available width.
- The suggestion and guess lists had fixed heights (250 and 400 dp) that did not fit small screens or landscape. They now use the space available.
- A type the answer really has, but in the other slot, was shown as plain red. It is now yellow.
- The arrows were drawn with fixed pixel sizes, so they changed with screen density. They are now ▲ / ▼ characters.
- The Home button opened a new copy of the home screen each time. It now closes the current screen.
- The data file was read again on every screen refresh, and never closed. It is now read once and cached.
- Every matching name was drawn at once, even off screen. The lists now draw only what is visible.
- When an image failed to load, the Pokémon background was shown in its place. There are no images to load any more.

### Added
- "Play again" button. It avoids picking the same answer twice in a row.
- "Give up" button, shown after the first guess. It reveals the answer and resets the streak.
- Statistics: wins, streak and best score, saved on the device.
- A generation hint.
- Arrows on the evolution stage and generation hints.
- Rules shown before the first guess.
- "No match" message when the search finds nothing.
- The keyboard closes after a guess.
- Lists return to the top after a new search or guess.
- Screen reader descriptions for every hint, so colour is not the only information.

### Removed
- Debug logs (`Log.i("lol", ...)`), a commented-out block of old feedback code, the commented-out display of the answer, and unused variables.

## 2. Search (`Pokemon.kt`)
- French names now work as well as English ones.
- Accents, capitals, spaces and punctuation are ignored ("flabebe", "mr mime").
- Names containing the text are found, not only names starting with it.
- Order: exact name, then names starting with the text, then the others. Typing "Mew" lists Mew before Mewtwo.
- The search field is a single line, without autocorrect.

## 3. Pokedex screen (`Pokedex.kt`)

### Bugs fixed
- It needed internet, and failed silently without it.
- Only 20 species loaded at a time, and the search covered only those already loaded.
- The "Load more" position was not saved on rotation, so the same species could be loaded twice.
- "Load more" requested one species at a time after each list, about 21 requests per page.
- Tapping a species did nothing except print its name to the log.

### Now
- All 1025 species are built in and shown at once, with their number and French name.
- Tapping one opens a window with its characteristics.
- The number of columns adapts to the screen width.
- It has a Home button, like the game screen.

## 4. Home screen (`MainActivity.kt`)
- New title and "A deduction game" tagline.
- The buttons are now drawn with Compose, and the screen scrolls if it is too short.
- New "About and privacy" window: privacy summary, policy address, fan project disclaimer, PokeAPI credit.
- Removed the unused `BeautifulColors` animated text.

## 5. Appearance
- The official Pokémon logo and Pokémon silhouettes in the background are replaced by a blue gradient.
- Sprites are replaced by a circle with the species' initial on its type colours.
- One fixed colour theme. The app no longer follows the phone's dark mode or wallpaper colours, which could make text unreadable on these backgrounds.
- Content stays clear of the status bar, notches and keyboard.
- The window background is blue, to avoid a white flash at launch.
- New app icon (coloured squares and a magnifier) instead of the default Android robot, in all sizes, round, adaptive and monochrome.
- The house image is now a vector icon. Its description read "Ceci est une maison"; it is now "Home".

## 6. Species data (`res/raw/data.json`)
- Rebuilt from PokeAPI's data tables.
- 39 evolution stages corrected, including Jolteon, Flareon, Espeon, Umbreon, Sylveon, Leafeon, Glaceon, Slowking, Hitmonchan, Froslass, Basculin, Pumpkaboo, Lycanroc, Melmetal and Manaphy.
- 2 weights corrected: Maushold (2.3 to 2.8 kg) and Dipplin (9.7 to 4.4 kg).
- 5 duplicate forms removed: Deoxys Attack, Defense and Speed; Wormadam Sandy and Trash. The total goes from 1030 to 1025.
- Proper names instead of technical ones ("Mr. Mime" instead of "mr-mime", "Deoxys" instead of "deoxys-normal").
- Added: number and generation. Removed: image links.
- The file is now a list, with one species per line.
- `misc/fetch_poke_data.js` is rewritten: 7 downloads instead of thousands of requests, correct stages for branching evolutions, and it writes directly to the right file. The "caca" default name and "prout.json" output are gone.

## 7. Privacy and Android settings (`AndroidManifest.xml`)
- Internet permission removed. The app is fully offline.
- Android cloud backup turned off, so statistics are not copied to Google Drive.
- Removed the obsolete `package` attribute and repeated label and theme.
- The Pokedex screen now declares the home screen as its parent.

## 8. Build
- `compileSdk` and `targetSdk`: 35 to 36 (Android 16).
- `versionCode` 3 to 4, `versionName` 1.2 to 1.3.
- `gradlew` is now executable. It could not be run on Linux.
- The serialization plugin (2.1.21) did not match Kotlin (2.0.21). Both now use the same version.
- Updated: core-ktx 1.10.1 to 1.15.0, activity-compose 1.8.0 to 1.9.3, Compose BOM 2024.09.00 to 2024.12.01, androidx junit 1.1.5 to 1.2.1, espresso 3.5.1 to 3.6.1.
- kotlinx-serialization-json goes from 1.8.1 down to 1.7.3, to match Kotlin 2.0.21.
- Removed libraries: Coil, Glide, OkHttp, coroutines-android, lifecycle-runtime (declared twice), AppCompat, Material (XML), Activity (duplicate), ConstraintLayout, Firebase Crashlytics build tools, Compose graphics and preview tooling.
- Removed the unused Ktor and Moshi entries, the `kotlin-parcelize` plugin and the redundant `buildscript` block.
- Added for tests: Robolectric 4.16.
- The release bundle is 6.1 MB (unsigned), compared with 18.4 MB for the old signed one.

## 9. Code files
- Added: `Pokemon.kt` (data and search), `GameLogic.kt` (hints and statistics rules), `StatsStore.kt` (saving statistics), `Ui.kt` (shared interface elements).
- Rewritten: `Game.kt`, `Pokedex.kt`, `MainActivity.kt`, `Color.kt`, `Theme.kt`.
- Interface text moved to `strings.xml`.
- Deleted: `Type.kt`, all 8 XML layouts, `house.jpg`, `loading.png`, `poke_bg.jpg`, `poke_bg_landscape.png`, the unused `pokemon_infos.json`, `backup_rules.xml`, `data_extraction_rules.xml`, and the unused template colours.

## 10. Tests
- The placeholder "2 + 2 = 4" test is replaced by 15 test methods (17 runs, because two run on both Android 7 and 16). They cover data, hints, units, search, statistics, a full game, giving up, state restoration, the Pokedex, landscape, launching every screen, and the absence of internet permission.
- They also produce the screenshots, in `app/build/screenshots`.
- The device test expected the wrong package name (`com.example.pokedle`). Fixed, but not run, since it needs a device.

## 11. Website (`docs/`)

### All pages
- "Pokédle" is now "Pokedle", as in the app.
- Contact now links to the project's GitHub issues, instead of social media links that did not exist.
- Each page has its own title (three shared "Rules & Privacy Policy"), a new date, and "Informations" is corrected to "Information".
- The "Family-Friendly Gaming" boxes are removed.

### Home page
- Removed false claims: 6 attempts, silhouette reveal, daily challenges, leaderboard, achievements, desktop version, "thousands of trainers".
- Removed the two "Play" buttons and the social links, which led nowhere.
- Features and rules now describe the real app.
- Emoji placeholders replaced by real screenshots (`docs/img/`).
- Footer: fan project disclaimer. Icons have labels for screen readers.
- Script: removed a timer that did nothing and an unused variable. The links to "#", which caused an error when clicked, are gone.

### Other pages
- **Rules:** real colours, arrows, hints and statistics.
- **Privacy:** rewritten for the Android app. It described browser storage.
- **Legal:** the "Fair Use" claim is replaced by a description of what the project uses; the trademark notice is completed.
- **Technical:** Android 7.0 or later, fully offline. Removed the "suitable for all ages" and "safe for children to play independently" claims.

## 12. Play Store files (`store/`, new)
- `PLAY_SUBMISSION.md`: listing in English and French, Play Console answers, upload steps, remaining risk.
- `icon-512.png`, `feature-graphic-1024x500.png`, and 6 screenshots at 1080 x 2160.

## 13. On this computer, outside the repository
- Android SDK installed in `~/Android/Sdk`, with its licences accepted: command-line tools, platform-tools, platform 36, build-tools 35 and 36.
- Gradle 8.11.1 and the project's libraries downloaded to `~/.gradle`.
- `local.properties` created with the SDK path. Git ignores it.

## Not changed
- The app name, the package ID and the Pokémon names.
- `app/release/app-release.aab` is still the old refused build. Do not upload it.
- The old images remain in the Git history.
- The interface is still in English only.

## Not checked
- The app has not been run on a real phone or an emulator.
- The website has not been viewed in a browser. Only its HTML structure and local links were checked.
