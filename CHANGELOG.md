# Changelog

Unofficial Liquid Glass Navigation bundle, a full Morphe Patches derivative. Written by the build workflow; do not edit by hand.

## [3.0.155-dev.1](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.155-dev.1) (2026-12-13)

<!-- upstream: v2.6.0-dev.13 v2.6.0-dev.12 -->

Official Morphe Patches 2.6.0-dev.13:

### ✨ New Features

* **YouTube Music - Open other music player links:** Add TIDAL music link support ([#6362](https://github.com/MorpheApp/morphe-patches/issues/6362)) ([43ee1c4](https://github.com/MorpheApp/morphe-patches/commit/43ee1c4e70cced17b578c3fc2cc1686ccb1a30ce))
* **YouTube:** Add `Sleep timer button` patch, allow moving the player buttons in the old style ([#6359](https://github.com/MorpheApp/morphe-patches/issues/6359)) ([103fdbc](https://github.com/MorpheApp/morphe-patches/commit/103fdbc5273d84f44b9e822485b4fd1bc7c84480))

### 🐛 Bug Fixes

* **Settings:** Validate settings imports before applying them ([#6354](https://github.com/MorpheApp/morphe-patches/issues/6354)) ([1aa8051](https://github.com/MorpheApp/morphe-patches/commit/1aa80510b10cc6d68494235638bc946763eb21c0))
* **YouTube - Hide status bar:** Empty bar above the top bars on 21.49+ when the window is kept below the status bar ([103ad6f](https://github.com/MorpheApp/morphe-patches/commit/103ad6f28916f1f3b2eefb5ee0e0ed0b4e143838))
* **YouTube - Open channel of live avatar:** Live avatar of the channel bar of the watch page opens the live video ([852e447](https://github.com/MorpheApp/morphe-patches/commit/852e4476544aaaf33090e120634e019c2ae0a051))
* **YouTube Music - Animated artwork:** Spotify Canvas appears on podcast episodes ([#6347](https://github.com/MorpheApp/morphe-patches/issues/6347)) ([18b0477](https://github.com/MorpheApp/morphe-patches/commit/18b0477a5d3141172537db3cefed6493031f5f5b))
* **YouTube Music - Smart Downloads:** Do not save the next song's title on the previous song after a skip ([#6291](https://github.com/MorpheApp/morphe-patches/issues/6291)) ([551ae32](https://github.com/MorpheApp/morphe-patches/commit/551ae32cd9240249f9ae6c7aeaefd663131fcf43))
* **YouTube:** App can crash when the element config enables RenderNext for elements styled with CSS ([8d12c51](https://github.com/MorpheApp/morphe-patches/commit/8d12c51a67fb59eaf1f0646d2a97c249dce441e4))

Official Morphe Patches 2.6.0-dev.12:

### ✨ New Features

* **Reddit:** Add `Hide in-app toasts` patch ([#6300](https://github.com/MorpheApp/morphe-patches/issues/6300)) ([569af2e](https://github.com/MorpheApp/morphe-patches/commit/569af2ea698145adaa507517a27bd2e5cec5408b))
* **Reddit:** Add `Saved tab in Home` patch ([#6297](https://github.com/MorpheApp/morphe-patches/issues/6297)) ([1402380](https://github.com/MorpheApp/morphe-patches/commit/14023800ae35cd4d30892dcd000fee8de415352b))
* Use the same design for all dialogs and bottom sheets ([aa7d624](https://github.com/MorpheApp/morphe-patches/commit/aa7d624d527fabe3583556b256d5505bf785f8cc))
* **YouTube Music - Navigation Bar:** Add buttons order ([#6332](https://github.com/MorpheApp/morphe-patches/issues/6332)) ([677c928](https://github.com/MorpheApp/morphe-patches/commit/677c928a96f74dd187bb92055337c43d8ee3492a))
* **YouTube Music:** Enhanced Playback Speed & Pitch ([#6278](https://github.com/MorpheApp/morphe-patches/issues/6278)) ([42cd0c7](https://github.com/MorpheApp/morphe-patches/commit/42cd0c7a21cb5871ec4130e60cdb18e5b8de003b))
* **YouTube:** Add setting to move player buttons to the top or bottom ([#6339](https://github.com/MorpheApp/morphe-patches/issues/6339)) ([c4f2f8d](https://github.com/MorpheApp/morphe-patches/commit/c4f2f8d85c3129eb37fd921c8a71afb3461dc101))

### 🐛 Bug Fixes

* **Settings - Credits:** Scroll the contributor popout under the list header ([2aa9826](https://github.com/MorpheApp/morphe-patches/commit/2aa982655e417d6ea77f027b2dea414abdbc95d3))
* **YouTube - Ambient mode:** Search results page shows a black frame before its glow while it opens ([1b420e2](https://github.com/MorpheApp/morphe-patches/commit/1b420e2dd9af0171a84f35975169e8ab51603c4f))
* **YouTube - Ambient mode:** Settings open see-through after a channel page ([dd3406d](https://github.com/MorpheApp/morphe-patches/commit/dd3406dc51648a37cf20d9bb9669b752eb61ce5c))
* **YouTube - Ambient mode:** Status bar of the Shorts does not blend with the top bar on older targets ([#6338](https://github.com/MorpheApp/morphe-patches/issues/6338)) ([579e3cb](https://github.com/MorpheApp/morphe-patches/commit/579e3cb5728bd2f0f8ba5f852fd0e38c40a725c5))
* **YouTube - Discord Rich Presence:** Discord login is not used if the Discord app is installed ([eaaa3cb](https://github.com/MorpheApp/morphe-patches/commit/eaaa3cbf40f10a0483ea49272fa854ba31da9adc))
* **YouTube - Glass thumbnail badges:** Duration badge does not follow the thumbnail while a video is swiped to be removed from 'Watch later' ([6f6fa8e](https://github.com/MorpheApp/morphe-patches/commit/6f6fa8e8221a486d9069078834bb710b98f9b8e6))
* **YouTube - Hide layout components:** Members-only videos, movies shelves and YouTube Premium shelves are not hidden in the Home feed ([7918e67](https://github.com/MorpheApp/morphe-patches/commit/7918e67b5dd60cc2d19cdf8197c9850e8ec6aeb8))
* **YouTube - Hide status bar:** Remove "Fix status bar covering the top bars" setting and always keep the status bar from covering the top bars ([e5c1590](https://github.com/MorpheApp/morphe-patches/commit/e5c1590371010eee4c6b7ec28578bcf0393e794b))
* **YouTube - Keyword content filter:** Videos are not hidden by handle keywords on Home and Subscriptions ([#6309](https://github.com/MorpheApp/morphe-patches/issues/6309)) ([f968580](https://github.com/MorpheApp/morphe-patches/commit/f9685808950f95038e48ba6dab1d2473d87368ad))
* **YouTube - Navigation bar:** Keep the inline player in place while the bar slides on scroll ([b7b5816](https://github.com/MorpheApp/morphe-patches/commit/b7b5816358d4cdd85aee3a9cd542fc134605a8c2)), closes [#6345](https://github.com/MorpheApp/morphe-patches/issues/6345)
* **YouTube - Open channel of live avatar:** Live avatar opens the live video in landscape on tablets ([69c1f00](https://github.com/MorpheApp/morphe-patches/commit/69c1f00a4989d1c472cf379cd11e43a83303a824))
* **YouTube - Playlist cleanup:** Clean up the liked videos ([4e902b7](https://github.com/MorpheApp/morphe-patches/commit/4e902b7987e1e389f9af43916381632c713c17b5))
* **YouTube Music - Third-party lyrics:** minor bugs fix ([#6316](https://github.com/MorpheApp/morphe-patches/issues/6316)) ([c6da2e8](https://github.com/MorpheApp/morphe-patches/commit/c6da2e87e699351388aeb74371cf13f2c916c8c1))
* **YouTube:** Tinted icons change the shared state of their resource ([4150043](https://github.com/MorpheApp/morphe-patches/commit/41500434e925bf6250c5560ead0181e74a8f839a))

### 🚀 Updated App Support

* **YouTube Music:** Add experimental support for `9.50.51` ([9582b5d](https://github.com/MorpheApp/morphe-patches/commit/9582b5d3aa61b64e43b2f32c0da341402a9abd6f))

## [3.0.154-dev.1](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.154-dev.1) (2026-12-13)

<!-- liquid-glass: V12.19.1 -->
<!-- upstream: v2.6.0-dev.11 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass buttons:** Shorts top bar circles are 38dp, the same size as the Shorts action button circles

## [3.0.152-dev.1](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.152-dev.1) (2026-12-13)

<!-- liquid-glass: V12.19 -->
<!-- upstream: v2.6.0-dev.11 -->

### ✨ New Features

* **YouTube - Liquid Glass buttons:** Glass circles behind the search and more buttons at the top of Shorts

## [3.0.150-dev.1](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.150-dev.1) (2026-12-12)

<!-- upstream: v2.6.0-dev.11 -->

Rebuilt on official Morphe Patches v2.6.0-dev.11 with no Liquid Glass changes.

## [3.0.148-dev.1](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.148-dev.1) (2026-12-12)

<!-- upstream: v2.6.0-dev.11 -->

Rebuilt on official Morphe Patches v2.6.0-dev.11 with no Liquid Glass changes.

## [3.0.146-dev.1](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.146-dev.1) (2026-12-12)

<!-- liquid-glass: V12.18 -->
<!-- upstream: v2.6.0-dev.11 -->

### ✨ New Features

* **YouTube - Liquid Glass menus:** Crisper glass edge: a thin light rim lit from above, brightest along the top edge, with a soft glow just inside

## [3.0.144-dev.1](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.144-dev.1) (2026-12-12)

<!-- liquid-glass: V12.17 -->
<!-- upstream: v2.6.0-dev.11 -->

### ✨ New Features

* **YouTube - Liquid Glass menus:** Livelier glass: colors behind the menu are slightly more vivid and the curved edge splits light into a faint rainbow fringe

## [3.0.142-dev.1](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.142-dev.1) (2026-12-12)

<!-- liquid-glass: V12.16 V12.15 V12.14.1 V12.14 V12.13 V12.12.8 V12.11 V12.10 -->
<!-- upstream: v2.6.0-dev.11 -->

### ✨ New Features

* Show the Liquid Glass and official Morphe Patches changes in the Morphe Manager changelog

### ✨ New Features

* **YouTube - Liquid Glass navigation:** Soft highlight at the touch point while a tab is pressed, which follows the dragged selection and fades out on release

### ✨ New Features

* **YouTube - Liquid Glass buttons:** Add "Shorts video glass" setting in the Liquid Glass settings performance panel (on by default, applies after restart)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass buttons:** Copy the Shorts video for the button glass 10 times a second instead of 15 to reduce load

### ✨ New Features

* **YouTube - Liquid Glass buttons:** Shorts action buttons refract the playing video (Android 13+, small downscaled copy on a background thread, pauses with battery saver, heat or repeated failures)

### ✨ New Features

* **YouTube - Liquid Glass navigation:** Selected tab is frosted at rest and becomes clear and larger while pressed

### 🐛 Bug Fixes

* **YouTube - Liquid Glass buttons:** Shorts press effect stays inside the glass circle and is no longer cut off at the top

### ✨ New Features

* **YouTube - Liquid Glass buttons:** Glass circles on Shorts image posts

### ✨ New Features

* **YouTube - Liquid Glass navigation:** Static glass navigation bar on the Shorts player

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** Navigation bar no longer turns dark or grey while the mini player is shown

Official Morphe Patches 2.6.0-dev.11:

### ✨ New Features

* **GmsCore support:** Add "Sign in to Google apps" setting ([#6189](https://github.com/MorpheApp/morphe-patches/issues/6189)) ([ff94048](https://github.com/MorpheApp/morphe-patches/commit/ff94048b8bfb60434ea0b5fe00af6ef9c1dca62e))
* **Reddit:** Add `Navigation label size` patch ([#6235](https://github.com/MorpheApp/morphe-patches/issues/6235)) ([e092117](https://github.com/MorpheApp/morphe-patches/commit/e092117445b7085d5c901afe2c049169bac11d20))
* **YouTube - Android Auto parked app mode:** Add "Enable Parked Mode (Game Mode)" option ([#6262](https://github.com/MorpheApp/morphe-patches/issues/6262)) ([711bb37](https://github.com/MorpheApp/morphe-patches/commit/711bb376f670d2a8f460582ef2449fbb45eafc81))
* **YouTube - Ghost mode:** Allow commenting while Ghost mode is active ([#6269](https://github.com/MorpheApp/morphe-patches/issues/6269)) ([9337280](https://github.com/MorpheApp/morphe-patches/commit/9337280b781faf69dac5fb9312502d96da87bd28))
* **YouTube - Ghost mode:** Hide Discord Rich Presence while Ghost mode is on ([#6282](https://github.com/MorpheApp/morphe-patches/issues/6282)) ([bf401ef](https://github.com/MorpheApp/morphe-patches/commit/bf401ef3d7fea5b9e25bbc69872bc5a199baed55))
* **YouTube - Ghost mode:** Restore Subscribe, Shorts like/dislike, and fullscreen Save buttons ([#6270](https://github.com/MorpheApp/morphe-patches/issues/6270)) ([cd1821f](https://github.com/MorpheApp/morphe-patches/commit/cd1821f3dcce745407e1a414b18e7e8fba834736))
* **YouTube - Seekbar:** Show thumbnail scrub bar on hold, add preview-only option, and keep bar left-to-right in RTL ([#6277](https://github.com/MorpheApp/morphe-patches/issues/6277)) ([93c66ca](https://github.com/MorpheApp/morphe-patches/commit/93c66ca0aa6a2cfd262a5b40f3cbf1fbef4fb678))
* **YouTube Music - Navigation Bar:** Add option to show Downloads button in navigation bar ([#6308](https://github.com/MorpheApp/morphe-patches/issues/6308)) ([c466eae](https://github.com/MorpheApp/morphe-patches/commit/c466eae933e6ae2204892eba05679b32411ee355))
* **YouTube Music:** Import TTML user files ([#6183](https://github.com/MorpheApp/morphe-patches/issues/6183)) ([b79f834](https://github.com/MorpheApp/morphe-patches/commit/b79f834df6d6ab3b282461d4c950b30257824a33))
* **YouTube Music:** Shuffle only unplayed album tracks ([#6166](https://github.com/MorpheApp/morphe-patches/issues/6166)) ([f64a1dd](https://github.com/MorpheApp/morphe-patches/commit/f64a1dd4be6c6c3046f3b8f9dab64f43f59d37d2))

### 🐛 Bug Fixes

* **Reddit - Home feed tabs:** Support `2026.40.0` ([492527e](https://github.com/MorpheApp/morphe-patches/commit/492527e1fd58d035670291d24a9182bbce61f7ed))
* **Reddit - Post quick buttons:** Reflect followed state in the Follow button ([#6272](https://github.com/MorpheApp/morphe-patches/issues/6272)) ([7e5f99c](https://github.com/MorpheApp/morphe-patches/commit/7e5f99c0bbda2b465825512149f192e381b5fc67))
* **Reddit - Post quick buttons:** Support `2026.40.0` ([60328f1](https://github.com/MorpheApp/morphe-patches/commit/60328f1120aefd9fbd4ad4198a03d0d7f4b7e92d))
* **Reddit - Post side panel:** Profile or subreddit opened from a post opens behind the post bottom sheet ([#6258](https://github.com/MorpheApp/morphe-patches/issues/6258)) ([2301841](https://github.com/MorpheApp/morphe-patches/commit/23018414867b5272f2281f48c068fc58eefed680))
* **Reddit - Private browsing mode:** Support `2026.40.0` ([f50bd5b](https://github.com/MorpheApp/morphe-patches/commit/f50bd5b19d91e8e82f49878db93e56050e1a6c21))
* **Reddit - Rounded post cards:** Apply `Rounded post cards` to all posts ([#6281](https://github.com/MorpheApp/morphe-patches/issues/6281)) ([f20c94e](https://github.com/MorpheApp/morphe-patches/commit/f20c94ec906629f81e3e869042855df3b0f09e88))
* **Reddit - Rounded post cards:** Support `2026.40.0` ([ab46502](https://github.com/MorpheApp/morphe-patches/commit/ab465020bd21c06bfbe726c4509b35f63b50807b))
* **Reddit - See-through status bar:** Support `2026.40.0` ([e916dd2](https://github.com/MorpheApp/morphe-patches/commit/e916dd21a387b9856d635cb813b14c7807f3efc9))
* **Reddit - Video picture-in-picture:** Support `2026.40.0` ([eb9581f](https://github.com/MorpheApp/morphe-patches/commit/eb9581fe358c7e11404f332581d640c51bc12fa7))
* **YouTube - Advanced video quality menu:** Drag handle does not scroll with the list of the qualities in landscape ([9f31eb9](https://github.com/MorpheApp/morphe-patches/commit/9f31eb9ccf9c3cdab7377bf082c2ec781db12ec8))
* **YouTube - Captions:** Preserve publisher styling and decouple appearance from Android settings ([#6240](https://github.com/MorpheApp/morphe-patches/issues/6240)) ([db79a4a](https://github.com/MorpheApp/morphe-patches/commit/db79a4ab4b11a8171168a025b9c208e16f00c752))
* **YouTube - Downloads:** Removing a video downloaded in-app downloads it again after the download mode is changed ([2742c56](https://github.com/MorpheApp/morphe-patches/commit/2742c56e4fac0d2fae3786936456bf8d746eb4ac))
* **YouTube - Feed card layout:** Back button closes the comments panel that the cards of the watch page open ([3fef181](https://github.com/MorpheApp/morphe-patches/commit/3fef181a24c8fe59df0948ff26319255050f569d))
* **YouTube - Feed card layout:** Playlists below the player keep the classic layout ([391a158](https://github.com/MorpheApp/morphe-patches/commit/391a158b9e3706f875d29aa68d370ffdca4e9bd5))
* **YouTube - Feed view count:** View count badge is not shown on some videos of a playlist of songs ([8f17c5e](https://github.com/MorpheApp/morphe-patches/commit/8f17c5eec56da65cbbe8e8d211acc3b47004b75d))
* **YouTube - Force animations:** Closing a floating menu with an image decoded by the GPU shows a snapshot failure toast ([e6eb526](https://github.com/MorpheApp/morphe-patches/commit/e6eb526d2b0ceb607341eaf8fca3ed537d476166))
* **YouTube - Ghost mode:** Fix watch page and Shorts failing to load when requests are anonymized ([#6268](https://github.com/MorpheApp/morphe-patches/issues/6268)) ([2cc58a5](https://github.com/MorpheApp/morphe-patches/commit/2cc58a5141fb679f6ba78ce38db5b4b1dac6aa60))
* **YouTube - Glass menus:** Top edge of the glass of the list of the qualities moves while the list scrolls in landscape ([90846f5](https://github.com/MorpheApp/morphe-patches/commit/90846f5bb7722e854cadcd9788d00ec0885daa8c))
* **YouTube - Glass thumbnail badges:** Duration badge of the videos of the watch history is not drawn as glass ([89e9f93](https://github.com/MorpheApp/morphe-patches/commit/89e9f937d273a4f64589865263be928055a742c8))
* **YouTube - Glass thumbnail badges:** View count badges lose their blur and outline while a channel opened from the home feed slides in ([af3ad1a](https://github.com/MorpheApp/morphe-patches/commit/af3ad1ae78a6b69bb782ddee46dd691474631ba6))
* **YouTube - Hide layout components:** "Hide tap and hold gradient" does not hide the gradient when sliding to speed up ([#6283](https://github.com/MorpheApp/morphe-patches/issues/6283)) ([494187a](https://github.com/MorpheApp/morphe-patches/commit/494187a379b2700f02f4d791ce5d5c611dd1daad))
* **YouTube - Interface ambient colors:** Cards are cut between glowing and dark while a playlist slides in ([09d7ae4](https://github.com/MorpheApp/morphe-patches/commit/09d7ae483f33159dc2eca79f9bf86a7ce3865d2b))
* **YouTube - Interface ambient colors:** Home feed cards show their blurred thumbnail while a channel opened from them slides in ([4dae631](https://github.com/MorpheApp/morphe-patches/commit/4dae631d64eecb995c87bc71772c097fe1032b0c))
* **YouTube - Interface ambient colors:** Image of the empty subscriptions feed does not glow ([b49956b](https://github.com/MorpheApp/morphe-patches/commit/b49956bd565992c20b097573a109aa15299067ef))
* **YouTube - Interface ambient colors:** Notifications do not glow with the colors of the home feed ([33ed227](https://github.com/MorpheApp/morphe-patches/commit/33ed2273b6f18a8aa9fd56af99c2fd146a447133))
* **YouTube - Interface ambient colors:** Part of the subscriptions feed turns black when the notifications tab is opened ([6ac22ad](https://github.com/MorpheApp/morphe-patches/commit/6ac22ada176132a8b1fea24d72fcc2fe69b2bc3f))
* **YouTube - Interface ambient colors:** Search bar of the home feed is black and the status bar of the 'You' tab is transparent while scrolling ([104c1a3](https://github.com/MorpheApp/morphe-patches/commit/104c1a3cb761e2ca33be43ae24b0ca21f11e6168))
* **YouTube - Interface ambient colors:** Search page opened from the home feed loses its glow when the app returns from the background ([0222938](https://github.com/MorpheApp/morphe-patches/commit/0222938271a5cacc8eec22100c72b785727426ff))
* **YouTube - Interface ambient colors:** Search pages and 'You' tab do not glow with the colors of the home feed ([6251691](https://github.com/MorpheApp/morphe-patches/commit/625169143150294d51914376c3d2852a9ac1b191))
* **YouTube - Interface ambient colors:** Status bar glow jumps to the colors of the last channel when a channel is opened from the home feed ([5fe8d22](https://github.com/MorpheApp/morphe-patches/commit/5fe8d22d0fb698f0ba701870ed3302efd3295fbc))
* **YouTube - Interface ambient colors:** Tabs bar of a channel shows a card of the home feed while going back with a gesture ([e219621](https://github.com/MorpheApp/morphe-patches/commit/e2196214a99dd939efd1b28bab0c59d2c3fe8cf0))
* **YouTube - Miniplayer:** Place the minimal bar for the new window after a rotation ([165cd62](https://github.com/MorpheApp/morphe-patches/commit/165cd62b1e5721bb9775019282aef74cc6ea69aa))
* **YouTube Music - Lyrics:** Open lyrics when the Lyrics button is scrolled off-screen ([#6307](https://github.com/MorpheApp/morphe-patches/issues/6307)) ([240d291](https://github.com/MorpheApp/morphe-patches/commit/240d291843d0da8b56ad474030b434ceb5811c7d))
* **YouTube Music - Third-party lyrics:** Keep translate-only and romanize-only mode on after a track with nothing to convert ([#6259](https://github.com/MorpheApp/morphe-patches/issues/6259)) ([05a8cba](https://github.com/MorpheApp/morphe-patches/commit/05a8cbaee6858adec6c3c34da77f068e66c8c4d6))
* **YouTube:** Background audio is muted on Android 17 after another activity of the app was opened ([6465423](https://github.com/MorpheApp/morphe-patches/commit/6465423bfc0dc028724d5c2e1ca07cb3ef64b55e))
