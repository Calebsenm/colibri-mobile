# colibriUI

Declarative UI framework for Android in **Java only**. No Gradle, no XML layouts,
no `findViewById` — you describe the UI as a tree of components and the framework
renders it with real Android views. A built-in CLI creates, builds, installs and
runs your app with a direct pipeline (`aapt2 → javac → d8 → zipalign → apksigner`).

```java
import static colibriui.widgets.UI.*;

return Screen(
    Header("My App"),
    Center(Column(
        Display(String.valueOf(count.get())),
        Row(
            Danger("−", () -> count.update(n -> n - 1)),
            Gap(16),
            Success("+", () -> count.update(n -> n + 1))
        )
    ))
);
```

## Requirements

- JDK **21+**
- Maven 3.9+
- Android SDK (platform-tools + build-tools + platform android-36)

## Quickstart

```bash
# 1. Build and install the framework into your local Maven repo (~/.m2)
mvn clean install

# 2. Create your first app (templates: counter · blank · list · calculator)
java -jar cli/target/colibri-cli.jar create mi_app --org com.example
cd mi_app

# 3. Build and run on a connected phone (USB debugging) or emulator
java -jar ../cli/target/colibri-cli.jar doctor
java -jar ../cli/target/colibri-cli.jar run
```

Windows: `.\colibri.bat` works instead of `java -jar ...`.

## How it works

- **Screens are objects, not Activities.** One `AndroidHost` activity holds a
  stack; you navigate with `Navigator.push/pop/replace`.
- **State-driven.** `State.of(0)`, observe it in `onMount`, and the UI rebuilds
  automatically when it changes.
- **Typing-safe text fields.** Writes that originate inside an `EditText` are
  treated as input echoes: the `State` updates immediately, but the repaint
  derived from that same keystroke is deferred until the keyboard closes (or
  the next non-typing change), so Android never tears down the IME connection
  mid-keystroke. Legitimate rebuilds while the keyboard is open capture focus
  and selection first and restore them after layout — reopening the keyboard
  only if it was open, and with the same rules inside tabs.
- **Lifecycle hooks** on every screen: `onShown()` / `onHidden()` / `onUnmount()`
  for sensors, timers and media.
- **Theme by tokens.** Extend `Theme`, override `body()`, `card()`, `header()`…
  and register it before `super.onCreate`. Dark mode follows the system.
- **~110 widgets** in `UI.*`: layouts, inputs bound to `State`, cards, charts,
  virtualized lists, bottom navigation, bottom sheets, skeletons…
- **Real camera & video**: Camera2 preview (upright, no distortion, face
  detection), a looping `TextureView` player, room for your own controls.

```java
public final class HomeScreen extends Screen {
    private final State<Integer> count = State.of(0);

    @Override public void onMount(Runnable rebuild) {
        count.observe(rebuild);
    }

    @Override public Component build() {
        return Screen(
            Header("My App"),
            Column(Heading("Counter"), Display(String.valueOf(count.get())))
        );
    }
}
```

## Proven on a real phone

Built and tested on a physical Xiaomi device (not just an emulator):

- **Pulse** (live-streaming stress-test app): 12/12 screens verified, zero
  crashes. Found and fixed via real usage: rotated/stretched camera preview,
  video freezing with black flashes on loop (now 0 black frames in 12 s),
  a 2.5 s rebuild metronome flickering the feed (now guarded per tab/screen).
- **X clone**: timeline with working like/repost, compose, search, notifications,
  chat and profile. Found and fixed: virtualized list stuck at its estimated
  height (672 px vs 3141 px real), status-bar overlap, image cropping.
- **Text entry stress**: typing in bound fields (amounts, descriptions with
  accents, OTP boxes, search bars) keeps focus, cursor and keyboard steady;
  the root cause was a synchronous rebuild inside the IME commit detaching
  the focused `EditText`, which Android treats as end-of-session.
- Fixes were measured with logcat and pixel checks, not guessed.

## CLI

```text
create / init     new project (templates) / initialize current directory
build [--release] compile the APK (debug key, or your keystore via colibri.yaml)
run               build + install + launch
dev               watch, rebuild and relaunch on changes
doctor            verify JDK, Maven, SDK and adb
devices · logs · screenshot · config · add · clean
```

## Project structure

| Module | Contents |
|---|---|
| `core` | `Component` tree, `Style`, `State`, `Color`, `Glyph` icons, WebSocket client |
| `theme` | `Theme` tokens, `Colors`, dark mode |
| `widgets` | The `UI.*` widget catalog |
| `android` | Renderer, host/navigation, camera, video, charts, sensors, `Store`, `Feedback` |
| `cli` | The `colibri` CLI (scaffolding + build pipeline) |

The full user guide (in Spanish) is in [`docs/guia.md`](docs/guia.md);
design notes in [`docs/diseno.md`](docs/diseno.md), widget catalog in
[`docs/widgets.md`](docs/widgets.md), CLI reference in [`docs/cli.md`](docs/cli.md).

## Status

0.1.0 — core complete and verified on a real device. Known pending items:
finer-grained reconciliation (currently full rebuild), instrumented tests,
AAB output and Maven Central publishing.

## License

MIT — see [`LICENSE`](LICENSE).
