<div align="center">
<br>
<br>
<a target="_blank" rel="noopener noreferrer" href="docs/media/logo.png">
<img src="docs/media/logo.png" alt="TikTok Glass app icon" width="180" style="max-width: 100%;">
</a>
<div class="markdown-heading" dir="auto">
<h1 tabindex="-1" class="heading-element" dir="auto">TikTokGlass</h1>
<a id="user-content-tiktok-glass" class="anchor" aria-label="Permalink: TikTokGlass" href="#tiktok-glass">
<svg data-component="Octicon" class="octicon octicon-link" viewBox="0 0 16 16" version="1.1" width="16" height="16" aria-hidden="true">
<path d="m7.775 3.275 1.25-1.25a3.5 3.5 0 1 1 4.95 4.95l-2.5 2.5a3.5 3.5 0 0 1-4.95 0 .751.751 0 0 1 .018-1.042.751.751 0 0 1 1.042-.018 1.998 1.998 0 0 0 2.83 0l2.5-2.5a2.002 2.002 0 0 0-2.83-2.83l-1.25 1.25a.751.751 0 0 1-1.042-.018.751.751 0 0 1-.018-1.042Zm-4.69 9.64a1.998 1.998 0 0 0 2.83 0l1.25-1.25a.751.751 0 0 1 1.042.018.751.751 0 0 1 .018 1.042l-1.25 1.25a3.5 3.5 0 1 1-4.95-4.95l2.5-2.5a3.5 3.5 0 0 1 4.95 0 .751.751 0 0 1-.018 1.042.751.751 0 0 1-1.042.018 1.998 1.998 0 0 0-2.83 0l-2.5 2.5a1.998 1.998 0 0 0 0 2.83Z"></path>
</svg>
</a>
</div>
<h3 tabindex="-1" class="heading-element" dir="auto">iOS 26 Liquid Glass, inside TikTok & Douyin</h3>
<br>

[![Latest release](https://img.shields.io/github/v/release/zaitxcode/TikTokGlass?style=for-the-badge&labelColor=0d1117)](https://github.com/zaitxcode/TikTokGlass/releases)
[![License](https://img.shields.io/github/license/zaitxcode/TikTokGlass?style=for-the-badge&labelColor=0d1117)](https://github.com/zaitxcode/TikTokGlass/blob/main/LICENSE)
[![Downloads](https://img.shields.io/github/downloads/zaitxcode/TikTokGlass/total?style=for-the-badge&labelColor=0d1117&cacheSeconds=3600)](https://github.com/zaitxcode/TikTokGlass/releases)

<br>
<p>
<a href="#download"><strong>Download</strong></a> ·
<a href="#features"><strong>Features</strong></a> ·
<a href="#setup"><strong>Setup</strong></a> ·
<a href="#credits"><strong>Credits</strong></a> ·
<a href="#disclaimer"><strong>Disclaimer</strong></a>
</p>
</div>

---

<div class="markdown-alert markdown-alert-important" dir="auto">
<p class="markdown-alert-title" dir="auto"><svg data-component="Octicon" class="octicon octicon-report mr-2" viewBox="0 0 16 16" version="1.1" width="16" height="16" aria-hidden="true"><path d="M0 1.75C0 .784.784 0 1.75 0h12.5C15.216 0 16 .784 16 1.75v9.5A1.75 1.75 0 0 1 14.25 13H8.06l-2.573 2.573A1.458 1.458 0 0 1 3 14.543V13H1.75A1.75 1.75 0 0 1 0 11.25Zm1.75-.25a.25.25 0 0 0-.25.25v9.5c0 .138.112.25.25.25h2a.75.75 0 0 1 .75.75v2.19l2.72-2.72a.749.749 0 0 1 .53-.22h6.5a.25.25 0 0 0 .25-.25v-9.5a.25.25 0 0 0-.25-.25Zm7 2.25v2.5a.75.75 0 0 1-1.5 0v-2.5a.75.75 0 0 1 1.5 0ZM9 9a1 1 0 1 1-2 0 1 1 0 0 1 2 0Z"></path></svg>Important</p>
<p dir="auto">TikTokGlass is not affiliated with, endorsed by, or connected to TikTok, ByteDance, Douyin, or Meta in any way. It needs Android 13+, root, and LSPosed or Vector (libxposed API 102). Use it at your own discretion.</p>
</div>

---

<div align="center" dir="auto">
<a target="_blank" rel="noopener noreferrer" href="docs/media/banner.png">
<img src="docs/media/banner.png" alt="TikTok Glass" width="100%" style="max-width: 100%;">
</a>
</div>

---

## Features

### The Glass
- **Floating bar** — your feed scrolls under a capsule of real liquid glass
- **A lens that bends light** at the edges, just like iOS 26
- **Light & dark themes** — matches TikTok/Douyin's own theme automatically
- **Shrinks while you scroll**, comes back when you scroll up
- **Side rail on tablets**, with its own vertical glass capsule

### The Pill
- **Slides between tabs** with spring physics (Home, Friends, Create, Inbox, Profile for TikTok / Home, Following, Live, Mall, Profile for Douyin)
- **Adaptive width** — resizes dynamically for every tab label so nothing clips
- **Drag it** with your finger to switch tabs cleanly
- **Never freezes**, running smoothly on Android's RenderThread

### The App
- **Tune everything live** — blur, tint, lens, size, pill and more, with a live TikTok/Douyin preview
- **Two styles** — HyperOS (Miuix) or Material 3 Expressive
- **Make it yours** — light, dark or AMOLED, wallpaper colors or your own key color
- **One tap to restart TikTok/Douyin** and sync settings via LSPosed remote preferences

### Safe by Design
- **Only visual** — hooks system Views only; never touches your account, messages or network
- **If something breaks, it steps aside** — TikTok/Douyin keeps working normally

---

## Supported Apps

| App | Package Name | Variant |
|-----|--------------|---------|
| TikTok Global | `com.zhiliaoapp.musically` | ✅ Full support |
| TikTok Global (Legacy) | `com.ss.android.ugc.trill` | ✅ Full support |
| Douyin (China) | `com.ss.android.ugc.aweme` | ✅ Full support |
| Douyin Lite | `com.ss.android.ugc.aweme.lite` | ✅ Full support |
| Douyin Speed | `com.ss.android.ugc.aweme.speed` | ✅ Full support |

---

## Download

Grab the latest APK from the [Releases](https://github.com/zaitxcode/TikTokGlass/releases) page.

---

## Setup

1. Install the APK.
2. In **LSPosed** or **Vector** (API 102), enable **TikTokGlass** and tick **TikTok** (and/or **Douyin**).
3. Make sure **TikTokGlass** is excluded from root/denylist hiding so settings sync.
4. Open **TikTokGlass** and tap **Restart TikTok/Douyin**.

That's it. You'll need **Android 13 or newer**, **root**, and **LSPosed** or **Vector**.

---

## Glass Effect Details

The glass effect implements true iOS 26 Liquid Glass rendering:

- **Variable Gaussian Blur** — Configurable blur radius (0-50px) using RenderScript with box blur fallback
- **Lens Refraction** — Sweep gradient at edges simulating glass lens distortion
- **Specular Highlights** — Top-down light source simulation with vertical edge catches
- **Inner Shadow** — Radial gradient for depth perception
- **Subtle Border** — 0.5px semi-transparent stroke for glass edge definition
- **Dynamic Tint** — Content-aware color adaptation (wallpaper extraction supported)

---

## Customization

All settings adjustable in the companion app:

| Setting | Range | Default |
|---------|-------|---------|
| Blur Radius | 0-50px | 20px |
| Tint Intensity | 0-100% | 12% |
| Glass Opacity | 0-100% | 85% |
| Corner Radius | 0-100dp | 28dp |
| Specular Intensity | 0-100% | 30% |
| Shadow Elevation | 0-30dp | 8dp |
| Animation Speed | 0.1x-3x | 1.0x |
| Pill Style | Auto/Pill/Bar | Auto |
| Theme Mode | System/Light/Dark/AMOLED | System |

---

## Architecture

```
TikTokGlass/
├── app/
│   ├── src/main/
│   │   ├── java/com/zaitxcode/tiktokglass/
│   │   │   ├── module/           # Xposed/LSPosed module entry
│   │   │   ├── hooks/            # TikTok & Douyin UI hooks
│   │   │   ├── glass/            # Glass render engine & floating bar
│   │   │   ├── utils/            # Package detection utilities
│   │   │   ├── ui/
│   │   │   │   ├── main/         # Main activity (Compose)
│   │   │   │   ├── settings/     # Settings activity (Compose + DataStore)
│   │   │   │   └── theme/        # Material 3 theming
│   │   │   └── TikTokGlassApplication.kt
│   │   ├── res/
│   │   │   ├── values/           # Strings, colors, themes
│   │   │   ├── xml/              # Backup & data extraction rules
│   │   │   └── drawable/         # Icons & splash
│   │   └── AndroidManifest.xml
│   ├── build.gradle.kts
│   └── proguard-rules.pro
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew / gradlew.bat
└── LICENSE
```

---

## Credits

Forked from [InstaGlass](https://github.com/maciasdav/InstaGlass) by [David Macias](https://github.com/maciasdav).

- [Miuix](https://github.com/compose-miuix-ui/miuix)
- [KernelSU](https://github.com/tiann/KernelSU)
- [LSPosed](https://github.com/JingMatrix/LSPosed)
- [Kyant0/backdrop](https://github.com/Kyant0/backdrop)

Adapted for TikTok & Douyin by [Mohamed Zaitoon](https://github.com/zaitxcode).

---

## Disclaimer

TikTokGlass is an independent, personal project. It is **not** associated with TikTok, ByteDance, Douyin, Meta, or any of their parent companies.

---

## License

MIT License — see [LICENSE](LICENSE) for details.