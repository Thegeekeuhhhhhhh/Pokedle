# Google Play submission

The refusal was "Families Policy Requirements: Metadata". The listing text, the graphics and the
declared target audience must tell the same story, and all of them must match the app.

## 1. Replace everything in the listing

Main store listing: delete **every** old text, icon and screenshot, in **every** language, and
use only what is in this folder. A leftover Pokémon logo or sprite is enough for another refusal.

| Field | File |
| --- | --- |
| App icon | `icon-512.png` |
| Feature graphic | `feature-graphic-1024x500.png` |
| Phone screenshots | `screenshots/*.png` |

### English

**Title:** Pokedle: Deduction Game

**Short description:** Find the hidden species with eight clues per guess. Offline, no ads.

**Full description:**

Pokedle is a deduction game. A species is hidden: type a name, and the app compares it with the answer.

Clues given after each guess:
- both types
- color and habitat
- generation and evolution stage
- height and weight, with an arrow showing whether the answer is higher or lower

Features:
- unlimited guesses
- search in English or French
- wins, streak and best score saved on your device
- a reference list of 1025 species
- works fully offline, with no ads, purchases, accounts or data collection

Unofficial fan project, not affiliated with, endorsed or sponsored by Nintendo, Creatures Inc., GAME FREAK inc. or The Pokémon Company. Pokémon and Pokémon character names are trademarks of their respective owners.

### Français

**Titre :** Pokedle : jeu de déduction

**Description courte :** Trouvez l'espèce cachée grâce à huit indices par essai. Hors ligne, sans pub.

**Description complète :**

Pokedle est un jeu de déduction. Une espèce est cachée : saisissez un nom, et l'application le compare à la réponse.

Indices donnés après chaque essai :
- les deux types
- la couleur et l'habitat
- la génération et le stade d'évolution
- la taille et le poids, avec une flèche indiquant si la réponse est plus haute ou plus basse

Fonctionnalités :
- nombre d'essais illimité
- recherche en français ou en anglais
- victoires, série et meilleur score enregistrés sur votre appareil
- une liste de référence de 1025 espèces
- entièrement hors ligne, sans publicité, achat, compte ni collecte de données

L'interface de l'application est en anglais.

Projet de fan non officiel, non affilié à Nintendo, Creatures Inc., GAME FREAK inc. ou The Pokémon Company, ni approuvé ou sponsorisé par ces sociétés. Pokémon et les noms de personnages Pokémon sont des marques de leurs propriétaires respectifs.

## 2. App content (Policy > App content)

- **Privacy policy:** `https://thegeekeuhhhhhhh.github.io/Pokedle/privacy.html`. Push `docs/` first and check that the page opens.
- **Target audience:** tick only the age groups the game is meant for. The new listing and site are
  written for **13 and over** (13-15, 16-17, 18+) and no longer say "for all ages" or "safe for children".
  - If you tick a group under 13, the Families policy applies. The app itself has no ads, SDKs or data
    collection, but the listing is then reviewed as a children's listing again.
  - Google can decide that an app appeals to children whatever you tick. Answer the "could it
    unintentionally appeal to children" question truthfully.
- **Data safety:** no data collected, no data shared.
- **Ads:** no. **Advertising ID:** no. **App access:** all features available without restrictions.
- **Content rating:** redo the questionnaire (no violence, chat, purchases or location).

## 3. Upload

1. Android Studio > Build > Generate Signed App Bundle, with the **same key** as before.
   Version is 1.3 (code 4). If Play says code 4 is already used, raise `versionCode`.
2. Do not reuse the old `app/release/app-release.aab`: it is the refused build and contains the Pokémon logo.
   Deactivate it on **every** track, testing tracks included.
3. Publishing overview > Send for review.
4. Personal accounts created after 13 November 2023 also need a closed test with at least 12 testers
   opted in for 14 days in a row before asking for production access.

## Remaining risk

The name "Pokedle" and the Pokémon names are still third-party trademarks. Google may refuse the app
under its intellectual property or impersonation policies, and a disclaimer does not prevent that. If
that happens, do not resubmit the same content: repeated violations can cost the developer account.
Change the name and theme instead (the rules engine works with any `data.json` that has the same fields).
