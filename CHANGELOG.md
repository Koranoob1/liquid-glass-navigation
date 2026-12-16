# Changelog

Unofficial Liquid Glass Navigation bundle, a full Morphe Patches derivative. Written by the build workflow; do not edit by hand.

## [3.0.163-dev.1](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.163-dev.1) (2026-12-16)

<!-- upstream: v2.7.0-dev.4 -->

Official Morphe Patches 2.7.0-dev.4:

### ✨ New Features

* **Reddit:** Add `Hide viewed posts` patch ([#6493](https://github.com/MorpheApp/morphe-patches/issues/6493)) ([6ffdbde](https://github.com/MorpheApp/morphe-patches/commit/6ffdbdee795b9e42540fd11afbb70bf4f5552ef0))
* **YouTube - Feed card layout:** Remove the card layouts ([b8a2704](https://github.com/MorpheApp/morphe-patches/commit/b8a270460a2827c3efd44b9d882ffd73225bbeec))
* **YouTube:** Add search to the Save to playlist menu and a Hide music playlists patch ([#6056](https://github.com/MorpheApp/morphe-patches/issues/6056)) ([197f5be](https://github.com/MorpheApp/morphe-patches/commit/197f5beb968f32a3d75c18586df9fd5ef9a74746))

### 🐛 Bug Fixes

* **YouTube - Ambient mode:** Feed cards drawn again under the watch page stay opaque in part after the player is minimized ([b65c0cf](https://github.com/MorpheApp/morphe-patches/commit/b65c0cf88a81400fe422475b1f549e47ff41a4ea))
* **YouTube - Force original audio:** 60 fps videos stutter after returning from faster playback to 1x ([#6512](https://github.com/MorpheApp/morphe-patches/issues/6512)) ([cfa966c](https://github.com/MorpheApp/morphe-patches/commit/cfa966c0daa45f5e64f06c09856f98c081c05ec6))
* **YouTube - Restore original titles:** Shorts shelf titles stay on the loading placeholder on 21.49+ ([2da1539](https://github.com/MorpheApp/morphe-patches/commit/2da15394b8019f0d9c6b5d9a5cd032aec2f89e2e))
* **YouTube - Spoof video streams:** Preserve playbackStartConfig from app player config ([#6510](https://github.com/MorpheApp/morphe-patches/issues/6510)) ([8a71666](https://github.com/MorpheApp/morphe-patches/commit/8a71666b15e1490513810e20edf497cac86c2c3a))
* **YouTube - Voice over translation:** Prevent late Edge speech from starting while paused ([#6517](https://github.com/MorpheApp/morphe-patches/issues/6517)) ([0d712c4](https://github.com/MorpheApp/morphe-patches/commit/0d712c490bcf99507d7c28600854b424520cac56))
* **YouTube / YouTube Music - Glass menus:** Sheets dragged on Samsung devices lose their blur ([6415755](https://github.com/MorpheApp/morphe-patches/commit/64157550660a818dc801eba16fbbac8ef9fc239a))
* **YouTube / YouTube Music - Video effects:** Effects make HDR videos too saturated ([2bd4774](https://github.com/MorpheApp/morphe-patches/commit/2bd4774575fe5ff19c3e637ce6a4d0b29fc92175))
* **YouTube Music - Apple Music player:** Show the thumbnail properly after reopening the player & Animated artwork ([#6522](https://github.com/MorpheApp/morphe-patches/issues/6522)) ([59d0758](https://github.com/MorpheApp/morphe-patches/commit/59d07588c5125e4a0db958d88143d12cb24eeed9))
* **YouTube:** First row of the subscriptions feed is under the filter bar on tablets ([0574a22](https://github.com/MorpheApp/morphe-patches/commit/0574a22a58c24c3fb257460e9cf50d477fee73f2))
* **YouTube:** Navigation bar shows the default buttons until the home feed loads on 21.31 - 21.35 ([02cb70f](https://github.com/MorpheApp/morphe-patches/commit/02cb70f9fc2d0c56b816b4a8d91853f7fabbe19e))

## [3.0.160-dev.1](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.160-dev.1) (2026-12-16)

<!-- upstream: v2.7.0-dev.3 v2.7.0-dev.2 -->

Official Morphe Patches 2.7.0-dev.3:

### ✨ New Features

* **YouTube - Captions:** Rework caption architecture for reliability and performance ([#6499](https://github.com/MorpheApp/morphe-patches/issues/6499)) ([535c148](https://github.com/MorpheApp/morphe-patches/commit/535c14890d255b81d10727cac0b5f2f6d0969b72))

### 🐛 Bug Fixes

* **YouTube - Ambient mode:** Keep the channel colors on its about page ([1556ff0](https://github.com/MorpheApp/morphe-patches/commit/1556ff01ae97fbbda89200448a10f18061188a92))
* **YouTube - Captions:** Patching fails on YouTube 20.26 ([f1a894b](https://github.com/MorpheApp/morphe-patches/commit/f1a894b601d0bc5eca88a67195576e0b12680c4c))
* **YouTube - Force animations:** Icons of a closing floating menu turn into white squares ([bfe64a2](https://github.com/MorpheApp/morphe-patches/commit/bfe64a22ac23a3ee46f0bb1897e27fe34a022200))
* **YouTube - Fullscreen video scale:** App crashes at launch with "Captions in picture-in-picture" on ([62677b0](https://github.com/MorpheApp/morphe-patches/commit/62677b03da96d6e795e81d8988bef29f56428e58))
* **YouTube - Glass thumbnail badges:** RenderNext duration badge has extra space on its left ([160e455](https://github.com/MorpheApp/morphe-patches/commit/160e4556b0bfeeddffc5eeadd6752c7c77a948a4))
* **YouTube - Hide layout components:** Mixes are not hidden in search with RenderNext ([#6503](https://github.com/MorpheApp/morphe-patches/issues/6503)) ([a953c3c](https://github.com/MorpheApp/morphe-patches/commit/a953c3c3a0a056f50dee386c51f6f90aa7c45244))
* **YouTube - Hide layout components:** Post dislike button and comments preview are not hidden with RenderNext ([#6494](https://github.com/MorpheApp/morphe-patches/issues/6494)) ([cc32abf](https://github.com/MorpheApp/morphe-patches/commit/cc32abf35f1e299bb93d3a428d9ea90e12ee41fc))
* **YouTube - Keyword content filter:** Shorts drawn by RenderNext are not hidden in search ([#6506](https://github.com/MorpheApp/morphe-patches/issues/6506)) ([5a8075d](https://github.com/MorpheApp/morphe-patches/commit/5a8075d40b1213ac2f0775ec842a346af1623757))
* **YouTube - Restore original titles:** Title placeholder of a RenderNext card laid out before it is shown can stay instead of the title ([1852c80](https://github.com/MorpheApp/morphe-patches/commit/1852c80e7e1efa2f1574fe8d5086eb65779b3743))
* **YouTube:** Restore video flyout menu items across RenderNext layouts ([#6489](https://github.com/MorpheApp/morphe-patches/issues/6489)) ([af917c1](https://github.com/MorpheApp/morphe-patches/commit/af917c17a7bc96a8357b7a70bed47bdd80e3252e))
* **YouTube:** Video of a feed played inline keeps playing in the background without media notification and headset buttons ([e832e74](https://github.com/MorpheApp/morphe-patches/commit/e832e7439538fd4568e8eb819274554edc9adbf7)), closes [#6396](https://github.com/MorpheApp/morphe-patches/issues/6396)

Official Morphe Patches 2.7.0-dev.2:

### ✨ New Features

* **YouTube - Captions:** Add "Captions in miniplayer" setting ([#6486](https://github.com/MorpheApp/morphe-patches/issues/6486)) ([78cbe8e](https://github.com/MorpheApp/morphe-patches/commit/78cbe8eb070accd82ff56a1e51d72bb22883f0cf))
* **YouTube:** Dim player toggle buttons while their feature is off ([e6a61b0](https://github.com/MorpheApp/morphe-patches/commit/e6a61b0cafad33bbcafd323fcb582b89a6c80f30))

### 🐛 Bug Fixes

* Drop trailing periods and long dashes from strings ([59dbd8a](https://github.com/MorpheApp/morphe-patches/commit/59dbd8abaabc35e922e1a81f21f387d56c0ec7d4))
* **YouTube - Ambient mode:** Fix RenderNext card backdrops and channel colors ([#6481](https://github.com/MorpheApp/morphe-patches/issues/6481)) ([d3e1812](https://github.com/MorpheApp/morphe-patches/commit/d3e18123b1e344d01a8768790035c8807865b4a4))
* **YouTube - Ambient mode:** Shorts glow stays after switching tabs and spreads under the comments ([#6478](https://github.com/MorpheApp/morphe-patches/issues/6478)) ([d7bf48b](https://github.com/MorpheApp/morphe-patches/commit/d7bf48b65bcec6f56ba746ab033f144d8db6c8cf))
* **YouTube - Ambient mode:** Top bar of the home feed turns dark after scrolling or leaving the Shorts ([#6479](https://github.com/MorpheApp/morphe-patches/issues/6479)) ([0654992](https://github.com/MorpheApp/morphe-patches/commit/0654992a0edcee10235b4e0113fddfd00c73e5b7))
* **YouTube - Captions:** Hide PiP captions while the PiP setting is off ([#6466](https://github.com/MorpheApp/morphe-patches/issues/6466)) ([7b0df58](https://github.com/MorpheApp/morphe-patches/commit/7b0df585e8610c8aa722d38ef0be00649ca5f42e))
* **YouTube - Client side queue:** Multiple fixes and enhancements ([#6440](https://github.com/MorpheApp/morphe-patches/issues/6440)) ([5373dd4](https://github.com/MorpheApp/morphe-patches/commit/5373dd45d51da7b4d96ddd9eb83c41136de78f9b))
* **YouTube - DeArrow:** Load the original thumbnail of RenderNext cards when the icon is tapped ([1916d7d](https://github.com/MorpheApp/morphe-patches/commit/1916d7d07bac283c083444e402e28ee9a760dba7))
* **YouTube - Disable auto feed refresh:** Playlists do not refresh automatically after they become outdated ([f72b970](https://github.com/MorpheApp/morphe-patches/commit/f72b9709c54476e5d50b84620a84405469772909)), closes [#6437](https://github.com/MorpheApp/morphe-patches/issues/6437)
* **YouTube - Feed card layout:** Feed cards that YouTube sends blend into the page with the interface ambient colors and the light theme ([18d2f15](https://github.com/MorpheApp/morphe-patches/commit/18d2f1525690afe7b14827d172a2403b58691af6))
* **YouTube - Ghost mode:** Like Shorts with the Like and Dislike buttons in one item instead of signing in ([22695ac](https://github.com/MorpheApp/morphe-patches/commit/22695acd30c1623979f5ed03507c4f110e4bf29e)), closes [#6350](https://github.com/MorpheApp/morphe-patches/issues/6350)
* **YouTube - Ghost mode:** Shorten toasts and drop long dashes ([7a704fc](https://github.com/MorpheApp/morphe-patches/commit/7a704fc377b33c2ae350e3173b2586cf37dba0e8))
* **YouTube - Hide layout components:** Comment buttons are not hidden with RenderNext ([#6482](https://github.com/MorpheApp/morphe-patches/issues/6482)) ([73b2d0e](https://github.com/MorpheApp/morphe-patches/commit/73b2d0ef0107be9f7c9d3eca45dc9471fdda134a))
* **YouTube - Hide layout components:** Info cards section parts are not hidden in the description with RenderNext ([#6465](https://github.com/MorpheApp/morphe-patches/issues/6465)) ([c245f64](https://github.com/MorpheApp/morphe-patches/commit/c245f645ebad5ebe650c469363e1cd68c88ea650))
* **YouTube - Hide layout components:** Movies page is empty with "Hide movies section" ([#6472](https://github.com/MorpheApp/morphe-patches/issues/6472)) ([d7d8f53](https://github.com/MorpheApp/morphe-patches/commit/d7d8f53c3379b5f621bc5ce1648a0486b777fc85))
* **YouTube - Hide layout components:** Preview comment and comment cards are not hidden with RenderNext ([#6492](https://github.com/MorpheApp/morphe-patches/issues/6492)) ([982e8f5](https://github.com/MorpheApp/morphe-patches/commit/982e8f5fbf076856ba8cc1690021ce1a65fb5be7))
* **YouTube - Hide video action buttons:** Like button is not hidden with RenderNext when every button is hidden ([#6467](https://github.com/MorpheApp/morphe-patches/issues/6467)) ([a3fedf4](https://github.com/MorpheApp/morphe-patches/commit/a3fedf4ee1d8e5460d5a7d6ce05043a4ea02865d))
* **YouTube - Playback speed:** Old playback speed menu cannot be dragged down to close it ([a0bac0e](https://github.com/MorpheApp/morphe-patches/commit/a0bac0e262c0c447156a5cb5045e6f5142fc367e))
* **YouTube - Restore original titles:** Show the loading title on RenderNext cards ([b5109db](https://github.com/MorpheApp/morphe-patches/commit/b5109db5a242757ec850372f050493eee401911a))
* **YouTube - Seekbar:** Support RenderNext side, inline, and rounded thumbnails when scrubbing ([#6470](https://github.com/MorpheApp/morphe-patches/issues/6470)) ([39edb37](https://github.com/MorpheApp/morphe-patches/commit/39edb3757ec1839bccf69de30b6e474ef8d72a8a))
* **YouTube / YouTube Music - Glass menus:** Menus that grow after they are shown, such as the menu of the player with items of Morphe, are blurred only in part on Samsung devices ([c760a88](https://github.com/MorpheApp/morphe-patches/commit/c760a88a2a5ae825c18db543a63311b6fbbf6db9))
* **YouTube / YouTube Music - Skip silence:** Videos and livestreams without sound play in a few seconds ([25e984e](https://github.com/MorpheApp/morphe-patches/commit/25e984ed56ba1aba3a37a04271bc1ba95d038a26))
* **YouTube:** Lists of pages and menus already closed stay in memory, the app stutters more and more and runs out of memory ([928db3f](https://github.com/MorpheApp/morphe-patches/commit/928db3f5c4759d38a760a87aa7ee85c4dd56f9b7))

## [3.0.158-dev.1](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.158-dev.1) (2026-12-15)

<!-- upstream: v2.7.0-dev.1 v2.6.1-dev.1 v2.6.0 v2.6.0-dev.15 v2.6.0-dev.14 -->

Official Morphe Patches 2.7.0-dev.1:

### ✨ New Features

* **Reddit:** Add `Chat bubbles` patch ([#6426](https://github.com/MorpheApp/morphe-patches/issues/6426)) ([d562f72](https://github.com/MorpheApp/morphe-patches/commit/d562f72be3acd8486fad920bffecb264a359357a))
* **Reddit:** Add `Disable swipe to delete notifications` patch ([#6398](https://github.com/MorpheApp/morphe-patches/issues/6398)) ([2a50fd2](https://github.com/MorpheApp/morphe-patches/commit/2a50fd25901839b1f067b036552e34cd6edbb7b5))
* **Settings:** Auto-export the settings to a file ([#6346](https://github.com/MorpheApp/morphe-patches/issues/6346)) ([128f3ba](https://github.com/MorpheApp/morphe-patches/commit/128f3ba8bcc22d5b010f6c904ca42003c39836ea))
* **YouTube - DeArrow:** Add `Anonymize DeArrow usage` setting ([#6436](https://github.com/MorpheApp/morphe-patches/issues/6436)) ([34574cf](https://github.com/MorpheApp/morphe-patches/commit/34574cf9b9b070298e6e59c3a15a7b9dd6d156d4))
* **YouTube - Ghost mode:** Redraw the icons to match the player buttons ([#6431](https://github.com/MorpheApp/morphe-patches/issues/6431)) ([a45e49c](https://github.com/MorpheApp/morphe-patches/commit/a45e49ce9e4ca00ecca5cf36922594cfcbac36e4))
* **YouTube - Save to Watch later:** Save videos with the command of the app ([cc70dc3](https://github.com/MorpheApp/morphe-patches/commit/cc70dc3b15d0677913b0bfdb76f81bcb4931901b))
* **YouTube Music:** Add `Apple Music player` patch ([#6323](https://github.com/MorpheApp/morphe-patches/issues/6323)) ([9092a91](https://github.com/MorpheApp/morphe-patches/commit/9092a9121ca0839c0bba74d9917074b22f1c003c))
* **YouTube Music:** Add `Ask Music` patch ([#6285](https://github.com/MorpheApp/morphe-patches/issues/6285)) ([e856faf](https://github.com/MorpheApp/morphe-patches/commit/e856faf914e118d49bd869fef30efeaf7754068f))
* **YouTube Music:** Add `Player view count` patch ([#6402](https://github.com/MorpheApp/morphe-patches/issues/6402)) ([4c89df3](https://github.com/MorpheApp/morphe-patches/commit/4c89df3e7ac120a0bf51f3207523aa572a218335))

### 🐛 Bug Fixes

* **Reddit - Navigation bar:** Fill shortcut icons when selected ([#6419](https://github.com/MorpheApp/morphe-patches/issues/6419)) ([f3bf4d2](https://github.com/MorpheApp/morphe-patches/commit/f3bf4d2cc3bd1af424aa46cec203456981535185))
* **Reddit - Navigation bar:** Hide the profile ring when a shortcut is selected ([#6420](https://github.com/MorpheApp/morphe-patches/issues/6420)) ([e5c1e15](https://github.com/MorpheApp/morphe-patches/commit/e5c1e15623347915e732179851802fbb1f4b65d7))
* **Settings:** Search bar of sub-pages is too tall ([7e51fbc](https://github.com/MorpheApp/morphe-patches/commit/7e51fbcbcb7ead48a7d46c9d1f8351bed2000634))
* **Spoof video stream:** Read gzip compressed SABR request bodies ([#6439](https://github.com/MorpheApp/morphe-patches/issues/6439)) ([cdfca54](https://github.com/MorpheApp/morphe-patches/commit/cdfca5403230d20afea9d9b60903a4c5fed1c696))
* **YouTube - Client side queue:** Restore adding videos from Home feed ([#6418](https://github.com/MorpheApp/morphe-patches/issues/6418)) ([35f5963](https://github.com/MorpheApp/morphe-patches/commit/35f5963dd4a9c7336cbf273d73fc1bd42c359e6c))
* **YouTube - DeArrow:** Restore DeArrow titles and icon taps on RenderNext ([#6454](https://github.com/MorpheApp/morphe-patches/issues/6454)) ([b6420a5](https://github.com/MorpheApp/morphe-patches/commit/b6420a57bca7bab04dec6fae761f28b0abfb3b79))
* **YouTube - Ghost mode:** Stop anonymized requests from turning Autoplay on ([#6406](https://github.com/MorpheApp/morphe-patches/issues/6406)) ([b21d5b3](https://github.com/MorpheApp/morphe-patches/commit/b21d5b38f4d56f794ae3fb50f162b48389ae65c9))
* **YouTube - Hide layout components:** Chapters card and products label are not hidden in search with RenderNext ([#6438](https://github.com/MorpheApp/morphe-patches/issues/6438)) ([e7af531](https://github.com/MorpheApp/morphe-patches/commit/e7af531179879010419d1b08db99699574c627cb))
* **YouTube - Hide layout components:** Community posts are not hidden in the feed with RenderNext ([#6421](https://github.com/MorpheApp/morphe-patches/issues/6421)) ([4bc3d94](https://github.com/MorpheApp/morphe-patches/commit/4bc3d9439b88bf7319a9d344dc3d52b2319a61a3))
* **YouTube - Hide Shorts components:** Mouse wheel scrolls Shorts when "Disable vertical swiping" is on ([#6452](https://github.com/MorpheApp/morphe-patches/issues/6452)) ([1eb3012](https://github.com/MorpheApp/morphe-patches/commit/1eb3012a4e8a0449726ff9f3d89ddedf2168fcb3))
* **YouTube - Hold gesture:** Keep speed lock badge on the player ([#6455](https://github.com/MorpheApp/morphe-patches/issues/6455)) ([22663fc](https://github.com/MorpheApp/morphe-patches/commit/22663fc54ddceda57b3427675ff4d797355d9ad0))
* **YouTube / YT Music - Discord Rich Presence:** Log in to Discord in a WebView with root mounted installs ([#6442](https://github.com/MorpheApp/morphe-patches/issues/6442)) ([4409e34](https://github.com/MorpheApp/morphe-patches/commit/4409e3411a14d1a176195bbea4a9f1985cb65edc))
* **YouTube Music - Android Auto:** Improve Home loading, startup and search ([#6390](https://github.com/MorpheApp/morphe-patches/issues/6390)) ([7957a67](https://github.com/MorpheApp/morphe-patches/commit/7957a6717e223baee670b79512a565f6ef582958))
* **YouTube Music - Lyrics:** Keep synced words when a section label carries its own timings ([#6425](https://github.com/MorpheApp/morphe-patches/issues/6425)) ([3681355](https://github.com/MorpheApp/morphe-patches/commit/36813552987ac82643bacc9f16992b52d5aa6f2f))
* **YouTube:** Restore flyout buttons of classic cards drawn by RenderNext ([#6446](https://github.com/MorpheApp/morphe-patches/issues/6446)) ([093bdf8](https://github.com/MorpheApp/morphe-patches/commit/093bdf8c7e8024949b948d003229d4c72579f8b7))
* **YouTube:** Various RenderNext layout fixes ([#6427](https://github.com/MorpheApp/morphe-patches/issues/6427)) ([ad3875f](https://github.com/MorpheApp/morphe-patches/commit/ad3875fc7905bfe38326586c653451be37943bec))

Official Morphe Patches 2.6.1-dev.1:

### 🐛 Bug Fixes

* **YouTube:** RenderNext support ([#6375](https://github.com/MorpheApp/morphe-patches/issues/6375)) ([23c1f0d](https://github.com/MorpheApp/morphe-patches/commit/23c1f0d31f22b632e98b0c6dd5a38f58ea697d2e))

Official Morphe Patches 2.6.0:

### ✨ New Features

* **GmsCore support:** Add "Sign in to Google apps" setting ([#6189](https://github.com/MorpheApp/morphe-patches/issues/6189)) ([ff94048](https://github.com/MorpheApp/morphe-patches/commit/ff94048b8bfb60434ea0b5fe00af6ef9c1dca62e))
* **GmsCore support:** Open the MicroG updater to update MicroG ([f1e8800](https://github.com/MorpheApp/morphe-patches/commit/f1e88000745ad8843231ff7d1f4468681ac642c3))
* **Reddit - Custom Feeds sidebar row:** Show Custom Feeds as a collapsible section with your custom feeds ([#5808](https://github.com/MorpheApp/morphe-patches/issues/5808)) ([6f1f148](https://github.com/MorpheApp/morphe-patches/commit/6f1f1488aa0ed13398b7c8ac1a245ef833e24f0d))
* **Reddit - Customize navigation bar:** Add Search button side setting ([#6065](https://github.com/MorpheApp/morphe-patches/issues/6065)) ([0229d36](https://github.com/MorpheApp/morphe-patches/commit/0229d365685579de482feb5970031a9810a420b1))
* **Reddit - Customize navigation bar:** Up-to-date presets, HarmonyOS preset and My preset ([#6027](https://github.com/MorpheApp/morphe-patches/issues/6027)) ([7221ad2](https://github.com/MorpheApp/morphe-patches/commit/7221ad2c2b7a3a119578add662a4cb10b0de6a1c))
* **Reddit - Feed auto-scroll:** Play/pause button in the navigation bar ([#6165](https://github.com/MorpheApp/morphe-patches/issues/6165)) ([06fbf21](https://github.com/MorpheApp/morphe-patches/commit/06fbf21fee1f3c981469107664c25eca90ba8731))
* **Reddit - Glass navigation bar:** Add Shine, Readability, Grain, Refraction and Sliding selection ([#5907](https://github.com/MorpheApp/morphe-patches/issues/5907)) ([4aae9d7](https://github.com/MorpheApp/morphe-patches/commit/4aae9d7eaa9dedcaf4f11f5a24832cf584117614))
* **Reddit - Hide comment flairs and badges:** Add option to hide user avatars in comments ([#6070](https://github.com/MorpheApp/morphe-patches/issues/6070)) ([6792d65](https://github.com/MorpheApp/morphe-patches/commit/6792d65eb9817ebcc396b598adff17e13d6f35cb))
* **Reddit - Hide navigation buttons:** Saved shortcut that opens your profile's Saved tab ([#5924](https://github.com/MorpheApp/morphe-patches/issues/5924)) ([eb9f67e](https://github.com/MorpheApp/morphe-patches/commit/eb9f67e8d0d86df6fa20dcde32854e9fc9991efe))
* **Reddit - See-through status bar:** Add option to turn off the status bar fade ([#5930](https://github.com/MorpheApp/morphe-patches/issues/5930)) ([0e58dd4](https://github.com/MorpheApp/morphe-patches/commit/0e58dd41c694519dec25b1a3c775b01ebcaa01a1))
* **Reddit - Settings:** Add Morphe settings name setting ([#5840](https://github.com/MorpheApp/morphe-patches/issues/5840)) ([37e9e9b](https://github.com/MorpheApp/morphe-patches/commit/37e9e9bb976fd92e0ee7c26ce309be2ce1a1c0f9))
* **Reddit - Subreddit filters:** Add option to hide posts by community name regex ([#6212](https://github.com/MorpheApp/morphe-patches/issues/6212)) ([68c86c4](https://github.com/MorpheApp/morphe-patches/commit/68c86c4f629a3604d956f43ea19d5b290d390a34))
* **Reddit:** Add "Collapsed page headers" patch ([#5804](https://github.com/MorpheApp/morphe-patches/issues/5804)) ([0da578e](https://github.com/MorpheApp/morphe-patches/commit/0da578eddf6eed7c90ab3b2b7680ef324ccae08d))
* **Reddit:** Add `Downloads` patch ([#6098](https://github.com/MorpheApp/morphe-patches/issues/6098)) ([4d153f8](https://github.com/MorpheApp/morphe-patches/commit/4d153f8219ca46dba36f2554636c7c26a0cfec72))
* **Reddit:** Add `Hide exit hint` patch ([#5841](https://github.com/MorpheApp/morphe-patches/issues/5841)) ([55a0af2](https://github.com/MorpheApp/morphe-patches/commit/55a0af2c24d00abb5e4428d4818ee883cd333332))
* **Reddit:** Add `Hide in-app toasts` patch ([#6300](https://github.com/MorpheApp/morphe-patches/issues/6300)) ([569af2e](https://github.com/MorpheApp/morphe-patches/commit/569af2ea698145adaa507517a27bd2e5cec5408b))
* **Reddit:** Add `Navigation label size` patch ([#6235](https://github.com/MorpheApp/morphe-patches/issues/6235)) ([e092117](https://github.com/MorpheApp/morphe-patches/commit/e092117445b7085d5c901afe2c049169bac11d20))
* **Reddit:** Add `Rounded post cards` patch ([#6176](https://github.com/MorpheApp/morphe-patches/issues/6176)) ([898ee98](https://github.com/MorpheApp/morphe-patches/commit/898ee98e0570232cf49a272acf0c67fa5bdfcfd4))
* **Reddit:** Add `Saved tab in Home` patch ([#6297](https://github.com/MorpheApp/morphe-patches/issues/6297)) ([1402380](https://github.com/MorpheApp/morphe-patches/commit/14023800ae35cd4d30892dcd000fee8de415352b))
* **Reddit:** Add `Show post text in feed` patch ([#5897](https://github.com/MorpheApp/morphe-patches/issues/5897)) ([513a6b3](https://github.com/MorpheApp/morphe-patches/commit/513a6b319cb24a51dcfbf71988504fc2e7d13e0a))
* **Reddit:** Add `Snap feed scrolling` patch ([#5902](https://github.com/MorpheApp/morphe-patches/issues/5902)) ([44933fe](https://github.com/MorpheApp/morphe-patches/commit/44933fe31375285f873ae133c2d34fabc5e862ba))
* **Reddit:** Add `Volume key navigation` patch ([#5805](https://github.com/MorpheApp/morphe-patches/issues/5805)) ([a0ae101](https://github.com/MorpheApp/morphe-patches/commit/a0ae101755d550392f18ca9ef08d0347b0607cc6))
* **Reddit:** Add option to open posts in a bottom sheet, and open the profile from the top bar profile button over the current tab ([#5803](https://github.com/MorpheApp/morphe-patches/issues/5803)) ([374eeab](https://github.com/MorpheApp/morphe-patches/commit/374eeabfb3e517363b12d58eae608357d0fbfbaf))
* Replace the remaining system dialogs with Morphe dialogs ([f6a8ac7](https://github.com/MorpheApp/morphe-patches/commit/f6a8ac7921bde11915f63c1b4735899b97527faa))
* **Settings - Credits:** Add contributor popout menu summarizing their contributions to Morphe ([#6109](https://github.com/MorpheApp/morphe-patches/issues/6109)) ([a390d55](https://github.com/MorpheApp/morphe-patches/commit/a390d55da6dd8e99fd98805b2abff64e2331bf98))
* **Settings:** Animate AI search bar ([#6048](https://github.com/MorpheApp/morphe-patches/issues/6048)) ([135ae6f](https://github.com/MorpheApp/morphe-patches/commit/135ae6f29a09bbf581027e30a80bf6b6534be1f7))
* **Settings:** Morphe Search hint and AI glow on the new search bars ([#6222](https://github.com/MorpheApp/morphe-patches/issues/6222)) ([be3ba4a](https://github.com/MorpheApp/morphe-patches/commit/be3ba4aa38874970ee435727f8fce6d97479f4a8))
* **Settings:** Search on every settings page ([#6220](https://github.com/MorpheApp/morphe-patches/issues/6220)) ([b31821d](https://github.com/MorpheApp/morphe-patches/commit/b31821d1839944108e5363e9454211cc2780f97e))
* **Settings:** Use Morphe dialogs for caption languages and lists ([baa6881](https://github.com/MorpheApp/morphe-patches/commit/baa68810eed3ea4895cb69afc35685dcbbfbc7e9))
* Use the same design for all dialogs and bottom sheets ([aa7d624](https://github.com/MorpheApp/morphe-patches/commit/aa7d624d527fabe3583556b256d5505bf785f8cc))
* **YouTube - Ambient mode:** Add `Interface ambient colors` setting ([#5968](https://github.com/MorpheApp/morphe-patches/issues/5968)) ([1c8cdf6](https://github.com/MorpheApp/morphe-patches/commit/1c8cdf6035ca3668466cf4bf16515e2550f1a258))
* **YouTube - Ambient mode:** Add `Shorts ambient mode` setting ([#5946](https://github.com/MorpheApp/morphe-patches/issues/5946)) ([426d58d](https://github.com/MorpheApp/morphe-patches/commit/426d58dafd0eb98044c2763f7f23cdf548d55b21))
* **YouTube - Ambient mode:** Add battery saving mode for Enhanced Ambient mode ([#6095](https://github.com/MorpheApp/morphe-patches/issues/6095)) ([731d1e4](https://github.com/MorpheApp/morphe-patches/commit/731d1e4d028d0eebb544dca3e2e4fca5bc0b7f07))
* **YouTube - Ambient mode:** Improve defaults, highlight glare, placement, and fade-in ([#6085](https://github.com/MorpheApp/morphe-patches/issues/6085)) ([7f72564](https://github.com/MorpheApp/morphe-patches/commit/7f725647033804266b8b954362ad78dd82915cc0))
* **YouTube - Ambient mode:** With "Enhanced Ambient mode", the cards of "Feed card layout" below the player are see-through as on the home feed with "Interface ambient colors" ([1806114](https://github.com/MorpheApp/morphe-patches/commit/1806114bcf4df3e8ab6da55ed9f8b552e67a40bc))
* **YouTube - Android Auto parked app mode:** Add "Enable Parked Mode (Game Mode)" option ([#6262](https://github.com/MorpheApp/morphe-patches/issues/6262)) ([711bb37](https://github.com/MorpheApp/morphe-patches/commit/711bb376f670d2a8f460582ef2449fbb45eafc81))
* **YouTube - Captions:** Add ASS/SSA support for NekoCap ([#5860](https://github.com/MorpheApp/morphe-patches/issues/5860)) ([aac80a7](https://github.com/MorpheApp/morphe-patches/commit/aac80a74277e086a175e60d77df8c0bb0003ac94))
* **YouTube - Captions:** Add custom font support ([#6054](https://github.com/MorpheApp/morphe-patches/issues/6054)) ([25074f9](https://github.com/MorpheApp/morphe-patches/commit/25074f9d6fd39cf81aa931a50bc45776aa8f83a7))
* **YouTube - Captions:** Improve caption languages, playback, formatting and customization ([#5788](https://github.com/MorpheApp/morphe-patches/issues/5788)) ([bcfc81b](https://github.com/MorpheApp/morphe-patches/commit/bcfc81b99f09b3ad338586303d627542f87c5196))
* **YouTube - Change start page:** Add "Your videos", "Premium member hub", "Purchases" ([35502c7](https://github.com/MorpheApp/morphe-patches/commit/35502c7981927bcd88d472318b0f9d05fdadc6c7))
* **YouTube - Force animations:** Fade and zoom the floating menus in and out also when the animations are set to default ([ee7f079](https://github.com/MorpheApp/morphe-patches/commit/ee7f079e346dc63cf510e382a1b22ebbc8bb1e15))
* **YouTube - Force animations:** Fade and zoom the floating menus in and out when the animations are always on ([57e2559](https://github.com/MorpheApp/morphe-patches/commit/57e255963518dc84dc57817c981676b0e04c2e2e))
* **YouTube - Force animations:** Floating menus open out of the button that opens them and close back into it ([985e506](https://github.com/MorpheApp/morphe-patches/commit/985e50693693a80568214661d1bb2f9ab7dc1cc9))
* **YouTube - Force animations:** Move the seekbar progress continuously unless the animations are forced off ([9a81c72](https://github.com/MorpheApp/morphe-patches/commit/9a81c720c1d723eb62f286fbbce08499260865de))
* **YouTube - Ghost mode:** Allow commenting while Ghost mode is active ([#6269](https://github.com/MorpheApp/morphe-patches/issues/6269)) ([9337280](https://github.com/MorpheApp/morphe-patches/commit/9337280b781faf69dac5fb9312502d96da87bd28))
* **YouTube - Ghost mode:** Hide Discord Rich Presence while Ghost mode is on ([#6282](https://github.com/MorpheApp/morphe-patches/issues/6282)) ([bf401ef](https://github.com/MorpheApp/morphe-patches/commit/bf401ef3d7fea5b9e25bbc69872bc5a199baed55))
* **YouTube - Ghost mode:** Restore Subscribe, Shorts like/dislike, and fullscreen Save buttons ([#6270](https://github.com/MorpheApp/morphe-patches/issues/6270)) ([cd1821f](https://github.com/MorpheApp/morphe-patches/commit/cd1821f3dcce745407e1a414b18e7e8fba834736))
* **YouTube - Ghost mode:** Save Ghost mode videos to YouTube watch history ([#6043](https://github.com/MorpheApp/morphe-patches/issues/6043)) ([a8ab87f](https://github.com/MorpheApp/morphe-patches/commit/a8ab87f0831085c7a1cf356ea020c2c078df5093))
* **YouTube - Hide ads:** Hide YouTube Premium promotions in the Shorts player ([935cf8d](https://github.com/MorpheApp/morphe-patches/commit/935cf8d4bcf32a9965a50ad797515b5543a5e67a))
* **YouTube - Hide layout components:** Add "Show 'All messages'" setting for live chat ([#6103](https://github.com/MorpheApp/morphe-patches/issues/6103)) ([7cd60c7](https://github.com/MorpheApp/morphe-patches/commit/7cd60c7af193b75acff00f5d078e3a944e0ea6ea))
* **YouTube - Hide layout components:** Add settings to hide 'Visit channel', 'Visit Community' and 'View channel' buttons ([#6075](https://github.com/MorpheApp/morphe-patches/issues/6075)) ([81be707](https://github.com/MorpheApp/morphe-patches/commit/81be707c4428d743d4907833e0d51802ea226a4d))
* **YouTube - Hide layout components:** Add unwatched video filter ([#5896](https://github.com/MorpheApp/morphe-patches/issues/5896)) ([8bd9d56](https://github.com/MorpheApp/morphe-patches/commit/8bd9d5683aa27f07339589170e925d5c0c867214))
* **YouTube - Hide layout components:** Choose where to hide community posts ([cb075ed](https://github.com/MorpheApp/morphe-patches/commit/cb075ed79e9eabad841e946715e213560d588c1b))
* **YouTube - Hide Shorts components:** Add "Disable vertical swiping" setting ([#6164](https://github.com/MorpheApp/morphe-patches/issues/6164)) ([e382fe7](https://github.com/MorpheApp/morphe-patches/commit/e382fe7473d17f2264e8cf04f1437c3cfb6aca6c))
* **YouTube - Navigation bar:** Add "Hide You button" setting ([#6133](https://github.com/MorpheApp/morphe-patches/issues/6133)) ([e459216](https://github.com/MorpheApp/morphe-patches/commit/e459216f8f6f6bf19ec977ccb54de5e0da0a9c20))
* **YouTube - Niconico comments:** Add font color, comment filter, and auto-translation ([#6129](https://github.com/MorpheApp/morphe-patches/issues/6129)) ([541d30a](https://github.com/MorpheApp/morphe-patches/commit/541d30a0252c12bf132b46c454a2fb368b955206))
* **YouTube - Seekbar:** Add "Scrub thumbnails to preview" setting ([#6213](https://github.com/MorpheApp/morphe-patches/issues/6213)) ([fd02ff9](https://github.com/MorpheApp/morphe-patches/commit/fd02ff98fd0271021cbb2a7c65466248fd2e9f4b))
* **YouTube - Seekbar:** Show thumbnail scrub bar on hold, add preview-only option, and keep bar left-to-right in RTL ([#6277](https://github.com/MorpheApp/morphe-patches/issues/6277)) ([93c66ca](https://github.com/MorpheApp/morphe-patches/commit/93c66ca0aa6a2cfd262a5b40f3cbf1fbef4fb678))
* **YouTube - Smooth seekbar:** Buffered part of the seekbar grows with a transition ([f70f526](https://github.com/MorpheApp/morphe-patches/commit/f70f526ba6034dfd9e3c867faca393a2d4de4f33))
* **YouTube - SponsorBlock:** Use one player button to vote on and create segments ([#6374](https://github.com/MorpheApp/morphe-patches/issues/6374)) ([b0d5263](https://github.com/MorpheApp/morphe-patches/commit/b0d5263f467b47b811eb5a36752598d39c564f3d))
* **YouTube / YT Music / Reddit:** Add `Settings assistant` patch ([#5927](https://github.com/MorpheApp/morphe-patches/issues/5927)) ([33166eb](https://github.com/MorpheApp/morphe-patches/commit/33166ebf9274036b8d84f0f3bce8ce0daebdb0a6))
* **YouTube Music - Animated artwork:** Add full-screen animated player mode ([#6190](https://github.com/MorpheApp/morphe-patches/issues/6190)) ([f9079d9](https://github.com/MorpheApp/morphe-patches/commit/f9079d94ad07f5cfbed12fbec895924be64e874b))
* **YouTube Music - Animated artwork:** Add Spotify animated background setting ([#5858](https://github.com/MorpheApp/morphe-patches/issues/5858)) ([876d101](https://github.com/MorpheApp/morphe-patches/commit/876d101dd6f28057bac449fd7736ae3509c55783))
* **YouTube Music - Animated artwork:** Add Yandex Music animated artwork ([#6001](https://github.com/MorpheApp/morphe-patches/issues/6001)) ([5993c2f](https://github.com/MorpheApp/morphe-patches/commit/5993c2f1b88aa0d5fda76532a4a30b2314233b48))
* **YouTube Music - Change start page:** Add "Device files", "Downloads", "Moods and genres", "New releases", "Uploads" ([ef39987](https://github.com/MorpheApp/morphe-patches/commit/ef39987cd25f73488d9e332a1b48269db3c944b0))
* **YouTube Music - Navigation Bar:** Add buttons order ([#6332](https://github.com/MorpheApp/morphe-patches/issues/6332)) ([677c928](https://github.com/MorpheApp/morphe-patches/commit/677c928a96f74dd187bb92055337c43d8ee3492a))
* **YouTube Music - Navigation Bar:** Add option to show Downloads button in navigation bar ([#6308](https://github.com/MorpheApp/morphe-patches/issues/6308)) ([c466eae](https://github.com/MorpheApp/morphe-patches/commit/c466eae933e6ae2204892eba05679b32411ee355))
* **YouTube Music - Open other music player links:** Add TIDAL music link support ([#6362](https://github.com/MorpheApp/morphe-patches/issues/6362)) ([43ee1c4](https://github.com/MorpheApp/morphe-patches/commit/43ee1c4e70cced17b578c3fc2cc1686ccb1a30ce))
* **YouTube Music - Open other music player links:** Open playlist links ([#5978](https://github.com/MorpheApp/morphe-patches/issues/5978)) ([00a0f4b](https://github.com/MorpheApp/morphe-patches/commit/00a0f4bc809ebe23672b17a5677fe34e7324c4d0))
* **YouTube Music - Remember video quality:** Add "Modern quality menu" setting ([#5843](https://github.com/MorpheApp/morphe-patches/issues/5843)) ([7c8d0cc](https://github.com/MorpheApp/morphe-patches/commit/7c8d0cc068f8581a8d3785312eb6b96ef53d87cd))
* **YouTube Music - Scrobbling:** Add ListenBrainz "Server URL" setting ([#5880](https://github.com/MorpheApp/morphe-patches/issues/5880)) ([e9f5133](https://github.com/MorpheApp/morphe-patches/commit/e9f51336066b862256abcea7ce857723026e63f6))
* **YouTube Music - Smart Loudness Control:** Add Song Volume Boost ([#5825](https://github.com/MorpheApp/morphe-patches/issues/5825)) ([361862d](https://github.com/MorpheApp/morphe-patches/commit/361862df024219d167560a0c9aa7631b79d92c51))
* **YouTube Music - SoundProof:** Add artist whitelist ([#5886](https://github.com/MorpheApp/morphe-patches/issues/5886)) ([5201334](https://github.com/MorpheApp/morphe-patches/commit/520133408931a2d02e1fa50da8f06a4169c1fc8c))
* **YouTube Music - Third-party lyrics:** Add Gemini Nano fallback ([#6158](https://github.com/MorpheApp/morphe-patches/issues/6158)) ([a8867d7](https://github.com/MorpheApp/morphe-patches/commit/a8867d797c49dca8ee15a0b327a29385755bd5fc))
* **YouTube Music - Third-party lyrics:** Add word highlight preview, separate panel/fullscreen appearance, duet vocal colors, and lyrics UI fixes ([#5916](https://github.com/MorpheApp/morphe-patches/issues/5916)) ([f1f7157](https://github.com/MorpheApp/morphe-patches/commit/f1f715737fb141eaa51ea840db73c685f019a4f1))
* **YouTube Music - Third-party lyrics:** Canvas background ([#6206](https://github.com/MorpheApp/morphe-patches/issues/6206)) ([0bae327](https://github.com/MorpheApp/morphe-patches/commit/0bae327c137168f0c2f26da15efded9640fe5102))
* **YouTube Music:** Add `Casting` patch ([#6159](https://github.com/MorpheApp/morphe-patches/issues/6159)) ([289e2a5](https://github.com/MorpheApp/morphe-patches/commit/289e2a558b8080dd4283c0caa88c35b6bd37feee))
* **YouTube Music:** Add `Smart Downloads` patch ([#5782](https://github.com/MorpheApp/morphe-patches/issues/5782)) ([99486f6](https://github.com/MorpheApp/morphe-patches/commit/99486f6959cf18087b8b3ae94ad454303ca95ecb))
* **YouTube Music:** Add Gradient effects patch ([#6074](https://github.com/MorpheApp/morphe-patches/issues/6074)) ([549de35](https://github.com/MorpheApp/morphe-patches/commit/549de353c23067626cfc9745438fe6eae86143ca))
* **YouTube Music:** Add option to merge glass miniplayer and navigation bar ([#5893](https://github.com/MorpheApp/morphe-patches/issues/5893)) ([ffed06e](https://github.com/MorpheApp/morphe-patches/commit/ffed06e347844e5b0e20f6d1f27f1c3e07214058))
* **YouTube Music:** Enhanced Playback Speed & Pitch ([#6278](https://github.com/MorpheApp/morphe-patches/issues/6278)) ([42cd0c7](https://github.com/MorpheApp/morphe-patches/commit/42cd0c7a21cb5871ec4130e60cdb18e5b8de003b))
* **YouTube Music:** Glass player actions buttons ([#6024](https://github.com/MorpheApp/morphe-patches/issues/6024)) ([2069e15](https://github.com/MorpheApp/morphe-patches/commit/2069e1566903bbc995dbfd35a942bca3cc493ed7))
* **YouTube Music:** Import TTML user files ([#6183](https://github.com/MorpheApp/morphe-patches/issues/6183)) ([b79f834](https://github.com/MorpheApp/morphe-patches/commit/b79f834df6d6ab3b282461d4c950b30257824a33))
* **YouTube Music:** Shuffle only unplayed album tracks ([#6166](https://github.com/MorpheApp/morphe-patches/issues/6166)) ([f64a1dd](https://github.com/MorpheApp/morphe-patches/commit/f64a1dd4be6c6c3046f3b8f9dab64f43f59d37d2))
* **YouTube:** Add `Daily video limit` patch ([#6073](https://github.com/MorpheApp/morphe-patches/issues/6073)) ([0d769c3](https://github.com/MorpheApp/morphe-patches/commit/0d769c342d11e136f6578ad8c5c55d3f483d9cdd))
* **YouTube:** Add `Disable post history` patch ([#5950](https://github.com/MorpheApp/morphe-patches/issues/5950)) ([7d2d067](https://github.com/MorpheApp/morphe-patches/commit/7d2d067e21bdef0e87920b99beaa84a343ed6e1d))
* **YouTube:** Add `Discord Rich Presence` patch ([#6142](https://github.com/MorpheApp/morphe-patches/issues/6142)) ([c7b8cd7](https://github.com/MorpheApp/morphe-patches/commit/c7b8cd7e0b869f55a305c1c578c2116ea9307842))
* **YouTube:** Add `Glass thumbnail badges` patch ([#6239](https://github.com/MorpheApp/morphe-patches/issues/6239)) ([b8cf439](https://github.com/MorpheApp/morphe-patches/commit/b8cf439ff4df5e8d7e5645d0115af99d32f680dc))
* **YouTube:** Add `Playlist cleanup` patch ([#6059](https://github.com/MorpheApp/morphe-patches/issues/6059)) ([b412666](https://github.com/MorpheApp/morphe-patches/commit/b4126665f154252ebf2bf9b966ea8bc39ad8197c))
* **YouTube:** Add `Sleep timer button` patch, allow moving the player buttons in the old style ([#6359](https://github.com/MorpheApp/morphe-patches/issues/6359)) ([103fdbc](https://github.com/MorpheApp/morphe-patches/commit/103fdbc5273d84f44b9e822485b4fd1bc7c84480))
* **YouTube:** Add `Video bookmarks` patch ([#5917](https://github.com/MorpheApp/morphe-patches/issues/5917)) ([b9dfc37](https://github.com/MorpheApp/morphe-patches/commit/b9dfc375a867ec9eda06806382e45f8844cc24bc))
* **YouTube:** Add setting to move player buttons to the top or bottom ([#6339](https://github.com/MorpheApp/morphe-patches/issues/6339)) ([c4f2f8d](https://github.com/MorpheApp/morphe-patches/commit/c4f2f8d85c3129eb37fd921c8a71afb3461dc101))

### 🔧 Improvements

* Reduce the patches file size ([#5826](https://github.com/MorpheApp/morphe-patches/issues/5826)) ([e066373](https://github.com/MorpheApp/morphe-patches/commit/e066373fd97b07f478029c672df402b400c52ff3))
* **YouTube - Ambient mode:** Cut watch-page UI overhead and fix see-through and theme color bugs ([#6149](https://github.com/MorpheApp/morphe-patches/issues/6149)) ([1aa88e8](https://github.com/MorpheApp/morphe-patches/commit/1aa88e85669177f9bb922eb72328172f34c14f91))
* **YouTube - Ambient mode:** Speed up light calculation and cut buffer memory ([#6148](https://github.com/MorpheApp/morphe-patches/issues/6148)) ([5dfc10f](https://github.com/MorpheApp/morphe-patches/commit/5dfc10fa949799ac2d54813012b87bf0886f54f5))
* **YouTube - Ambient mode:** Speed up light computation and cut background overhead ([#6084](https://github.com/MorpheApp/morphe-patches/issues/6084)) ([0ececad](https://github.com/MorpheApp/morphe-patches/commit/0ececad2e921e3b9353ec49173c0f80c465fe766))
* **YouTube - Ambient mode:** Speed up Shorts and feed color sampling and fix pure-black and search leaks ([#6108](https://github.com/MorpheApp/morphe-patches/issues/6108)) ([7bccd4e](https://github.com/MorpheApp/morphe-patches/commit/7bccd4e681103aac5d195406d6b77585f7adf5a2))

### 🐛 Bug Fixes

* **GmsCore support:** Remind users to upgrade their outdated MicroG if they previously ignored it ([bb7b631](https://github.com/MorpheApp/morphe-patches/commit/bb7b63184f87f453afa7c76a1f7daa1f7c42c238))
* Lay out Morphe text right to left in right to left languages ([60859d5](https://github.com/MorpheApp/morphe-patches/commit/60859d55a05b00171cba1d3f97aa661e0b33f696))
* Morphe dialogs fail or crash when the app is left or recreated ([7610713](https://github.com/MorpheApp/morphe-patches/commit/76107134442ef4eb0e5c7fb6ab91508bd48c295d))
* **Reddit - Collapse all comments:** Match action button spacing ([#6121](https://github.com/MorpheApp/morphe-patches/issues/6121)) ([30e08ad](https://github.com/MorpheApp/morphe-patches/commit/30e08adffedf7db485ca349596a0291c3e11dab1))
* **Reddit - Customize navigation bar:** Glass blur disappears after opening a post, switching apps or hiding the bar ([adc1bdb](https://github.com/MorpheApp/morphe-patches/commit/adc1bdbd282f45cb0175f5249c3095eef2d3c907))
* **Reddit - Customize navigation bar:** Search button shows over the side drawer and create chat button is behind the bar ([42fdd19](https://github.com/MorpheApp/morphe-patches/commit/42fdd19f675d98522420d4f4d1f2559d04c32ffa)), closes [#6051](https://github.com/MorpheApp/morphe-patches/issues/6051) [#6083](https://github.com/MorpheApp/morphe-patches/issues/6083)
* **Reddit - Customize navigation bar:** Search button stays hidden after closing a Reddit link ([#5926](https://github.com/MorpheApp/morphe-patches/issues/5926)) ([6befde0](https://github.com/MorpheApp/morphe-patches/commit/6befde02f4c1f59dad1a5982039e50e1b979d825))
* **Reddit - Customize navigation bar:** Selected button and its ripple do not fit a shorter glass navigation bar ([4e77698](https://github.com/MorpheApp/morphe-patches/commit/4e77698806b6e7d574c986c531a1ccdbc04b258f))
* **Reddit - Customize post layout:** Hide the mod badge of all posts and the separator before the website of link posts ([#6071](https://github.com/MorpheApp/morphe-patches/issues/6071)) ([3b1025f](https://github.com/MorpheApp/morphe-patches/commit/3b1025f78fc6015997e681a6ea53f6e25a3d95f2))
* **Reddit - Glass navigation bar:** Content of static screens is not drawn behind the bar ([#6168](https://github.com/MorpheApp/morphe-patches/issues/6168)) ([#6173](https://github.com/MorpheApp/morphe-patches/issues/6173)) ([41825ed](https://github.com/MorpheApp/morphe-patches/commit/41825ed0b0e794a986170231758cd07d091257f9))
* **Reddit - Hide navigation buttons:** "Brand button style not found" toast on 2026.49.0 ([ebf8c08](https://github.com/MorpheApp/morphe-patches/commit/ebf8c08addb61a46cb1373cb91b5fb941d976895)), closes [#5905](https://github.com/MorpheApp/morphe-patches/issues/5905)
* **Reddit - Home feed tabs:** Support `2026.40.0` ([492527e](https://github.com/MorpheApp/morphe-patches/commit/492527e1fd58d035670291d24a9182bbce61f7ed))
* **Reddit - Keep media viewer in subreddit:** Crossposted media shows posts from other subreddits ([dd11f13](https://github.com/MorpheApp/morphe-patches/commit/dd11f133c71c0c1476d6eaec2d55b153ecb20da7)), closes [#5764](https://github.com/MorpheApp/morphe-patches/issues/5764)
* **Reddit - Navigation bar:** Shortcut selection, button sizes and profile button long press ([6ed8dd1](https://github.com/MorpheApp/morphe-patches/commit/6ed8dd1a97a5cd4380a8364b85547977217dcfad)), closes [#5937](https://github.com/MorpheApp/morphe-patches/issues/5937) [#5939](https://github.com/MorpheApp/morphe-patches/issues/5939) [#5940](https://github.com/MorpheApp/morphe-patches/issues/5940)
* **Reddit - Post quick buttons:** Reflect followed state in the Follow button ([#6272](https://github.com/MorpheApp/morphe-patches/issues/6272)) ([7e5f99c](https://github.com/MorpheApp/morphe-patches/commit/7e5f99c0bbda2b465825512149f192e381b5fc67))
* **Reddit - Post quick buttons:** Reflect saved state in the Save button ([#6124](https://github.com/MorpheApp/morphe-patches/issues/6124)) ([064f453](https://github.com/MorpheApp/morphe-patches/commit/064f453d49bd26bdec58adbf4cc8f922610dfa17))
* **Reddit - Post quick buttons:** Support `2026.40.0` ([60328f1](https://github.com/MorpheApp/morphe-patches/commit/60328f1120aefd9fbd4ad4198a03d0d7f4b7e92d))
* **Reddit - Post side panel:** Full-screen reply editor opens behind the post bottom sheet or side panel ([#5842](https://github.com/MorpheApp/morphe-patches/issues/5842)) ([67ca858](https://github.com/MorpheApp/morphe-patches/commit/67ca8589d0b2d9b17751bef4144f4eab262ec693))
* **Reddit - Post side panel:** Profile or subreddit opened from a post opens behind the post bottom sheet ([#6258](https://github.com/MorpheApp/morphe-patches/issues/6258)) ([2301841](https://github.com/MorpheApp/morphe-patches/commit/23018414867b5272f2281f48c068fc58eefed680))
* **Reddit - Private browsing mode:** Support `2026.40.0` ([f50bd5b](https://github.com/MorpheApp/morphe-patches/commit/f50bd5b19d91e8e82f49878db93e56050e1a6c21))
* **Reddit - Rounded post cards:** Apply `Rounded post cards` to all posts ([#6281](https://github.com/MorpheApp/morphe-patches/issues/6281)) ([f20c94e](https://github.com/MorpheApp/morphe-patches/commit/f20c94ec906629f81e3e869042855df3b0f09e88))
* **Reddit - Rounded post cards:** Support `2026.40.0` ([ab46502](https://github.com/MorpheApp/morphe-patches/commit/ab465020bd21c06bfbe726c4509b35f63b50807b))
* **Reddit - See-through status bar:** Support `2026.40.0` ([e916dd2](https://github.com/MorpheApp/morphe-patches/commit/e916dd21a387b9856d635cb813b14c7807f3efc9))
* **Reddit - Settings assistant:** App crashes when Gemini Nano fails to download ([28a1bd5](https://github.com/MorpheApp/morphe-patches/commit/28a1bd57ac115d6aeffb014ffbfa33077b2786d7))
* **Reddit - Snap feed scrolling:** Comments of a post snap like the feed ([c61bc6e](https://github.com/MorpheApp/morphe-patches/commit/c61bc6eb8a13da3674648a5e29c65e9f6f16e269))
* **Reddit - Snap feed scrolling:** Posts do not snap in custom feeds ([f5c3743](https://github.com/MorpheApp/morphe-patches/commit/f5c374302a57078093978c0379b2d1562dc8f3a0)), closes [#6106](https://github.com/MorpheApp/morphe-patches/issues/6106)
* **Reddit - Tablet grid feed:** App crashes on tablets when the feed opens ([#5923](https://github.com/MorpheApp/morphe-patches/issues/5923)) ([1e84124](https://github.com/MorpheApp/morphe-patches/commit/1e8412443d0b5c67403ef752dc2e0b910b48b11e))
* **Reddit - Tablet grid feed:** Community header does not expand again when scrolling back to the top ([#5810](https://github.com/MorpheApp/morphe-patches/issues/5810)) ([a6cabee](https://github.com/MorpheApp/morphe-patches/commit/a6cabee994f71997c3f7cd99314a0825a2435dab))
* **Reddit - Video picture-in-picture:** Support `2026.40.0` ([eb9581f](https://github.com/MorpheApp/morphe-patches/commit/eb9581fe358c7e11404f332581d640c51bc12fa7))
* **Reddit - Video playback speed:** Hide "Menu and hold to speed up" on 2026.40.0 ([a5f8660](https://github.com/MorpheApp/morphe-patches/commit/a5f8660e19a82f8d90c64a6f28500d1b9fb2b8a1))
* **Reddit:** App crashes opening a community, settings and three-dot menu do not open, glass navigation bar search button disappears and notification badge is cut off ([#5873](https://github.com/MorpheApp/morphe-patches/issues/5873)) ([cd79aac](https://github.com/MorpheApp/morphe-patches/commit/cd79aacffe6664538c3dc33ce88c1db932c3d34d))
* **Settings - Color picker:** Color is reset to the default on devices that format digits with non ASCII characters ([#6192](https://github.com/MorpheApp/morphe-patches/issues/6192)) ([0578e5c](https://github.com/MorpheApp/morphe-patches/commit/0578e5cd2872a586a2d9194b682772be086d59a3))
* **Settings - Credits:** Scroll the contributor popout under the list header ([2aa9826](https://github.com/MorpheApp/morphe-patches/commit/2aa982655e417d6ea77f027b2dea414abdbc95d3))
* **Settings - Credits:** Use Android 8+ compatible date and URL encoding APIs ([2293d4b](https://github.com/MorpheApp/morphe-patches/commit/2293d4b88b40995dea7dc2cd8107a048b258569a))
* **Settings assistant:** Allow choosing the AI search model ([8b8743c](https://github.com/MorpheApp/morphe-patches/commit/8b8743cf010acbcfe915f73a481922faa5ee9122))
* **Settings assistant:** Show AI search results without pressing enter on the keyboard ([e17b2cb](https://github.com/MorpheApp/morphe-patches/commit/e17b2cbb26bc5ff0ca7dc41dbdfd35a320ed1f0b))
* **Settings assistant:** Show what AI model is active in the ai search setting summary ([e407c7d](https://github.com/MorpheApp/morphe-patches/commit/e407c7d9c9eb1a605ee62ebb1efda7d60e560b53)), closes [#6013](https://github.com/MorpheApp/morphe-patches/issues/6013)
* **Settings:** Color the status bar under the scrolled contributors header ([3d43299](https://github.com/MorpheApp/morphe-patches/commit/3d432993aced53d262e5cd9b8dd2b21bbab7b70a))
* **Settings:** Show a message if exporting the settings to the clipboard and the settings are over 20k characters ([651635d](https://github.com/MorpheApp/morphe-patches/commit/651635d971dc28f6c1816c5587873aac7dc1d846))
* **Settings:** Validate settings imports before applying them ([#6354](https://github.com/MorpheApp/morphe-patches/issues/6354)) ([1aa8051](https://github.com/MorpheApp/morphe-patches/commit/1aa80510b10cc6d68494235638bc946763eb21c0))
* **Spoof video streams:** Keep the website page whose streams the server attests ([7581963](https://github.com/MorpheApp/morphe-patches/commit/7581963b6c1fe658f3ddb38693bf1a5404b274d9))
* **Spoof video streams:** Try other ways to ask for no ads before the Web and Mobile Web clients play with ads ([76fbd21](https://github.com/MorpheApp/morphe-patches/commit/76fbd211ad9033e24b5528704f9bca78a16d96e3))
* **Spoof video streams:** Web and Mobile Web clients fall back to the next client when the server refuses or ignores the request for no ads ([ce20671](https://github.com/MorpheApp/morphe-patches/commit/ce2067133a80643802347363fe780c6a775ca0a3)), closes [#5865](https://github.com/MorpheApp/morphe-patches/issues/5865)
* **Spoof video streams:** Web client falls back to the next client on slow devices ([a9f1525](https://github.com/MorpheApp/morphe-patches/commit/a9f152510fcdfc21d8b96df782dfdcd360e16306))
* **Spoof video streams:** Web client opens another page when the server does not attest a page ([29a3e80](https://github.com/MorpheApp/morphe-patches/commit/29a3e80640d4f9d675299ebe04fec4f13709acf3))
* **Spoof video streams:** Web client pages fail before the server attests their playback ([c09f1a0](https://github.com/MorpheApp/morphe-patches/commit/c09f1a0e222f53538058a219eb67cb82a3702bbd))
* **Spoof video streams:** Web client pages name the phone instead of the computer of their user agent ([ef3692f](https://github.com/MorpheApp/morphe-patches/commit/ef3692fee888c5397b317827f05e8c0a8ed0facb))
* **Spoof video streams:** Web client streams are never attested ([d438fb4](https://github.com/MorpheApp/morphe-patches/commit/d438fb42d05654ca6d29dd1109a988cff28d7aa6))
* **YouTube - Add to queue:** Open the native queue from the player overlay ([#6393](https://github.com/MorpheApp/morphe-patches/issues/6393)) ([fe81b9b](https://github.com/MorpheApp/morphe-patches/commit/fe81b9babc588f3d280746e749c0f7883fd073bf))
* **YouTube - Advanced video quality menu:** "addDragHandle failure" error when opening the quality menu on YouTube 21.27 and lower ([4ace3c6](https://github.com/MorpheApp/morphe-patches/commit/4ace3c67134641e7c19c2528993ca00d86ba6f9d))
* **YouTube - Advanced video quality menu:** Drag handle does not scroll with the list of the qualities in landscape ([9f31eb9](https://github.com/MorpheApp/morphe-patches/commit/9f31eb9ccf9c3cdab7377bf082c2ec781db12ec8))
* **YouTube - AI channel filter:** Report dialog fails after leaving the app ([ece72e7](https://github.com/MorpheApp/morphe-patches/commit/ece72e7c7f8c2244ca3894e885769bc67ee90cb9))
* **YouTube - Ambient mode:** `Interface ambient colors` shows bands on the feed cards and stale colors on the channel tabs ([#6076](https://github.com/MorpheApp/morphe-patches/issues/6076)) ([a18d39d](https://github.com/MorpheApp/morphe-patches/commit/a18d39dc109bb9481b262ae8d3e5b30a44971c47))
* **YouTube - Ambient mode:** App can crash when going back to the home feed from Shorts with "Interface ambient colors" ([6626afb](https://github.com/MorpheApp/morphe-patches/commit/6626afba2bf0359c8896e47e6460cec2c3c98332))
* **YouTube - Ambient mode:** Enhanced Ambient mode breaks on fullscreen panels with stretched or zoomed video ([#6036](https://github.com/MorpheApp/morphe-patches/issues/6036)) ([b0b5a89](https://github.com/MorpheApp/morphe-patches/commit/b0b5a895fad74ce38cf7dfa852613120eb65a1e8))
* **YouTube - Ambient mode:** Extend Interface ambient colors to the tablet Subscriptions sidebar ([#6175](https://github.com/MorpheApp/morphe-patches/issues/6175)) ([92e1401](https://github.com/MorpheApp/morphe-patches/commit/92e14013cc8c67636b817844e3cd5dd2fa14e928))
* **YouTube - Ambient mode:** Feed cards blend into the page with `Interface ambient colors` and the light theme ([303ebaa](https://github.com/MorpheApp/morphe-patches/commit/303ebaa6791d91a2cc2074e3a87572cf638a8adb))
* **YouTube - Ambient mode:** Feed cards show cut off colors for a moment when the search opens with `Interface ambient colors` ([b3fc9e1](https://github.com/MorpheApp/morphe-patches/commit/b3fc9e1a3fceb2fd43da631b42e45fbda95812d7))
* **YouTube - Ambient mode:** Fix channel ambient colors on newer YouTube layouts ([#6249](https://github.com/MorpheApp/morphe-patches/issues/6249)) ([b69c17b](https://github.com/MorpheApp/morphe-patches/commit/b69c17bf6cdd04b8a39953259e94ca07c604dba8))
* **YouTube - Ambient mode:** Fix channel ambient colors with custom foreground themes ([#6223](https://github.com/MorpheApp/morphe-patches/issues/6223)) ([b7b6b42](https://github.com/MorpheApp/morphe-patches/commit/b7b6b42cb34e962aaa933ca4dbf61d88cad9fc30))
* **YouTube - Ambient mode:** Keep Interface ambient colors from tinting inline feed previews ([#6180](https://github.com/MorpheApp/morphe-patches/issues/6180)) ([4d08194](https://github.com/MorpheApp/morphe-patches/commit/4d08194a71d6e0160b4e3262a4403e0e4823061e))
* **YouTube - Ambient mode:** Search results page shows a black frame before its glow while it opens ([1b420e2](https://github.com/MorpheApp/morphe-patches/commit/1b420e2dd9af0171a84f35975169e8ab51603c4f))
* **YouTube - Ambient mode:** Settings open see-through after a channel page ([dd3406d](https://github.com/MorpheApp/morphe-patches/commit/dd3406dc51648a37cf20d9bb9669b752eb61ce5c))
* **YouTube - Ambient mode:** Status bar of the Shorts does not blend with the dark fade of the top bar ([#6376](https://github.com/MorpheApp/morphe-patches/issues/6376)) ([cd870bc](https://github.com/MorpheApp/morphe-patches/commit/cd870bc641bc0f844cada62d4cab506c637b5721))
* **YouTube - Ambient mode:** Status bar of the Shorts does not blend with the top bar on older targets ([#6338](https://github.com/MorpheApp/morphe-patches/issues/6338)) ([579e3cb](https://github.com/MorpheApp/morphe-patches/commit/579e3cb5728bd2f0f8ba5f852fd0e38c40a725c5))
* **YouTube - Ambient mode:** The related videos cards under the player were sometimes displayed cut in half when the new card style card with glow was forced on ([b1e1e15](https://github.com/MorpheApp/morphe-patches/commit/b1e1e15e4dd70a8e17b87928793bddaee9b8c4f6))
* **YouTube - Captions:** "Customize captions" crashes with root installs ([393eae4](https://github.com/MorpheApp/morphe-patches/commit/393eae4ac25c644c97f0a0e56a4ee9910ab4a40e))
* **YouTube - Captions:** App crashes on Android 8 and 9 when captions are laid out in the miniplayer or with a custom position, and in the caption appearance screen ([a5e10ce](https://github.com/MorpheApp/morphe-patches/commit/a5e10ce784fa4d5b255a4a63d468dcd06bf1d012))
* **YouTube - Captions:** App freezes and runs out of memory with long caption tracks ([#6147](https://github.com/MorpheApp/morphe-patches/issues/6147)) ([a682913](https://github.com/MorpheApp/morphe-patches/commit/a6829130eeaff3367d289891998b6e765a127718))
* **YouTube - Captions:** Captions menu stutters while it opens ([686f8e5](https://github.com/MorpheApp/morphe-patches/commit/686f8e5c5b2ed4334659c1d991ec79e394f627b4))
* **YouTube - Captions:** Fix caption visibility and language restoration ([#5945](https://github.com/MorpheApp/morphe-patches/issues/5945)) ([878592f](https://github.com/MorpheApp/morphe-patches/commit/878592fbc3598feff3c5fb177c2362b0e1a38a8e))
* **YouTube - Captions:** Improve publisher layout and native styling ([#6017](https://github.com/MorpheApp/morphe-patches/issues/6017)) ([5b4a3e2](https://github.com/MorpheApp/morphe-patches/commit/5b4a3e2f8de39827768bcd3a4d5c428a9c579306))
* **YouTube - Captions:** Preserve publisher styling and decouple appearance from Android settings ([#6240](https://github.com/MorpheApp/morphe-patches/issues/6240)) ([db79a4a](https://github.com/MorpheApp/morphe-patches/commit/db79a4ab4b11a8171168a025b9c208e16f00c752))
* **YouTube - Captions:** Prioritize existing subtitles over auto-translation ([#5928](https://github.com/MorpheApp/morphe-patches/issues/5928)) ([a881019](https://github.com/MorpheApp/morphe-patches/commit/a88101933be13136da3f2bcb347076b5258e4c14))
* **YouTube - Captions:** Shorts menus crash with app builds missing the chapter string ([3ea0fad](https://github.com/MorpheApp/morphe-patches/commit/3ea0fadc950f422cdc348638d4c1590d00c70adf)), closes [#5973](https://github.com/MorpheApp/morphe-patches/issues/5973)
* **YouTube - Custom font:** Apply the custom font to text with font variation settings and text without a typeface ([9d5eb21](https://github.com/MorpheApp/morphe-patches/commit/9d5eb21ca725d9e600a09ce24e0437f2de88c7ca))
* **YouTube - DeArrow:** DeArrow icon toggle may not show if using still captures ([67bac72](https://github.com/MorpheApp/morphe-patches/commit/67bac723381f0148680f343afbdb5a2e1ed4f1d0))
* **YouTube - DeArrow:** Do not show the DeArrow icon on the loading video title when only the thumbnail is replaced ([e21c01f](https://github.com/MorpheApp/morphe-patches/commit/e21c01fd674d3bfc6d2f1733ac43735648d50a84))
* **YouTube - DeArrow:** Do not show the DeArrow icon on the player title when only the thumbnail is replaced ([3dba42c](https://github.com/MorpheApp/morphe-patches/commit/3dba42c6cf62443bc998cd93cda323128db5fa16))
* **YouTube - DeArrow:** Do not show the DeArrow icon on the titles of the watch page and description panel when only the thumbnail is replaced ([0328340](https://github.com/MorpheApp/morphe-patches/commit/03283402fdef0468a9b0e8436d8174bbfe79f746))
* **YouTube - DeArrow:** Thumbnails that YouTube blurs as sensitive content are not blurred with DeArrow thumbnails or still captures, add "Show unblurred thumbnails" setting ([bda0299](https://github.com/MorpheApp/morphe-patches/commit/bda0299768b042674561f90f71cefeb0fdf5ae9a))
* **YouTube - Disable auto feed refresh:** Buttons, progress bar and time of the feed autoplay stay above the Shorts player ([1d4ba21](https://github.com/MorpheApp/morphe-patches/commit/1d4ba21e6dc2552328d9ebf485f058f18a7111c9))
* **YouTube - Disable auto feed refresh:** Fingerprints match more than one method on 20.26 and 21.46+ ([0246ee2](https://github.com/MorpheApp/morphe-patches/commit/0246ee246fd6258fd841233d2622079412719b0a))
* **YouTube - Disable auto feed refresh:** Home loses the background color of the server, and the feed cards blend into the page, after going back from another tab on 21.44+ ([3fa07f0](https://github.com/MorpheApp/morphe-patches/commit/3fa07f01c5335a4bf9e89fcdffd91dc8be5435a7))
* **YouTube - Disable auto feed refresh:** Keep the watch history under the Shorts player with the pane navigator for recommended versions ([#5857](https://github.com/MorpheApp/morphe-patches/issues/5857)) ([4feeed9](https://github.com/MorpheApp/morphe-patches/commit/4feeed966ffdf78baea908c59a60151a0999cbd9))
* **YouTube - Disable auto feed refresh:** Search button of channel pages hidden with the wide search bar after going back to a kept page that shows a back button ([447c2d2](https://github.com/MorpheApp/morphe-patches/commit/447c2d2d44d25a709f2af11ac06a4d0817593b6a))
* **YouTube - Disable auto feed refresh:** Search button of the wide search bar stays when going back to a kept page ([3874790](https://github.com/MorpheApp/morphe-patches/commit/3874790cf25768daa47e8f74a1bd344f92ff7e38))
* **YouTube - Disable auto feed refresh:** Search opens without the search query after going back to search results from a page opened after changing a search filter ([4a58f54](https://github.com/MorpheApp/morphe-patches/commit/4a58f5438da9d4de1983491e7b6954310d07d761))
* **YouTube - Disable auto feed refresh:** Tabs of the previous page stay on Home in older app versions ([f7dc56b](https://github.com/MorpheApp/morphe-patches/commit/f7dc56b80fd3b211871580e249866ed74f03c0a0))
* **YouTube - Disable auto feed refresh:** Toolbar buttons and tabs of the previous page stay when going back to a kept page ([71146a5](https://github.com/MorpheApp/morphe-patches/commit/71146a5d4babe7e14ba230ee48957770f32268fd))
* **YouTube - Disable layout updates:** Related videos overlay covers the seekbar in fullscreen ([9c0dc81](https://github.com/MorpheApp/morphe-patches/commit/9c0dc817c7f308c180df6b4dfb60213c103780d0))
* **YouTube - Disable layout updates:** Related videos overlay covers the seekbar in fullscreen also when layout updates are not disabled ([82a820a](https://github.com/MorpheApp/morphe-patches/commit/82a820afd30f8146fad26f8a028a2d73dd092f5d))
* **YouTube - Discord Rich Presence:** "Must call on the main thread" error when YouTube sets the playback state from a player thread ([235240c](https://github.com/MorpheApp/morphe-patches/commit/235240cac31021f4821abb99fc2582acaf9a61a2))
* **YouTube - Discord Rich Presence:** Discord login is not used if the Discord app is installed ([eaaa3cb](https://github.com/MorpheApp/morphe-patches/commit/eaaa3cbf40f10a0483ea49272fa854ba31da9adc))
* **YouTube - Downloads:** Add 'Export' video download mode with audio/language selection ([#6218](https://github.com/MorpheApp/morphe-patches/issues/6218)) ([ea3ba1b](https://github.com/MorpheApp/morphe-patches/commit/ea3ba1b8ca034ea32203770be79ab8913fdc9f39))
* **YouTube - Downloads:** Downloading recommended videos may not show export flyout m enu ([cf0efe8](https://github.com/MorpheApp/morphe-patches/commit/cf0efe86e71ab3e7d4c787b164c7b62121a1644b))
* **YouTube - Downloads:** Keep saved videos playable in regions with free offline downloads ([#6214](https://github.com/MorpheApp/morphe-patches/issues/6214)) ([eaf7df7](https://github.com/MorpheApp/morphe-patches/commit/eaf7df76a7ddcfd7437a67dce8fc0ae11d444c4d))
* **YouTube - Downloads:** Removing a video downloaded in-app downloads it again after the download mode is changed ([2742c56](https://github.com/MorpheApp/morphe-patches/commit/2742c56e4fac0d2fae3786936456bf8d746eb4ac))
* **YouTube - Downloads:** Saving a video fails on 21.35, and the audio of a saved Short is not in the video file ([f6e931a](https://github.com/MorpheApp/morphe-patches/commit/f6e931a1f8e552b69fc7492a043931fd7f2df12d))
* **YouTube - Feed card layout:** "Default" gives the cards of a newer A/B test the avatar glow instead of removing their blurred background, as the fade of the stock app ([bd2d775](https://github.com/MorpheApp/morphe-patches/commit/bd2d775481a805f49fbdf65983e46c4e5bc846c8))
* **YouTube - Feed card layout:** Back button closes the comments panel that the cards of the watch page open ([3fef181](https://github.com/MorpheApp/morphe-patches/commit/3fef181a24c8fe59df0948ff26319255050f569d))
* **YouTube - Feed card layout:** Cards that YouTube sends blend into the page with Interface ambient colors and the light theme in the default layout ([36e0d3b](https://github.com/MorpheApp/morphe-patches/commit/36e0d3bfd5cacae6b3905a08f9bf0fd2552dec74))
* **YouTube - Feed card layout:** Mixes converted to cards are drawn as videos, with the action buttons and without the background below the thumbnail ([722ca1c](https://github.com/MorpheApp/morphe-patches/commit/722ca1c58cefa8fba04eeb6801784b405e3ade18))
* **YouTube - Feed card layout:** Playlists below the player keep the classic layout ([391a158](https://github.com/MorpheApp/morphe-patches/commit/391a158b9e3706f875d29aa68d370ffdca4e9bd5))
* **YouTube - Feed card layout:** Title and action button icons of the converted cards, such as the related videos, are not bold like the cards of Home, and the card layouts keep the style of YouTube if YouTube changes it ([c53b240](https://github.com/MorpheApp/morphe-patches/commit/c53b240a5bb77713492f805c7cf4640d18ac1829))
* **YouTube - Feed view count:** Show the badge on a card that enters the list without a delay ([c8a47bf](https://github.com/MorpheApp/morphe-patches/commit/c8a47bfee484fac69e4cde4415b6d88ecb9eb38f))
* **YouTube - Feed view count:** View count badge is not shown on some videos of a playlist of songs ([8f17c5e](https://github.com/MorpheApp/morphe-patches/commit/8f17c5eec56da65cbbe8e8d211acc3b47004b75d))
* **YouTube - Feed view count:** View count badge of a row of a list that enters from the top is shown only once its title is shown ([5322d30](https://github.com/MorpheApp/morphe-patches/commit/5322d30f3075df525a47c6150c61ae899236849c))
* **YouTube - Force animations:** Closing a floating menu with an image decoded by the GPU shows a snapshot failure toast ([e6eb526](https://github.com/MorpheApp/morphe-patches/commit/e6eb526d2b0ceb607341eaf8fca3ed537d476166))
* **YouTube - Force animations:** Closing a glass floating menu shows a snapshot failure toast on Android 12 and 13 ([082a3d7](https://github.com/MorpheApp/morphe-patches/commit/082a3d7a1dfc3a1b6f11106cca75157e65efb5f9))
* **YouTube - Ghost mode:** Fix watch page and Shorts failing to load when requests are anonymized ([#6268](https://github.com/MorpheApp/morphe-patches/issues/6268)) ([2cc58a5](https://github.com/MorpheApp/morphe-patches/commit/2cc58a5141fb679f6ba78ce38db5b4b1dac6aa60))
* **YouTube - Ghost mode:** Save button of the Shorts player opens the account switcher instead of saving the video ([41fb3c1](https://github.com/MorpheApp/morphe-patches/commit/41fb3c1f6517bffe90813080a0f52299c70484e1))
* **YouTube - Glass menus:** Top edge of the glass of the list of the qualities moves while the list scrolls in landscape ([90846f5](https://github.com/MorpheApp/morphe-patches/commit/90846f5bb7722e854cadcd9788d00ec0885daa8c))
* **YouTube - Glass thumbnail badges:** Duration badge does not follow the thumbnail while a video is swiped to be removed from 'Watch later' ([6f6fa8e](https://github.com/MorpheApp/morphe-patches/commit/6f6fa8e8221a486d9069078834bb710b98f9b8e6))
* **YouTube - Glass thumbnail badges:** Duration badge of the videos of the watch history is not drawn as glass ([89e9f93](https://github.com/MorpheApp/morphe-patches/commit/89e9f937d273a4f64589865263be928055a742c8))
* **YouTube - Glass thumbnail badges:** View count badges lose their blur and outline while a channel opened from the home feed slides in ([af3ad1a](https://github.com/MorpheApp/morphe-patches/commit/af3ad1ae78a6b69bb782ddee46dd691474631ba6))
* **YouTube - GmsCore support:** Prevent duplicate Cast routes from Google Play services ([#5844](https://github.com/MorpheApp/morphe-patches/issues/5844)) ([dcce991](https://github.com/MorpheApp/morphe-patches/commit/dcce991b9306d0e300cf59918564ad3749f611b7))
* **YouTube - Hide ads:** History shelf of the You tab is hidden when it shows a playlist and "Hide YouTube Premium promotions" is on ([b3a2b23](https://github.com/MorpheApp/morphe-patches/commit/b3a2b2317f953772bc2474f156c15b014bf1437c))
* **YouTube - Hide ads:** Shelves of the You tab are hidden when "Hide YouTube Premium promotions" is on ([25f092e](https://github.com/MorpheApp/morphe-patches/commit/25f092e33ac872770e961eb9746805b90ba84124))
* **YouTube - Hide layout components:** "Hide filter bar in search results" does not hide the filter bar shown as the first item of the search results ([b43f554](https://github.com/MorpheApp/morphe-patches/commit/b43f5542ace65120ea4199338328303c65295a7d))
* **YouTube - Hide layout components:** "Hide members-only videos" hides all videos of the Downloads list when offline ([64b10b9](https://github.com/MorpheApp/morphe-patches/commit/64b10b90fa2ba1a60b59c1c97796fbb79ae74946)), closes [#5846](https://github.com/MorpheApp/morphe-patches/issues/5846)
* **YouTube - Hide layout components:** "Hide tap and hold gradient" does not hide the gradient when sliding to speed up ([#6283](https://github.com/MorpheApp/morphe-patches/issues/6283)) ([494187a](https://github.com/MorpheApp/morphe-patches/commit/494187a379b2700f02f4d791ce5d5c611dd1daad))
* **YouTube - Hide layout components:** "Hide timed reactions" does not hide the new live chat reactions button ([08f89eb](https://github.com/MorpheApp/morphe-patches/commit/08f89eb0b4b0b7fbee346316eb4cb53a4fcf32f7))
* **YouTube - Hide layout components:** "Sanitize video subtitle" does not hide the 'AI' label ([5ca4827](https://github.com/MorpheApp/morphe-patches/commit/5ca4827361891b0f6924b91376cc8d87af808f13))
* **YouTube - Hide layout components:** Explore menu items shown as tabs at the top of Home are not hidden, and add "Hide Posts menu" setting ([92e6ea6](https://github.com/MorpheApp/morphe-patches/commit/92e6ea6791eee55ee611f79b5e6579fb02aab5cc))
* **YouTube - Hide layout components:** Hide the 'Members-only' videos shelf of the channel home tab ([f3b705a](https://github.com/MorpheApp/morphe-patches/commit/f3b705a4e2638043b9bc272b96da1de67db4da44))
* **YouTube - Hide layout components:** Members-only videos, movies shelves and YouTube Premium shelves are not hidden in the Home feed ([7918e67](https://github.com/MorpheApp/morphe-patches/commit/7918e67b5dd60cc2d19cdf8197c9850e8ec6aeb8))
* **YouTube - Hide Shorts components:** Pulling down on the first Short loads new Shorts when "Disable vertical swiping" is on ([#6171](https://github.com/MorpheApp/morphe-patches/issues/6171)) ([50ec7c2](https://github.com/MorpheApp/morphe-patches/commit/50ec7c2f0a831eff25495f087b973b71b1d0c4ea))
* **YouTube - Hide status bar:** Empty bar above the top bars on 21.49+ when the window is kept below the status bar ([103ad6f](https://github.com/MorpheApp/morphe-patches/commit/103ad6f28916f1f3b2eefb5ee0e0ed0b4e143838))
* **YouTube - Hide status bar:** Gradient at the top of the 'You' tab is missing ([3aa5fe7](https://github.com/MorpheApp/morphe-patches/commit/3aa5fe7c75d92bb32673481d7c9fcb6216ffdb89))
* **YouTube - Hide status bar:** Larger black bar above the Shorts player ([e837957](https://github.com/MorpheApp/morphe-patches/commit/e83795719d8179a2441f1bfc904b03fd9e158647))
* **YouTube - Hide status bar:** Remove "Fix status bar covering the top bars" setting and always keep the status bar from covering the top bars ([e5c1590](https://github.com/MorpheApp/morphe-patches/commit/e5c1590371010eee4c6b7ec28578bcf0393e794b))
* **YouTube - Hide status bar:** Status bar background keeps the height of the whole status bar on 21.49+ when the window is kept below the status bar ([b4933d0](https://github.com/MorpheApp/morphe-patches/commit/b4933d07a6f04a33c5ee2b3f311ca6a7b754da1d))
* **YouTube - Hide status bar:** Top bars leave an empty bar on 21.49+ when the device keeps the window below the status bar ([6aba1e1](https://github.com/MorpheApp/morphe-patches/commit/6aba1e11c6510692e64b7f4ea530d853cd17ef39))
* **YouTube - Hide status bar:** Top buttons of the player overlay move down after leaving fullscreen on devices with a display cutout ([c3eafdb](https://github.com/MorpheApp/morphe-patches/commit/c3eafdb884913bc5323c8294ca81a7f4a1135b1e))
* **YouTube - Hide video action buttons:** "Hide Download button" and "Hide Thanks button" don't hide the buttons that YouTube sends without an icon name ([13f4d09](https://github.com/MorpheApp/morphe-patches/commit/13f4d091e83dbd97e2eefc2d97e65a683a19c73c))
* **YouTube - Hold gesture:** Keep the speed badge at the same height in landscape ([#5969](https://github.com/MorpheApp/morphe-patches/issues/5969)) ([2242c28](https://github.com/MorpheApp/morphe-patches/commit/2242c286e081b6429d2bdac48317570612f803ab))
* **YouTube - Interface ambient colors:** Cards are cut between glowing and dark while a playlist slides in ([09d7ae4](https://github.com/MorpheApp/morphe-patches/commit/09d7ae483f33159dc2eca79f9bf86a7ce3865d2b))
* **YouTube - Interface ambient colors:** Fade the status bar glow while the search page slides in and out ([78381d6](https://github.com/MorpheApp/morphe-patches/commit/78381d62ec984fcaf0f2502c260f3ccf65509072))
* **YouTube - Interface ambient colors:** Home feed cards lose their tint while a channel opened from them slides in ([676229a](https://github.com/MorpheApp/morphe-patches/commit/676229a637078b465e6a06dfeeb102de1b2bfaa1))
* **YouTube - Interface ambient colors:** Home feed cards show their blurred thumbnail while a channel opened from them slides in ([4dae631](https://github.com/MorpheApp/morphe-patches/commit/4dae631d64eecb995c87bc71772c097fe1032b0c))
* **YouTube - Interface ambient colors:** Image of the empty subscriptions feed does not glow ([b49956b](https://github.com/MorpheApp/morphe-patches/commit/b49956bd565992c20b097573a109aa15299067ef))
* **YouTube - Interface ambient colors:** Keep the avatar glow of the cards hidden while the feed scrolls ([e8a9637](https://github.com/MorpheApp/morphe-patches/commit/e8a96373527500d91db6c2d981c87ebae3cfd355))
* **YouTube - Interface ambient colors:** Notifications do not glow with the colors of the home feed ([33ed227](https://github.com/MorpheApp/morphe-patches/commit/33ed2273b6f18a8aa9fd56af99c2fd146a447133))
* **YouTube - Interface ambient colors:** Part of the subscriptions feed turns black when the notifications tab is opened ([6ac22ad](https://github.com/MorpheApp/morphe-patches/commit/6ac22ada176132a8b1fea24d72fcc2fe69b2bc3f))
* **YouTube - Interface ambient colors:** Search bar of the home feed is black and the status bar of the 'You' tab is transparent while scrolling ([104c1a3](https://github.com/MorpheApp/morphe-patches/commit/104c1a3cb761e2ca33be43ae24b0ca21f11e6168))
* **YouTube - Interface ambient colors:** Search page opened from the home feed loses its glow when the app returns from the background ([0222938](https://github.com/MorpheApp/morphe-patches/commit/0222938271a5cacc8eec22100c72b785727426ff))
* **YouTube - Interface ambient colors:** Search pages and 'You' tab do not glow with the colors of the home feed ([6251691](https://github.com/MorpheApp/morphe-patches/commit/625169143150294d51914376c3d2852a9ac1b191))
* **YouTube - Interface ambient colors:** Status bar glow jumps to the colors of the last channel when a channel is opened from the home feed ([5fe8d22](https://github.com/MorpheApp/morphe-patches/commit/5fe8d22d0fb698f0ba701870ed3302efd3295fbc))
* **YouTube - Interface ambient colors:** Status bar is partly black while going back from a channel ([c55140a](https://github.com/MorpheApp/morphe-patches/commit/c55140acd24f8154f412f1d800ccb121072bfc50))
* **YouTube - Interface ambient colors:** Tabs bar of a channel shows a card of the home feed while going back with a gesture ([e219621](https://github.com/MorpheApp/morphe-patches/commit/e2196214a99dd939efd1b28bab0c59d2c3fe8cf0))
* **YouTube - Keyword content filter:** Videos are not hidden by handle keywords on Home and Subscriptions ([#6309](https://github.com/MorpheApp/morphe-patches/issues/6309)) ([f968580](https://github.com/MorpheApp/morphe-patches/commit/f9685808950f95038e48ba6dab1d2473d87368ad))
* **YouTube - Litho filter:** Filtered feed items sometimes leave a gap twice as tall as the spacing between items ([#5877](https://github.com/MorpheApp/morphe-patches/issues/5877)) ([397dddc](https://github.com/MorpheApp/morphe-patches/commit/397dddc71dd6024e986593c3d3227d7e07e9d1bd))
* **YouTube - Litho filter:** Hidden elements whose root is a template leave a gap in the feed ([#5947](https://github.com/MorpheApp/morphe-patches/issues/5947)) ([ca763b4](https://github.com/MorpheApp/morphe-patches/commit/ca763b40ad5738151cb31a5ff8a0ab3667ba63d6))
* **YouTube - Litho filter:** Supersede the scroll position restore of the search results and feeds by keeping their pages when going back to them ([e6a45ad](https://github.com/MorpheApp/morphe-patches/commit/e6a45ad0b432c465a5755950a29059a8b3588f95))
* **YouTube - Litho filter:** Top bar and search bar of a page opened from Home, Subscriptions or the search results are behind the status bar on Android 10 and lower ([8a40de0](https://github.com/MorpheApp/morphe-patches/commit/8a40de0174bb859fe833efd50f39df7ffab5c66c))
* **YouTube - Mark as watched:** Video stays near its start in Continue watching ([#5925](https://github.com/MorpheApp/morphe-patches/issues/5925)) ([8211177](https://github.com/MorpheApp/morphe-patches/commit/82111777683da6c915a0dd39576b7d8d5326dfdc))
* **YouTube - Miniplayer:** A video opened from a thumbnail flashes a small black box and a gray layer with the minimal miniplayer ([3f83aa7](https://github.com/MorpheApp/morphe-patches/commit/3f83aa7fbc4f54e2761a61bf75a03ff5f76fb6e1))
* **YouTube - Miniplayer:** Buttons and texts of the minimal miniplayer fade in as soon as the player starts sliding down, instead of from halfway ([e59e899](https://github.com/MorpheApp/morphe-patches/commit/e59e89927ec00d90d0bf4fdc2712f8cce653e862))
* **YouTube - Miniplayer:** Description, buttons and comments of a tablet in landscape cannot be tapped after the minimal miniplayer is expanded ([7983c24](https://github.com/MorpheApp/morphe-patches/commit/7983c24ed6e5b1c53903941065b087131fdb5e86))
* **YouTube - Miniplayer:** Docked minimal bar stops above the bottom of the screen with "Hide navigation bar" ([0c518f8](https://github.com/MorpheApp/morphe-patches/commit/0c518f882284e211c1563996f963f36bbf1a0496))
* **YouTube - Miniplayer:** Docked minimal miniplayer continued on startup is not docked ([06911a9](https://github.com/MorpheApp/morphe-patches/commit/06911a91d640294673f1907004234245821347ad))
* **YouTube - Miniplayer:** Glass of the minimal bar stays at the place of the bar while the player expands after a tap ([21a2d8b](https://github.com/MorpheApp/morphe-patches/commit/21a2d8b656354c3b6d9f3f697226babe2eed904f))
* **YouTube - Miniplayer:** Minimal bar miniplayer leaves an empty space above the keyboard while a snackbar is shown behind it ([fd31dca](https://github.com/MorpheApp/morphe-patches/commit/fd31dca97c2b97bbef47bc33d423fb7ce385c105))
* **YouTube - Miniplayer:** Minimal bar miniplayer stops above the bottom of the screen when the navigation bar hides while scrolling ([50d3b85](https://github.com/MorpheApp/morphe-patches/commit/50d3b8581c6ecbce05a3863ae39ae2ac8eda0d32))
* **YouTube - Miniplayer:** Place the minimal bar for the new window after a rotation ([165cd62](https://github.com/MorpheApp/morphe-patches/commit/165cd62b1e5721bb9775019282aef74cc6ea69aa))
* **YouTube - Miniplayer:** Progress bar of the minimal miniplayer appears at once instead of fading in when the player is minimized ([d8882a6](https://github.com/MorpheApp/morphe-patches/commit/d8882a6c14807f21c7b6fdd69191c579ea82a7ac))
* **YouTube - Miniplayer:** Title and channel of the glass minimal miniplayer jump to the left when the player becomes the bar after a slide ([05564a9](https://github.com/MorpheApp/morphe-patches/commit/05564a9373b431862c447614b662d7d1f3890abc))
* **YouTube - Miniplayer:** Video behind the minimal miniplayer follows the finger when the page is touched while the player is still sliding down to it ([ecfbbd7](https://github.com/MorpheApp/morphe-patches/commit/ecfbbd7fdc71975f0d3a3ed2c3b53cddbc523f96))
* **YouTube - Mute button:** Native YouTube mute button is shown when the Morphe mute button is off ([e89c4ac](https://github.com/MorpheApp/morphe-patches/commit/e89c4aca1bd995e564a1887eca0cd186e1d4d550))
* **YouTube - Navigation bar:** App crashes at launch when YouTube chooses the toolbar Companion button ([22f688f](https://github.com/MorpheApp/morphe-patches/commit/22f688f081410fa07f0f339c22a042ef936edfd4))
* **YouTube - Navigation bar:** Back arrow of the search does nothing when the search is opened from the wide search bar with the toolbar search button hidden ([64515f8](https://github.com/MorpheApp/morphe-patches/commit/64515f85e7412643c11523e3a3c1725a4f61ec40))
* **YouTube - Navigation bar:** Channel list of the subscriptions on tablets ends above the navigation bar, leaving an empty band beside it ([ac23f9a](https://github.com/MorpheApp/morphe-patches/commit/ac23f9aa48f0e2888b471e5afbb26060093d323f))
* **YouTube - Navigation bar:** Empty band above the navigation bar on the search results after going back from the comments of a video ([92d2c37](https://github.com/MorpheApp/morphe-patches/commit/92d2c37ce5b9337ee1160150672c68fb99a3f77c))
* **YouTube - Navigation bar:** Feed stops above the glass navigation bar after closing the comments and the player ([35625ce](https://github.com/MorpheApp/morphe-patches/commit/35625ce1f374049910291b8e0f704c798ad1b5c7))
* **YouTube - Navigation bar:** Glass navigation bar ignores its size settings and fills the screen width at some densities ([f34add3](https://github.com/MorpheApp/morphe-patches/commit/f34add33bcb5d3e6093ea9d94cd2f1f9345a9e52))
* **YouTube - Navigation bar:** Glass navigation bar loses its blur after it auto-hides on scroll ([1447544](https://github.com/MorpheApp/morphe-patches/commit/14475448e9dd2b70d09e6f61fafd60e08e592b1a))
* **YouTube - Navigation bar:** Glass navigation bar skips frames while it slides back in after the search ([c81e5bd](https://github.com/MorpheApp/morphe-patches/commit/c81e5bdbb09b73770a278ad7dcf74ba80a754bf0))
* **YouTube - Navigation bar:** Keep the inline player in place while the bar slides on scroll ([b7b5816](https://github.com/MorpheApp/morphe-patches/commit/b7b5816358d4cdd85aee3a9cd542fc134605a8c2)), closes [#6345](https://github.com/MorpheApp/morphe-patches/issues/6345)
* **YouTube - Navigation bar:** Remove "Disable navigation buttons without labels" setting and always show the navigation buttons with labels ([ed25167](https://github.com/MorpheApp/morphe-patches/commit/ed251671efaf89d34828a4d4ee4ca2f2f79e40cc))
* **YouTube - Navigation bar:** Selected button indicator of the glass navigation bar cuts a long label with its round corners ([919b5bf](https://github.com/MorpheApp/morphe-patches/commit/919b5bfc3336e4a053c56e9c84ef78cfad9ada67))
* **YouTube - Navigation bar:** Touch feedback of the glass navigation bar overflows the capsule ([d387f7a](https://github.com/MorpheApp/morphe-patches/commit/d387f7abce645c1a9eef6c11f8d378bdde8a0f75))
* **YouTube - Open channel of live avatar:** Live avatar of the channel bar of the watch page opens the live video ([852e447](https://github.com/MorpheApp/morphe-patches/commit/852e4476544aaaf33090e120634e019c2ae0a051))
* **YouTube - Open channel of live avatar:** Live avatar opens the live video in landscape on tablets ([69c1f00](https://github.com/MorpheApp/morphe-patches/commit/69c1f00a4989d1c472cf379cd11e43a83303a824))
* **YouTube - Playback speed:** "isPlaybackRateSelectorMenuVisible failure" error when opening the speed menu in a resizable window ([810187f](https://github.com/MorpheApp/morphe-patches/commit/810187fe70627ffb0be521e53fa1fbb61db8025a))
* **YouTube - Player icon style:** Apply styles to the play button on all targets ([#6157](https://github.com/MorpheApp/morphe-patches/issues/6157)) ([a1d4f86](https://github.com/MorpheApp/morphe-patches/commit/a1d4f869e57e07d0f285d71c5e7b579676bd2f18))
* **YouTube - Playlist cleanup:** Clean up the liked videos ([4e902b7](https://github.com/MorpheApp/morphe-patches/commit/4e902b7987e1e389f9af43916381632c713c17b5))
* **YouTube - Playlist cleanup:** Use generated view IDs for radio groups and guard number label ([df6aec4](https://github.com/MorpheApp/morphe-patches/commit/df6aec40325d0aa4b38e31c03aecde2362219daf))
* **YouTube - Remove background playback restrictions:** Paused video resumes after the screen is unlocked when the decoder fails to start again ([99b7584](https://github.com/MorpheApp/morphe-patches/commit/99b758461f6dcb4c0c17c681b5748c2675246bba))
* **YouTube - Remove background playback restrictions:** Video resumes after the screen is unlocked ([51cab6e](https://github.com/MorpheApp/morphe-patches/commit/51cab6eb58020c00ba375acf374f8bc034f539e2))
* **YouTube - Settings:** Match Morphe settings titles, dividers and icons to the app settings ([#6038](https://github.com/MorpheApp/morphe-patches/issues/6038)) ([898f690](https://github.com/MorpheApp/morphe-patches/commit/898f6907cc969270b618e7d51479b35160bc6dbe))
* **YouTube - Settings:** Match the native spacing under section titles ([98fb358](https://github.com/MorpheApp/morphe-patches/commit/98fb3581d0251c58b45c6dae8422d585599f620e))
* **YouTube - Settings:** Morphe section titles use a different font than the YouTube settings on 21.45+ ([#5904](https://github.com/MorpheApp/morphe-patches/issues/5904)) ([0e1c731](https://github.com/MorpheApp/morphe-patches/commit/0e1c7313795bd2a813a51700ba264d021f3814be))
* **YouTube - Settings:** Remove extra space above the section divider ([2a4f579](https://github.com/MorpheApp/morphe-patches/commit/2a4f5799cbf40159220569a272a98e85e7ff453f))
* **YouTube - Settings:** Restore missing menu icons, use more app icons ([4c82956](https://github.com/MorpheApp/morphe-patches/commit/4c82956c32bf9003ebf2315f5424af47cd04b6a5))
* **YouTube - Shorts action buttons:** Buttons are hidden when the stock action buttons are hidden ([01a086d](https://github.com/MorpheApp/morphe-patches/commit/01a086de4094e644ab505d2bd74fea1145d2b749))
* **YouTube - Shorts action buttons:** Buttons grow or disappear after liking a Short with a like animation ([b45011d](https://github.com/MorpheApp/morphe-patches/commit/b45011d070baf05afbc1c27766261c3318a20ed5))
* **YouTube - Shorts action buttons:** Buttons stay on screen with the clear screen on ([50616c2](https://github.com/MorpheApp/morphe-patches/commit/50616c2418354bd31e268392973586d6858a69b2))
* **YouTube - Shorts action buttons:** Download button still shows when the patch is excluded ([492e4fd](https://github.com/MorpheApp/morphe-patches/commit/492e4fda9df4b33b24688f1b645d249f6c866243))
* **YouTube - SponsorBlock:** Keep the skip button above the player buttons on all screens ([cfa5812](https://github.com/MorpheApp/morphe-patches/commit/cfa5812de2a5576d5fb466cf5d3642925f79c37c))
* **YouTube - Spoof video streams:** Log the layout of SABR request bodies that cannot be read ([d42450a](https://github.com/MorpheApp/morphe-patches/commit/d42450a1526f82874eee39ab015a55876f1588b4))
* **YouTube - Theme:** Feed cards blend into the page with the app default light theme color on 21.44+ ([434b03c](https://github.com/MorpheApp/morphe-patches/commit/434b03c766e04f82cf8b55c0d39ef75ddf420ecb))
* **YouTube - Theme:** Feed cards that YouTube sends blend into the page with the default white light theme on 21.44+ ([df8002d](https://github.com/MorpheApp/morphe-patches/commit/df8002de49900fbf69db244e481c862d6ae76d0e))
* **YouTube - Theme:** Gradient at the top of the 'You' tab is hidden behind the top bar ([ed6e137](https://github.com/MorpheApp/morphe-patches/commit/ed6e137924e8bf93771b4c88afcd885cd11dabc9))
* **YouTube - Theme:** Previous page shows through the top bar and the tabs bar of a channel page while the channel page opens ([adf3392](https://github.com/MorpheApp/morphe-patches/commit/adf33928408f23cf210fd3cbde92ccf221b9a94d))
* **YouTube - Theme:** Status bar is dimmed with translucent black above the top bar of the home feed ([98fe55c](https://github.com/MorpheApp/morphe-patches/commit/98fe55ced28fab9ac8f8e9a65c3c1e26ac353b69))
* **YouTube - Translate posts:** Translate and Download image items shown in the player settings menu after a post menu ([73a68a5](https://github.com/MorpheApp/morphe-patches/commit/73a68a546fded5d25966b98211dba3d404b08ffb))
* **YouTube - Video bookmarks:** Video tapped in All bookmarks plays from the beginning instead of its bookmark ([8f57e69](https://github.com/MorpheApp/morphe-patches/commit/8f57e69e61c297462c18e50069b612cb1e5dedc8))
* **YouTube - Video quality:** "Open Advanced quality menu" still opening the quick quality menu ([3eee9b5](https://github.com/MorpheApp/morphe-patches/commit/3eee9b59a110688489fa08f142fc5daad5e260a7))
* **YouTube / YouTube Music - Glass menus:** Error logged on Samsung devices without the window blur flag ([8455ea4](https://github.com/MorpheApp/morphe-patches/commit/8455ea459fb188d58fc63bc2593671bdd633fed4))
* **YouTube / YouTube Music - Glass menus:** Wide buttons of the sheets have no background ([86d624d](https://github.com/MorpheApp/morphe-patches/commit/86d624d76e7b53c212e70c203676805d102c27ac))
* **YouTube Music - Android Auto:** Slow first request after boot returns nothing ([#6138](https://github.com/MorpheApp/morphe-patches/issues/6138)) ([68afacc](https://github.com/MorpheApp/morphe-patches/commit/68afacce882833d97980571a966c2c23799cc8d7))
* **YouTube Music - Animated artwork:** Add artwork brightness setting, add embedded webview login ([#5984](https://github.com/MorpheApp/morphe-patches/issues/5984)) ([ef38f14](https://github.com/MorpheApp/morphe-patches/commit/ef38f14cd1c172c87bb5f9a630b52fa5fc62d3e6))
* **YouTube Music - Animated artwork:** Spotify Canvas appears on podcast episodes ([#6347](https://github.com/MorpheApp/morphe-patches/issues/6347)) ([18b0477](https://github.com/MorpheApp/morphe-patches/commit/18b0477a5d3141172537db3cefed6493031f5f5b))
* **YouTube Music - Animated artwork:** Spotify Canvas fails to show with an error about TextureView foreground drawable ([a886d71](https://github.com/MorpheApp/morphe-patches/commit/a886d71342f000af26dae23069214e1ec5e340dd))
* **YouTube Music - Crossfade:** Pause no longer fades out after a song crossfades into the next one ([#5883](https://github.com/MorpheApp/morphe-patches/issues/5883)) ([0cddc67](https://github.com/MorpheApp/morphe-patches/commit/0cddc67f5a5a7fb3a7e5e9a588a00b1a2a9beecf))
* **YouTube Music - Glass Miniplayer:** Button alignment ([#6236](https://github.com/MorpheApp/morphe-patches/issues/6236)) ([c245749](https://github.com/MorpheApp/morphe-patches/commit/c245749a0ed78ffe138f3a5a8d47edb6ef160c49))
* **YouTube Music - Jam queue sharing:** App crashes at startup with `9.49.51` ([9d5a3ee](https://github.com/MorpheApp/morphe-patches/commit/9d5a3ee8472f706efdfd1d2d94b7006e245a5d8c))
* **YouTube Music - Lyrics:** Fix AI reasoning effort selector, timeouts, and error feedback ([#5960](https://github.com/MorpheApp/morphe-patches/issues/5960)) ([2b049db](https://github.com/MorpheApp/morphe-patches/commit/2b049db833e9372f2440a7aea2f53a4bc11108f8))
* **YouTube Music - Lyrics:** Open lyrics when the Lyrics button is scrolled off-screen ([#6307](https://github.com/MorpheApp/morphe-patches/issues/6307)) ([240d291](https://github.com/MorpheApp/morphe-patches/commit/240d291843d0da8b56ad474030b434ceb5811c7d))
* **YouTube Music - Navigation bar:** Glass navigation bar selected button, touch feedback, width and corners ([#6102](https://github.com/MorpheApp/morphe-patches/issues/6102)) ([611263e](https://github.com/MorpheApp/morphe-patches/commit/611263e4165f2d5640246ca24b3d084f5a303fab))
* **YouTube Music - Play album songs:** Tracks after the 25th of an album play the first track instead ([#5848](https://github.com/MorpheApp/morphe-patches/issues/5848)) ([a31fa19](https://github.com/MorpheApp/morphe-patches/commit/a31fa19cc3f526b81563dd8148dc557e143d6124))
* **YouTube Music - Remember shuffle state:** "Play next" or "Add to queue" reshuffles the queue ([#5944](https://github.com/MorpheApp/morphe-patches/issues/5944)) ([8b1dceb](https://github.com/MorpheApp/morphe-patches/commit/8b1dceb4d88ddb5a2d5379573ef2737e636c3b89))
* **YouTube Music - Remember shuffle state:** Queue is not shuffled after restarting the app ([fb31de8](https://github.com/MorpheApp/morphe-patches/commit/fb31de822e7d9d2ad60e58ff2505280538f72e64))
* **YouTube Music - Remember shuffle state:** Shuffle is not applied when playing from a playlist page ([5a0e0b7](https://github.com/MorpheApp/morphe-patches/commit/5a0e0b7bc354a3fb2914ac1fdddc3b6003a00e61))
* **YouTube Music - Settings:** Match the native settings list when menu icons are off ([#6044](https://github.com/MorpheApp/morphe-patches/issues/6044)) ([db1e539](https://github.com/MorpheApp/morphe-patches/commit/db1e5391facb68d69a5c6c7098cfa201a8126ac4))
* **YouTube Music - Smart Downloads:** Do not save the next song's title on the previous song after a skip ([#6291](https://github.com/MorpheApp/morphe-patches/issues/6291)) ([551ae32](https://github.com/MorpheApp/morphe-patches/commit/551ae32cd9240249f9ae6c7aeaefd663131fcf43))
* **YouTube Music - Smart Loudness Control:** Restore original Song Volume Boost behavior ([#5967](https://github.com/MorpheApp/morphe-patches/issues/5967)) ([10ca788](https://github.com/MorpheApp/morphe-patches/commit/10ca78871d7a024055889e39bbd6d8c7898ffdea))
* **YouTube Music - SponsorBlock:** Show segments over the played part and in the miniplayer ([#6377](https://github.com/MorpheApp/morphe-patches/issues/6377)) ([cd41691](https://github.com/MorpheApp/morphe-patches/commit/cd4169119ff1bb08534dc83310f5ebc2549848f6))
* **YouTube Music - Spoof video streams:** Change default spoof client to TV ([bd0b0bc](https://github.com/MorpheApp/morphe-patches/commit/bd0b0bc5a5ea335aa95eb1395f431dee860deee6))
* **YouTube Music - Third-party lyrics:** Correction of SpicyLyrics provider name ([#6064](https://github.com/MorpheApp/morphe-patches/issues/6064)) ([4aad86d](https://github.com/MorpheApp/morphe-patches/commit/4aad86d2f2e44b7691143ffea411aed9eda75db2))
* **YouTube Music - Third-party lyrics:** Keep translate-only and romanize-only mode on after a track with nothing to convert ([#6259](https://github.com/MorpheApp/morphe-patches/issues/6259)) ([05a8cba](https://github.com/MorpheApp/morphe-patches/commit/05a8cbaee6858adec6c3c34da77f068e66c8c4d6))
* **YouTube Music - Third-party lyrics:** minor bugs fix ([#6316](https://github.com/MorpheApp/morphe-patches/issues/6316)) ([c6da2e8](https://github.com/MorpheApp/morphe-patches/commit/c6da2e87e699351388aeb74371cf13f2c916c8c1))
* **YouTube Music - Third-party lyrics:** Provider compliance, Thai fix ([#5757](https://github.com/MorpheApp/morphe-patches/issues/5757)) ([ce4ec18](https://github.com/MorpheApp/morphe-patches/commit/ce4ec18a764717d02cdc04f5f6ab0040e5fdbc15))
* **YouTube Music - Third-party lyrics:** Providers fail on devices that format digits with non ASCII characters ([#6193](https://github.com/MorpheApp/morphe-patches/issues/6193)) ([cb88b58](https://github.com/MorpheApp/morphe-patches/commit/cb88b58353074d8fdc723129be4923dbff8853f3))
* **YouTube Music - Third-party lyrics:** Smooth secondary vocal transitions and synchronize tap-to-seek playback ([#6343](https://github.com/MorpheApp/morphe-patches/issues/6343)) ([14c3d14](https://github.com/MorpheApp/morphe-patches/commit/14c3d144285528051d7c4c02cfe96a7c68516594))
* **YouTube Music - Third-party lyrics:** Stop the lyrics panel ticker while the app is in the background ([#6257](https://github.com/MorpheApp/morphe-patches/issues/6257)) ([17d9379](https://github.com/MorpheApp/morphe-patches/commit/17d93790bd031b75ba480866c5f4e32a54e9e078))
* **YouTube Music - Third-party lyrics:** Temporary offset hint no longer covers the lyrics buttons ([fbe940d](https://github.com/MorpheApp/morphe-patches/commit/fbe940d0742a6874cb02bfa877fc88814af46887))
* **YouTube Music- Glass Navigation Bar:** Button spacing ignored when merged is on ([#6256](https://github.com/MorpheApp/morphe-patches/issues/6256)) ([1305661](https://github.com/MorpheApp/morphe-patches/commit/130566138671c1d75ec719d50581ce636d85e995))
* **YouTube:** "Search bar was not closed" error when search results are kept hidden under another page ([0353d65](https://github.com/MorpheApp/morphe-patches/commit/0353d65d73b388645e53a271e3eb4de0b197e973))
* **YouTube:** App can crash when the element config enables RenderNext for elements styled with CSS ([8d12c51](https://github.com/MorpheApp/morphe-patches/commit/8d12c51a67fb59eaf1f0646d2a97c249dce441e4))
* **YouTube:** App crashes after a restart with "Invalid CSSValue type" on 21.46+ ([#6126](https://github.com/MorpheApp/morphe-patches/issues/6126)) ([85486cc](https://github.com/MorpheApp/morphe-patches/commit/85486cc6755ba98e5ced10729d95f0e09e07a6b6))
* **YouTube:** Background audio is muted on Android 17 after another activity of the app was opened ([6465423](https://github.com/MorpheApp/morphe-patches/commit/6465423bfc0dc028724d5c2e1ca07cb3ef64b55e))
* **YouTube:** Feed thumbnail badges are missing on the cards whose title shows the DeArrow icon, such as the rows of a playlist of videos of the same channels ([ad181be](https://github.com/MorpheApp/morphe-patches/commit/ad181be7756b8b000fba775c4c03973bd7ce6c39))
* **YouTube:** Feed thumbnail like count overlaps the duration on the rows of a playlist ([#5852](https://github.com/MorpheApp/morphe-patches/issues/5852)) ([38f3795](https://github.com/MorpheApp/morphe-patches/commit/38f3795b4fe22702ef002df39c7111dff774ad8c))
* **YouTube:** Player buttons can hide or move with the fullscreen button of another player layout ([08e113c](https://github.com/MorpheApp/morphe-patches/commit/08e113ca21ee83875495c694cdaa250801c2d1f6))
* **YouTube:** Player menu items added by Morphe, such as "Video effects", are missing in the menu of downloaded videos ([d9ff30f](https://github.com/MorpheApp/morphe-patches/commit/d9ff30f3545470afc180bfbd40781ca9e9fd1b63))
* **YouTube:** Remove the patch that disables RenderNext ([#6355](https://github.com/MorpheApp/morphe-patches/issues/6355)) ([8c62f48](https://github.com/MorpheApp/morphe-patches/commit/8c62f488600efc7bf5555ee803239b35def60ef4))
* **YouTube:** Search bar is not focused when the app is opened from the Search shortcut ([#5895](https://github.com/MorpheApp/morphe-patches/issues/5895)) ([69a294c](https://github.com/MorpheApp/morphe-patches/commit/69a294c314532d6bc0468a601c05fbed25f9331f))
* **YouTube:** Stock mute button is not spaced like the other player buttons ([5adcb8f](https://github.com/MorpheApp/morphe-patches/commit/5adcb8fbcec0e2a4bfad56b731786858788836d5))
* **YouTube:** Tinted icons change the shared state of their resource ([4150043](https://github.com/MorpheApp/morphe-patches/commit/41500434e925bf6250c5560ead0181e74a8f839a))

### 🚀 Updated App Support

* **Reddit:** Add experimental support for `2026.50.0` ([adb6ddb](https://github.com/MorpheApp/morphe-patches/commit/adb6ddb50e4179c235bd42b9059ce871c4b97e6b))
* **YouTube Music:** Add experimental support for `9.49.51` ([8f2564a](https://github.com/MorpheApp/morphe-patches/commit/8f2564a71c248810492002dedcf0ab3d7422e81b))
* **YouTube Music:** Add experimental support for `9.50.51` ([9582b5d](https://github.com/MorpheApp/morphe-patches/commit/9582b5d3aa61b64e43b2f32c0da341402a9abd6f))
* **YouTube:** Add experimental support for `21.49.124` ([82a7124](https://github.com/MorpheApp/morphe-patches/commit/82a7124bc2e64304a4b5b4241085df2f3b7e5caa))

Official Morphe Patches 2.6.0-dev.15:

### 🐛 Bug Fixes

* **YouTube - Add to queue:** Open the native queue from the player overlay ([#6393](https://github.com/MorpheApp/morphe-patches/issues/6393)) ([fe81b9b](https://github.com/MorpheApp/morphe-patches/commit/fe81b9babc588f3d280746e749c0f7883fd073bf))
* **YouTube - Hide ads:** History shelf of the You tab is hidden when it shows a playlist and "Hide YouTube Premium promotions" is on ([b3a2b23](https://github.com/MorpheApp/morphe-patches/commit/b3a2b2317f953772bc2474f156c15b014bf1437c))
* **YouTube / YouTube Music - Glass menus:** Wide buttons of the sheets have no background ([86d624d](https://github.com/MorpheApp/morphe-patches/commit/86d624d76e7b53c212e70c203676805d102c27ac))
* **YouTube Music - SponsorBlock:** Show segments over the played part and in the miniplayer ([#6377](https://github.com/MorpheApp/morphe-patches/issues/6377)) ([cd41691](https://github.com/MorpheApp/morphe-patches/commit/cd4169119ff1bb08534dc83310f5ebc2549848f6))

Official Morphe Patches 2.6.0-dev.14:

### ✨ New Features

* **YouTube - SponsorBlock:** Use one player button to vote on and create segments ([#6374](https://github.com/MorpheApp/morphe-patches/issues/6374)) ([b0d5263](https://github.com/MorpheApp/morphe-patches/commit/b0d5263f467b47b811eb5a36752598d39c564f3d))

### 🐛 Bug Fixes

* **YouTube - Ambient mode:** Status bar of the Shorts does not blend with the dark fade of the top bar ([#6376](https://github.com/MorpheApp/morphe-patches/issues/6376)) ([cd870bc](https://github.com/MorpheApp/morphe-patches/commit/cd870bc641bc0f844cada62d4cab506c637b5721))
* **YouTube - Hide status bar:** Status bar background keeps the height of the whole status bar on 21.49+ when the window is kept below the status bar ([b4933d0](https://github.com/MorpheApp/morphe-patches/commit/b4933d07a6f04a33c5ee2b3f311ca6a7b754da1d))
* **YouTube - Miniplayer:** Docked minimal miniplayer continued on startup is not docked ([06911a9](https://github.com/MorpheApp/morphe-patches/commit/06911a91d640294673f1907004234245821347ad))
* **YouTube - Navigation bar:** Glass navigation bar loses its blur after it auto-hides on scroll ([1447544](https://github.com/MorpheApp/morphe-patches/commit/14475448e9dd2b70d09e6f61fafd60e08e592b1a))
* **YouTube - SponsorBlock:** Keep the skip button above the player buttons on all screens ([cfa5812](https://github.com/MorpheApp/morphe-patches/commit/cfa5812de2a5576d5fb466cf5d3642925f79c37c))
* **YouTube - Theme:** Feed cards that YouTube sends blend into the page with the default white light theme on 21.44+ ([df8002d](https://github.com/MorpheApp/morphe-patches/commit/df8002de49900fbf69db244e481c862d6ae76d0e))
* **YouTube Music - Glass Miniplayer:** Button alignment ([#6236](https://github.com/MorpheApp/morphe-patches/issues/6236)) ([c245749](https://github.com/MorpheApp/morphe-patches/commit/c245749a0ed78ffe138f3a5a8d47edb6ef160c49))
* **YouTube Music - Third-party lyrics:** Correction of SpicyLyrics provider name ([#6064](https://github.com/MorpheApp/morphe-patches/issues/6064)) ([4aad86d](https://github.com/MorpheApp/morphe-patches/commit/4aad86d2f2e44b7691143ffea411aed9eda75db2))
* **YouTube Music - Third-party lyrics:** Smooth secondary vocal transitions and synchronize tap-to-seek playback ([#6343](https://github.com/MorpheApp/morphe-patches/issues/6343)) ([14c3d14](https://github.com/MorpheApp/morphe-patches/commit/14c3d144285528051d7c4c02cfe96a7c68516594))
* **YouTube:** Remove the patch that disables RenderNext ([#6355](https://github.com/MorpheApp/morphe-patches/issues/6355)) ([8c62f48](https://github.com/MorpheApp/morphe-patches/commit/8c62f488600efc7bf5555ee803239b35def60ef4))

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
