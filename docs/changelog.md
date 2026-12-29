---v14.9.0
# Metrolist Evolved 14.9.0
Metrolist Evolved 14.9.0 overhauls **Android Live Updates** so it can either merge directly into the system Media Player notification or render as a rich `MediaStyle` player card, complete with deep visual customization and an interactive real-time preview in Settings.

## Highlights
- **Unified Media Player & MediaStyle Live Updates**: Choose between **Unified media player** (merges status-bar chip text, synced lyrics, sleep timer status, and dynamic accent color directly into Media3's single media player notification), **Media player card + status bar chip** (`MediaStyle` with large album art and compact transport buttons), or **Promoted Live Update progress capsule**
- **Customizable Layout, Artwork, Accent & Controls**: Personalize text & lyric hierarchy (*Lyrics headline*, *Now Playing + Lyrics*, or *Classic player*), media control presets (*Full player* with Like/Previous/Play-Pause/Next, *Transport*, *Favorites*, *Compact*, *Minimal*), album cover shape (*Rounded*, *Circular vinyl*, *Square*, *Hidden*), dynamic artwork or app-theme accent tinting, progress bar style, upcoming lyric preview, and paused visibility
- **More Status-Bar Chip Modes**: Added *Artist & song* and *Track progress percentage* alongside *Synced lyric*, *Remaining time*, *Elapsed time*, and *Compact song title*
- **Interactive Live Preview & Test Notification**: Added a real-time **Live Preview** card in **Settings → Live Updates** showing both the Android 16 status-bar pill and media player card (synced with live playback, artwork colors, and transport controls) plus one-tap **Test notification** & **Clear** buttons

---v14.8.0
# Metrolist Evolved 14.8.0
Metrolist Evolved 14.8.0 integrates the latest upstream Metrolist features, engine upgrades, and bug fixes (579 commits through `63043778`) while expanding Metrolist Evolved's customizable UI toolkit with new Signature Themes, appearance presets, typography controls, custom corner geometry, Home hero layouts, floating bar finishes, and player lighting controls.

## Highlights
- **Latest Upstream Metrolist Sync**: Integrated upstream improvements including offline-mode network gating & automatic download resumption, InnerTubeX `94704234` extraction updates, Amazon Music & playlist import enhancements, faster cold start & quantized dynamic color transitions, Discord `{playlist}` token support, FOSS/standard flavor architecture, and dozens of playback, queue, lyrics, and library fixes
- **20 Signature Themes & New One-Tap Style Presets**: Added *Everforest Sage*, *Kanagawa Wave*, *Monokai Spectrum*, and *Matcha Latte* to the Signature Theme Gallery, plus two new one-tap Appearance Presets (*Frosted Glass* and *Editorial Vinyl*)
- **Typography Scale, Bold Headings & Custom Corner Geometry**: Added **Typography scale & style** (*Compact*, *Standard*, *Comfortable*, *Editorial display*), **High-emphasis headings**, **Smooth squircle** corners, and a **Custom corner radius** slider (`0–36 dp`) in **Settings → Appearance**
- **Home Hero Layouts, Floating Bar Surfaces & Mini-Player Tones**: Customize the Home hero header (*Expressive banner*, *Compact resume strip*, or *Minimal greeting*), floating navigation & top bar surface finish (*Tonal capsule*, *Frosted glass*, *Accent outline*, *Minimal flat*), Expressive Mini-Player capsule color tone (*Primary accent*, *Secondary tonal*, *Translucent glass*, *Neutral surface*), and **Ambient glow intensity** (`10%–90%`) in Player Style

---v14.7.0
# Metrolist Evolved 14.7.0
Metrolist Evolved 14.7.0 adds comprehensive **Android Live Updates** support (`ProgressStyle` & `BigTextStyle` promoted ongoing notifications on Android 16+), bringing real-time synced lyrics, track progress capsules, sleep timer countdowns, and promoted background transfer progress directly to the Android status bar, lock screen, and Always-On Display.

## Highlights
- **Android 16+ Promoted Status-Bar Live Updates**: Added a dedicated promoted ongoing notification engine (`LiveUpdatesManager`) alongside Media3's Quick Settings media player, rendering glanceable status-bar capsules (`<7`-character `shortCriticalText` and native countdown chronometers) on Android 16+
- **Live Synced Lyrics & Playback Progress Capsules**: Display time-synced lyrics (Original, Translated, or Romanized via `DiscordLyricsTracker`), segmented `ProgressStyle` track progress, compact chip modes (*Remaining*, *Elapsed*, *Percent*, or *Lyric snippet*), and quick *Play/Pause*, *Skip Next*, and *Dismiss* actions
- **Sleep Timer Countdown & Background Transfer Live Updates**: Live countdown chronometer capsules for active Sleep Timers (including end-of-song awareness and one-tap *Cancel timer*), plus promoted `ProgressStyle` notifications for song downloads, playlist imports, and in-app APK updates
- **Live Updates Settings & Interactive Status-Bar Preview**: New **Settings → System & behavior → Live Updates** screen with an interactive status-bar chip + expanded card preview, live Android 16+ `canPostPromotedNotifications` diagnostics, one-tap system settings deep-link, and smart `setDeleteIntent` session dismissal memory

---v14.6.0
# Metrolist Evolved 14.6.0
Metrolist Evolved 14.6.0 brings the latest upstream Metrolist engine updates, Android Auto overhaul, playback performance improvements, and dozens of stability & bug fixes into Metrolist Evolved — while preserving all Evolved Signature Themes, Glassmorphic UI, visual effects, and Discord Live Synced Lyrics.

## Highlights
- **Rebuilt Android Auto Experience**: Added Android Auto search, playback queue, and openable pinned playlists in the car
- **Faster Playback & Lower Battery Usage**: Faster playback start, reduced battery usage, improved crossfade transitions, whole-song caching by default, and InnerTubeX `1956379e` updates
- **Redesigned Screens & Library Tools**: Redesigned artist header, sleep timer, predictive back gestures, neural app icons & icon picker, and new Library downloaded/liked filters & sort modes
- **New Integrations & Controls**: Added Sonosphere and teal.fm scrobbling, opt-in local API & MCP server control, YouTube Music AI-generated song detection labels, and media notification Like button option
- **Major Bug Fixes**: Fixed Android audio stalls and Android 17 background playback, repaired Google Cast / DLNA / Sonos playback, hardened downloads & YouTube sync, and kept all Metrolist Evolved features intact

---v14.5.0
# Metrolist Evolved 14.5.0
Metrolist Evolved 14.5.0 brings live time-synced lyrics to Discord Rich Presence across Android, Desktop, and iOS, complete with server member-list status customization, prefix icon styles, translated/romanized lyric support, smart instrumental fallback, and interactive Rich Presence previews.

## Highlights
- **Live Synced Lyrics in Discord Rich Presence**: Real-time synced lyric lines now appear on top of your Discord profile card (`details`) with `Artist — Song Title` below (`state`), synced cleanly with Discord's gateway presence rate limits across Android, Desktop, and iOS
- **Customizable Server Member-List Status (`status_display_type`)**: Choose whether the compact Discord server member-list sidebar displays your **Live lyric / top line**, **Song title**, **Artist / bottom line**, or **App name (Metrolist Evolved)** — complete with a live Member-List badge inside the Rich Presence preview card
- **Prefix Styling, Next-Line Preview & Translated/Romanized Sources**: Pick from **♪ Musical note**, **❝ Quoted**, **🎤 Microphone**, or **Plain text** lyric prefixes, optionally preview the next upcoming lyric line, and choose **Original**, **Translated**, or **Romanized** lyrics
- **Smart Song Fallback & Advanced `{lyric}` Tokens**: Automatically falls back to standard **Song Title & Artist** during instrumental intros/interludes, when paused, or when a song only has unsynced/missing lyrics, and adds `{lyric}` and `{next_lyric}` template tokens for Advanced Mode

---v14.4.0
# Metrolist Evolved 14.4.0
Metrolist Evolved 14.4.0 introduces 16 curated Signature Themes with an interactive Live Preview Gallery, Glassmorphic surfaces and glowing pill borders, an Expressive Home Hero Header with Quick Resume, and four new toggleable Now Playing & Mini-Player visual effects.

## Highlights
- **16 Signature Themes & Interactive Live Preview Gallery**: Added 8 Named Aesthetic & Developer Themes (*Catppuccin Mocha*, *Nord Frost*, *Cyberpunk Neon*, *Dracula*, *Tokyo Night*, *Rosé Pine*, *Solarized*, *Gruvbox*) and 8 Atmospheric Mood & Nature Themes (*Aurora Borealis*, *Sunset Synthwave*, *Deep Ocean*, *Forest Moss*, *Midnight Violet*, *Sakura Blossom*, *Crimson Velvet*, *Desert Gold*) with Light, Dark, and Pure Black AMOLED palettes plus category filter chips and live mini-UI preview cards in **Settings → Appearance**
- **Expressive Home Hero Header & Quick Resume**: Added a toggleable Home greeting card featuring time-of-day messaging, a one-tap Quick-Resume pill with animated equalizer bars, and instant **Shuffle**, **Favorites**, and **Library** action chips
- **Glassmorphic Surfaces & Glowing Active Borders**: Added the **Glassmorphic** surface card style across grouped lists, collection headers, settings rows, and floating navigation, alongside glowing accent borders on active tracks and selected filter pills
- **Now Playing & Mini-Player Visual Effects**: Added toggleable **Ambient Artwork Glow Halo**, **Vinyl Record Turntable Mode** (smoothly spinning grooved disc on Now Playing & Mini-Player), **Animated Audio Visualizer Badge**, and **Tonal Glass Control Dock** in **Settings → Appearance → Player style**

---v14.3.1
# Metrolist Evolved 14.3.1
Metrolist Evolved 14.3.1 ensures deterministic PKCS#12 v1/v2/v3 APK signing across all release builds and fixes the `FileProvider` system-installer fallback so updates install seamlessly in-place without uninstalling.

## Fixes
- Embedded persistent PKCS#12 release signing fallback directly in `androidApp/build.gradle.kts` with explicit APK Signature Scheme v1, v2, and v3 enabled (preserving the `14.3.0` signing certificate)
- Fixed `FileProvider` authority case mismatch (`.fileprovider`) in `AppUpdateManager.launchSystemPackageInstaller` so the system package installer fallback launches reliably on Android 14–16

---v14.3.0
# Metrolist Evolved 14.3.0
Metrolist Evolved 14.3.0 overhauls Material 3 Expressive customization across the entire app and hardens the Android 14–16 in-app APK updater with persistent release signing.

## Highlights
- **Fixed In-App APK Updater on Android 14–16 (`targetSdk 37`)**: Resolved the `FLAG_MUTABLE` `PendingIntent` explicit-action requirement, added a `FileProvider` system-installer fallback button, improved signature-conflict detection, and configured a persistent Metrolist Evolved release signing key so all future updates install seamlessly over `14.3.0+`
- **One-Tap Material 3 Expressive Style Presets**: Switch instantly between *Expressive M3*, *Classic Material*, *Sleek Minimal*, *AMOLED Contrast*, and *Compact Dense*
- **Shapes, Cards & Artwork Customization**: Customize corner radius geometry (*Expressive*, *Rounded*, *Sharp*, *Extra rounded*), card/list surface styles (*Expressive segmented*, *Tonal*, *Outlined*, *Elevated*, *Minimal flat*), artist & avatar shapes (*Expressive polygons*, *Classic circle*, *Rounded square*, *Teardrop*), active song highlight (*Expressive pill*, *Rounded card*, *Subtle tint*), animated 9-sided cookie artwork toggle, and album/shelf tile size
- **Icons, Contrast, Motion & Navigation**: Customize icon style (*Expressive active-fill*, *Rounded*, *Outlined*, *Filled*), Material 3 color contrast (*Follow system*, *Standard*, *Medium*, *High*), pure-black dark mode in Auto theme, expanded 12-swatch custom seed palette, spring motion physics (*Expressive springs*, *Standard smooth*, *Reduced motion*), navigation bar label visibility (*Always*, *Active tab only*, *Hidden*), and a one-tap **Reset appearance to defaults** action

---v14.2.0
# Metrolist Evolved 14.2.0
Metrolist Evolved 14.2.0 introduces the standalone `com.metrolist.music.evolved` Android package ID so it can be installed alongside standard Metrolist, rebrands the app to Metrolist Evolved, and refreshes the Settings and About screens.

## Highlights
- Renamed the app to **Metrolist Evolved** across Android and shared resources
- Switched the Android package ID to `com.metrolist.music.evolved` (side-by-side installable with upstream Metrolist)
- Added a **Metrolist Evolved** app overview banner and tonal category icon badges on the Settings screen
- Updated the **About Metrolist Evolved** screen with package ID details and Metrolist Evolved maintainer credits

---v14.1.0
# Metrolist Evolved 14.1.0
Metrolist Evolved 14.1.0 introduces Material 3 Expressive visual refinements across Android, iOS and desktop, and switches in-app updates to the Metrolist-Evolved repository.

## Highlights
- Connected Android, Desktop and iOS release updaters directly to `Johndoehackie123/Metrolist-Evolved`
- Refined Material 3 Expressive surfaces, tonal contrast, card borders and corner geometry across platforms
- Polished floating top bar, expressive mini player, filter chips and section headers

## Improvements
- Upgraded Home genre cards with subtle tonal gradients, crisp outline borders and improved typography
- Enhanced Desktop search bar focus styling, content surfaces and bottom player container elevation
- Refined Update Info segmented tiles, About header card and Release Notes sheet actions
- Migrated CI and release workflows to standard GitHub-hosted runners

---v14.0.1
# Fixes after 14.0.0
Metrolist 14.0.1 fixes upgrades from 13.x, playback and desktop stability, and brings back several 13.x features.

## Highlights
- Restored gapless playback on Android (@nyxiereal)
- Recovered likes, saved albums, lyrics, downloads and cached audio lost when upgrading from 13.x (@nyxiereal)
- Added iOS 15 support (@nyxiereal)
- Added an IzzyOnDroid build without Sentry or the in-app updater (@nyxiereal)
- Added opt-in nightly updates (@nyxiereal)

## New features
- Added 1440p music-video quality (@nyxiereal)
- Added episode search on podcast pages (@nyxiereal)
- Added 150%, 175% and 200% display density presets (@mayuur-naik)
- Added system tray minimize settings on desktop (@l6t9)
- Desktop shows the current song in the window title (@nyxiereal)
- Improved lyrics romanization with on-device language detection (@nyxiereal)
- Added an option to hide the original script when romanization is shown (@ibratabian17)
- Restored adding songs to the library and sorting by listening time or download date (@nyxiereal)
- Saving an album or playlist no longer downloads it unless you turn that on, as in 13.x (@nyxiereal)
- Unavailable songs are greyed out (@nyxiereal)
- Added a Homebrew tap for macOS and Linux, and macOS support in the Nix flake (@nyxiereal @BierDav)

## Fixes
- Fixed shuffle, Repeat All and radio from Speed Dial (@kairosci @nyxiereal)
- Fixed Android playback stalling with audio offload or when audio focus is denied (@kairosci @nyxiereal)
- Fixed playlist imports from Spotify, Apple Music, Deezer and Tidal (@adrielGGmotion @kairosci @nyxiereal)
- Fixed macOS not reopening after being hidden and a macOS tray hang (@ibratabian17 @applxcake)
- Fixed Linux window crashes and audio output (@kairosci @nyxiereal)
- Reduced desktop CPU use (@nyxiereal)
- Fixed downloads not resuming after a restart (@adrielGGmotion)
- Fixed word-by-word lyrics while casting and Gemini translations (@ibratabian17)
- Fixed desktop cast receivers disconnecting and DLNA on Android (@adrielGGmotion @nyxiereal)
- Last.fm scrobbles are kept until you sign in again after a session expires (@nyxiereal)
- Fixed iOS playback startup and seeking (@nyxiereal)
- Fixed the AI-artist blocklist and desktop clipboard (@CrackedOnTiti @f6466553-lab)

New contributors: @mayuur-naik (#4718), @f6466553-lab (#4731), @CrackedOnTiti (#4818) and @BierDav (#4953)

Full changelog: https://github.com/MetrolistGroup/Metrolist/commits/v14.0.1

---v14.0.0
# First public multiplatform release
Metrolist 14.0.0 replaces the standalone Android app and adds desktop and iOS support.

## Highlights
- Added Windows portable ZIPs and an x64 installer, macOS DMGs, and Linux AppImages, with x64 and ARM64 desktop builds (@l6t9 @nyxiereal @applxcake)
- Added iOS and iPadOS 17+ support through an unsigned IPA that needs signing before sideloading (@nyxiereal)
- Redesigned the app with Material 3 Expressive, new player layouts and an Expressive mini player (@mostafaalagamy @alexxbytes @isotjs)
- Improved Android TV remote navigation and added pinned playlists and song queue actions in Android Auto (@nyxiereal)

## New features
- Added music-video playback on Android and desktop, plus YouTube live audio and video (@nyxiereal @l6t9 @applxcake)
- Added ListenBrainz scrobbling alongside Last.fm (@nyxiereal)
- Import playlists from Spotify, Apple Music, Deezer, Tidal and Amazon Music (@nyxiereal)
- Import compatible InnerTune, ViMusic, Kreate, SimpMusic and Prism backups on Android and desktop (@nyxiereal)
- Added optional blocking of AI-generated artists and local hiding of artists and podcasts (@nyxiereal)
- Added SponsorBlock skipping for podcast episodes on Android and desktop (@nyxiereal)
- Added opt-in Device Connect pairing and remote playback between Android and desktop on the local network (@adrielGGmotion @nyxiereal)
- Added Lyprio, lrc.red, SimpMusic and Unison lyrics sources, provider search and an editor for lyrics and word timings (@l6t9 @nyxiereal @ibratabian17)
- Added custom font imports and on-demand Google Sans downloads on Android (@nyxiereal @adrielGGmotion)

## Changes from 13.x
- Moved playback, library, settings and integrations into a Kotlin Multiplatform codebase (@l6t9 @mostafaalagamy @nyxiereal)
- MetroEQ is available across platforms, with directly editable bands and AutoEQ profile imports (@kairosci @nyxiereal)
- Casting on Android and desktop supports Google Cast without Google Play Services, FCast, DLNA and Sonos (@nyxiereal @ibratabian17)
- Listen Together rooms now work across Android, desktop and iOS (@nyxiereal)
- Android suspends paused-player timers and limits Cast discovery to the foreground device picker (@nyxiereal)
- Removed two retired lyrics providers; music alarms are not included

## Fixes
- Corrected crossfade gain with silence skipping and volume normalization (@kairosci @nyxiereal)
- Preserved duplicate song occurrences when importing foreign playlists (@nyxiereal)
- Restored offline browsing of saved YouTube playlists in Android Auto (@nyxiereal)
- Rejected Lyprio results for the wrong artist and preserved manual lyric edits when switching providers (@nyxiereal)

## Known limitations
- iOS does not yet support music-video playback, casting, Device Connect, SponsorBlock or foreign-app backup import
- iOS HLS fallback streams cannot use MetroEQ or independent pitch adjustment

Full changelog: https://github.com/MetrolistGroup/Metrolist/commits/v14.0.0

---v13.7.0
# Multiplatform status update
The multiplatform app remains in alpha. To try it, join our Discord and donate at least $1 to support development.

## Highlights
- Migrated networking to InnerTubeX with automatic client fallback (@nyxiereal)
- Reduced memory use and background work in large libraries, History, Cache, Android Auto, and audio processing (@makro17 @nyxiereal)
- Repaired older-version upgrades, Android Auto browsing, artist metadata, and YouTube channel switching (@nyxiereal)
- Improved login, account loading, uploads, downloads, caching, metadata editing, and playlist sync (@nyxiereal)
- Restored the classic app icon (@nyxiereal)

## New features
- Choose whether songs are added to the start or end of playlists (@nyxiereal)
- Added lyrics for Jewish music (@alltechdev)
- Added detailed, copyable playback error reports (@nyxiereal)
- Added a unified update prompt for standalone Android and multiplatform releases (@nyxiereal)
- Added Inception AI models and improved lyric translation output (@nyxiereal)
- Restored universal x86 and x86_64 support (@nyxiereal)

## Fixes and improvements
- Fixed missing or cropped artwork and improved timed and Cyrillic lyrics (@RizkLee @GameOn223 @Cocoa2219 @nyxiereal)
- Preserved manual metadata edits during refreshes and corrected Cache Playlist contents (@nyxiereal)
- Fixed repeat and shuffle with crossfade, Listen Together stutter, and paused queues restarting at the end (@nyxiereal)
- Fixed per-song volume normalization and improved playback recovery (@nyxiereal)
- Fixed dismissed media controls reappearing and several startup crashes (@nyxiereal)
- Protected local likes from incomplete sync responses and improved uploaded-song handling (@nyxiereal)
- Updated dependencies and CI (@nyxiereal)

New contributors: @RizkLee (#4277), @GameOn223 (#4269), and @makro17 (#4270)

Full changelog: https://github.com/MetrolistGroup/Metrolist/compare/v13.6.3...v13.7.0

---v13.6.3

This hotfix repairs lyrics and the media controller.

---v13.6.2
# Multiplatform development
We are fixing the remaining bugs in the multiplatform app and preparing for release. It is still at least a couple of weeks away.

# Major changes
- Fixed playback issues caused by changes that also broke official apps (@nyxiereal)
- Fixed playlist sync duplication and out-of-memory crashes (@kairosci)
- Improved automatic player configuration updates for future YouTube changes (@mostafaalagamy @nyxiereal)

## Notable new features
- Added support for updates and migration to the multiplatform app (@nyxiereal)

## Other improvements
- Improved Android Auto voice search matching and radio queue generation (@FireLion137)
- Added an Android Auto search limit and optimized local searches to prevent out-of-memory crashes (@FireLion137)
- Fixed podcast playback errors (@kairosci)
- Fixed crossfade timing at non-default playback speeds (@kairosci)
- Fixed the app lingering in the background after it was closed (@kairosci)
- Fixed sleep timer dialog layouts and menus containing long translated text (@kairosci)
- Fixed the persistent shuffle setting not working (@SimoneFelici)
- Dimmed the repeat button when repeat is disabled (@arpitagarwal1301)
- Rounded the corners of exported lyrics images (@arpitagarwal1301)
- Updated dependencies (@nyxiereal)

## New contributors
* @SimoneFelici made their first contribution in https://github.com/MetrolistGroup/Metrolist/pull/4102
* @arpitagarwal1301 made their first contribution in https://github.com/MetrolistGroup/Metrolist/pull/4178

Full changelog: https://github.com/MetrolistGroup/Metrolist/compare/v13.6.1...v13.6.2

---v13.6.1
# Multiplatform development
We aim to release the Kotlin Multiplatform version of Metrolist within the next month. Until then, the current app remains in maintenance mode and receives bug fixes and minor improvements.

# Major changes
- Improved playback reliability and recovery from YouTube player failures (@alltechdev @JASK625 @kairosci @mostafaalagamy @nyxiereal)
- Fixed black screens, startup crashes, and playback freezes (@kairosci @mostafaalagamy @nyxiereal)
- Improved Listen Together synchronization (@nyxiereal)

## Notable new features
- Added refreshed branding and an optional dynamic app icon (@mostafaalagamy)
- Added predictive back support and improved landscape scaling (@HansHolz09 @kairosci)

## Other improvements
- Fixed login, logout, and backup restoration issues (@mostafaalagamy @kairosci @nyxiereal)
- Fixed incorrect artist names, song durations, podcast metadata, and missing artwork (@alltechdev @kairosci @mostafaalagamy @nyxiereal)
- Fixed Android Auto freezes and playback delays (@kairosci)
- Fixed foreground service ANRs and multiple other crashes (@kairosci @mostafaalagamy)
- Fixed sleep timer crashes and restored saved defaults (@johannesbrauer @mostafaalagamy)
- Improved library sync performance and YouTube player compatibility (@mostafaalagamy @nyxiereal)

## New contributors
* @HansHolz09 made their first contribution in https://github.com/MetrolistGroup/Metrolist/pull/3837

Full changelog: https://github.com/MetrolistGroup/Metrolist/compare/v13.6.0...v13.6.1

---v13.5.0
# Maintenance mode
Metrolist is in maintenance mode. We accept only bug fixes and minor improvements. Do not submit PRs for new features or major changes.

# Major changes
- Rewrote the Discord RPC integration again (@adrielGGmotion @nyxiereal)
- Fixed random playback issues and pauses (@DanielSchmerber @isotjs)
- Fixed display issues with liked songs, playlists, albums and search results (@adrielGGmotion @nyxiereal)

## Notable new features
- Added a toggle for automatic radio queue generation (@FireLion137)
- Added automatic tablet UI scaling (@kairosci)
- Switch from repeat one to repeat all after a song change (@sunjeetkajla)

## Other improvements
- Fixed covers sometimes failing to load (@Arjuanto)
- Fixed artist name splitting and made the names clickable (@kairosci)
- Fixed multiple crashes (@kairosci @nyxiereal)
- Improved audio normalization (@kairosci)
- Fixed search results not being combined properly (@kairosci)
- Fixed 'High quality' option not choosing the highest quality option (@kairosci)
- Fixed history sync not working (@kairosci)

## New contributors
- @DanielSchmerber made their first contribution in https://github.com/MetrolistGroup/Metrolist/pull/3777
- @Arjuanto made their first contribution in https://github.com/MetrolistGroup/Metrolist/pull/3780

---v13.4.3
# Maintenance mode
Metrolist is in maintenance mode. We accept only bug fixes and minor improvements. Do not submit PRs for new features or major changes.

# Major changes
- Rewrote the Discord RPC integration (@adrielGGmotion)
- Improved the look of playlist screens (@adrielGGmotion)
- Added a new playlist widget (@David-2765 @AntonioDionisio05)

## Notable new features
- Added Apple Music lyrics support (@adrielGGmotion)
- Added a normalization level selector (@Jeff0945)
- Added an option to hide monthly and weekly most-played playlists (@isotjs)

## Other improvements
- Improved performance and stability (@adrielGGmotion @nyxiereal)
- Fixed Devanagari lyrics display (@cloud-zip)
- Improved lyrics fetching speed (@nyxiereal)
- Fixed crashes and some memory leaks (@nyxiereal)
- Fixed images being low resolution for some users (@adrielGGmotion)
- Fixed playlist paging (@kairosci)
- Made smaller improvements (@kairosci)

## New contributors
- @Jeff0945 made their first contribution in https://github.com/MetrolistGroup/Metrolist/pull/3358

---v13.4.2
# Maintenance mode
Metrolist is in maintenance mode. We accept only bug fixes and minor improvements. Do not submit PRs for new features or major changes.

# Major changes
- Fixed random crashes and some memory leaks (@nyxiereal)
- Fixed issues with uploading songs to YouTube (@kairosci)
- Fixed playback for uploaded songs (@punkscience)

## Notable new features
- EQ screen redesign and guided AutoEQ profile import (@ndellagrotte)
- Automatically create database backups before updates (@nyxiereal)

## Other improvements
- Improved support for Android Auto (@cmeka)
- Brought back the copy lyrics button for experimental lyrics (@nyxiereal)
- Fixed the re-sync button for experimental lyrics (@nyxiereal)
- Fixed listen together not working (@nyxiereal)
- Added back support for choosing an account upon login (@nyxiereal)
- Added concurrent lyrics fetching, fixed fetch ordering and optimized LyricsPlus server selection (@ibratabian17)
- Corrected the play-next shuffle order (@johannesbrauer)
- Improved the Android Auto icon (@ThatOneCalculator)

## New contributors
- @ndellagrotte made their first contribution in https://github.com/MetrolistGroup/Metrolist/pull/3487
- @cmeka made their first contribution in https://github.com/MetrolistGroup/Metrolist/pull/3534
- @punkscience made their first contribution in https://github.com/MetrolistGroup/Metrolist/pull/3517

---v13.4.1
# Maintenance mode
Metrolist is in maintenance mode. We accept only bug fixes and minor improvements. Do not submit PRs for new features or major changes.

# Major changes
- Fixed cached songs showing up in the downloads playlist (@nyxiereal)
- Fixed multiple playback issues and prepared for YouTube's player changes (@mostafaalagamy @nyxiereal)

## Notable new features
- Added direct playback by pasting URLs into search (@nyxiereal)
- Added a search bar to the Library screen (@isotjs)
- Added a setting to bind pitch and speed together (@sasha-melech)
- Added support for Gemini voice playback (@FireLion137)
- Added an option to choose the highest available audio quality (@nyxiereal @kairosci)
- Added a button to create a playlist from the Library screen (@SunjeetKajla)

## Other improvements
- Moved the resync button to the lyrics menu (@nyxiereal)
- Fixed player reset after IO errors (@kairosci)
- Multiple improvements to lyrics fetching and parsing (@kairosci @nyxiereal @ibratabian17)
- Added a setting to disable autoplay (@kairosci)
- Fixed foreground/background service crashes (@kairosci)
- Fixed Play next not working (@johannesbrauer)
- Fixed database updates when removing downloads (@kairosci)
- Used LyricsPlus caching to lower server load (@binimum)
- Performance optimizations (@stopper2408)
- Prefetch lyrics for the next song if currently viewing lyrics (@nyxiereal)
- Fixed multiple issues with Listen Together (@nyxiereal)
- Fixed multiple issues with the experimental lyrics (@nyxiereal)
- Fixed pause music on task clear not working (@nyxiereal)

## New contributors
* @ibratabian17 made their first contribution in https://github.com/MetrolistGroup/Metrolist/pull/3474
* @sasha-melech made their first contribution in https://github.com/MetrolistGroup/Metrolist/pull/3301
* @FireLion137 made their first contribution in https://github.com/MetrolistGroup/Metrolist/pull/3500
* @binimum made their first contribution in https://github.com/MetrolistGroup/Metrolist/pull/3493
* @stopper2408 made their first contribution in https://github.com/MetrolistGroup/Metrolist/pull/3506
* @SunjeetKajla made their first contribution in https://github.com/MetrolistGroup/Metrolist/pull/3505

Full changelog: https://github.com/MetrolistGroup/Metrolist/compare/v13.4.0...v13.4.1
---v13.4.0
# Maintenance mode
Metrolist is in maintenance mode. We accept only bug fixes and minor improvements. Do not submit PRs for new features or major changes.

This April 1 release starts maintenance mode. Metrolist development continues.

# Major changes
- Multiple playback fixes and reliability improvements (@alltechdev)
- Updated the lyrics engine to improve accuracy and usability (@adrielGGmotion)
- Fixed multiple crash issues (@kairosci, @nyxiereal)
- Multiple improvements to Android Auto support (@andker87)
- Fixed multiple grammar and text inconsistency issues in the project (@TheRebo)

## Notable new features
- Added support for treating cached songs as offline songs (@kairosci)
- Added music alarm scheduling (@0xarchit)
- Added miniplayer styles (@johannesbrauer)
- Added a button to copy all song lyrics to the clipboard (@kairosci)
- Added listening-time transfers between songs on the stats page (@finley-webber)
- Added customization support for the AI prompt used for translations (@nyxiereal)
- Added a notification-based music recognition for the QS tile shortcut (@isotjs)

## Other improvements
- Fixed incorrect artist order for multi-artist songs (@AntonioDionisio05)
- Fixed playtime in the stats page not being fully visible (@David-2765)
- Improved radio startup from the currently playing track (@luigiwwmf)
- Improved the UI for tablets (@adrielGGmotion)
- Improved the About Screen layout (@adrielGGmotion)
- Fixed ghost adds on playlists (@johannesbrauer)
- Improved search focus and navigation behavior (@saivijaychandan)
- Added album navigation on song title click regardless of play source (@gergesh)
- Prevented UI state reset when switching apps (@mostafaalagamy)
- Restored the Daily Discover title in the Home screen (@mostafaalagamy)
- Fixed listen together audio choppiness (@nyxiereal)
- Redesigned romanization and account settings (@omardotdev)
- Improved the design of the sleep timer dialog (@johannesbrauer)
- Redesigned some components to use Material 3 Expressive (@johannesbrauer)
- Fixed links in the README (@Lolen10 @nyxiereal)

## New contributors
* @AntonioDionisio05 made their first contribution in https://github.com/MetrolistGroup/Metrolist/pull/3255
* @David-2765 made their first contribution in https://github.com/MetrolistGroup/Metrolist/pull/3271
* @luigiwwmf made their first contribution in https://github.com/MetrolistGroup/Metrolist/pull/3293
* @gergesh made their first contribution in https://github.com/MetrolistGroup/Metrolist/pull/3300
* @Lolen10 made their first contribution in https://github.com/MetrolistGroup/Metrolist/pull/3328

Full changelog: https://github.com/MetrolistGroup/Metrolist/compare/v13.3.0...v13.3.1
---v13.3.0
# Major changes
- Added song uploads and deletion (@alltechdev)
- Multiple playback fixes and reliability improvements (@alltechdev, @mostafaalagamy)
- Fixed ProGuard rules that broke reproducible builds (@nyxiereal)
- Fixed ProGuard rules that removed Listen Together protobuf classes (@mostafaalagamy)
- Added a playlist export option to the playlist context menu (@nyxiereal)

## Notable new features
- Added a Play all action for the stats page (@isotjs)
- Added a quick settings tile for recognizing music (@nyxiereal)
- Added automatic sleep timer options and integrated fade-out volume handling (@isotjs)
- Added a profile search filter (@alltechdev)
- Added channel subscriptions for podcasts and artists (@alltechdev)

## Other improvements
- Fixed cached images not clearing properly and cached covers not showing when offline (@nyxiereal)
- Removed useless and stale strings from the codebase (@nyxiereal)
- Refined the song details view (@omardotdev)
- Added support for Mistral AI models (@nyxiereal)
- Redesigned Last.fm integration settings (@omardotdev)
- Fixed crashes when importing CSV files (@nyxiereal)
- Prevented guest playback while in Listen Together (@nyxiereal)
- Fixed podcasts not working for logged-out users (@alltechdev)
- Updated dependencies (@nyxiereal)

## New contributors
* @isotjs made their first contribution in https://github.com/MetrolistGroup/Metrolist/pull/3090

Full changelog: https://github.com/MetrolistGroup/Metrolist/compare/v13.2.1...v13.3.0
---v13.2.1
>[!WARNING]
>Listen Together does not work in v13.2.1. Use v13.2.0 if you need it.

## Hotfixes
- Fixed interface lag
- Fixed navigation to local playlists pinned in Speed Dial
- Removed "cache songs only after playback has started" option

Full changelog: https://github.com/MetrolistGroup/Metrolist/compare/v13.2.0...v13.2.1
---v13.2.0
# Major changes
- Fixed playback breaking due to YouTube's February 2026 n-transform changes (@alltechdev)
- Added full podcast library support (@mostafaalagamy & @alltechdev)
- Redesigned loading, Changelog, and About screens (@adrielGGmotion)
- Improved app startup time via parallelized home screen loading (@mostafaalagamy)

## Notable new features
- Added an option to cache songs only after playback has started (@kairosci)
- Added a music recognizer home screen widget (@mostafaalagamy)
- Rewrote the music recognizer in pure Kotlin to remove its NDK dependency and reduce APK size (@mostafaalagamy)
- Added the LyricsPlus provider, AI lyric fixes, untranslation support and provider priority settings (@nyxiereal)
- Switched Listen Together to protobuf to lower latency and improve reliability (@nyxiereal)
- Added an auto-approve setting for Listen Together song requests (@nyxiereal)
- Added an option to persist the sleep timer default value (@johannesbrauer)
- Added a dialog on logout to keep or clear library data (@alltechdev)

## Other improvements
- Fixed backup restore causing playback errors due to stale auth credentials (@alltechdev)
- The CSV import dialog is now scrollable (@kairosci)
- Fixed Android 15 foreground service crashes (@kairosci)
- Fixed a crash on the About screen on some devices (@mostafaalagamy)
- Fixed home screen playlist navigation routing to wrong screen (@mostafaalagamy)
- Fixed crash when creating local playlists (@mostafaalagamy)

## New contributors
* @johannesbrauer made their first contribution in https://github.com/MetrolistGroup/Metrolist/pull/2991

Full changelog: https://github.com/MetrolistGroup/Metrolist/compare/v13.1.1...v13.2.0
