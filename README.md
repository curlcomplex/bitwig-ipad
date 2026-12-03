# Bitwig on iPad

This project runs Bitwig Studio’s original interface and audio engine on iPad. You build it on an Apple silicon Mac using your own copy of Bitwig Studio. Installing on a physical iPad requires a paid Apple Developer membership that supports Network Extensions. This independent project is unaffiliated with Bitwig GmbH.

## iPad compatibility

**Bitwig Studio 6.1.10** runs on the iPad mini (A17 Pro). A saved Poly Grid project played through the built-in speaker at both 1× and 4×. The MPE keyboard opens from the same inset button in the bottom-right corner.

On 6.1.10, Grid edits run on the iPad. The engine uses precompiled DSP when available and interprets supported new DSP as you edit. Those edits need no Mac connection, rebuild or reinstall. Interpreted modules can use more CPU, especially at 4×. See the [6.1.10 Grid and build guide](tests/grid-rate/README.md).

The wider compatibility checks below used **6.1.7 on iPadOS 26.6**.

| Area | What works on the iPad | Limits and requirements |
| --- | --- | --- |
| Launch | The original interface and audio engine run with the local JIT helper. | Requires Developer Mode and trusted developer pairing. Standalone launch after reboot is unverified. |
| Input and windows | Multitouch notes on the onscreen keyboard, mouse right-click, hardware keyboard shortcuts, and movable, resizable plug-in editors. | Physical portrait layout remains unverified. |
| Audio and MIDI | Recording and playback through the built-in microphone and speaker or a Zoom U-44. | The U-44’s MIDI ports appear in Bitwig. Sending and receiving MIDI through them remains untested. |
| DSP | The audio engine uses multiple cores on the A17 Pro. | Heavier test sessions produced audio underruns. There is no established glitch-free track count. |
| Desktop plug-ins | Surge XT, CHOW Tape Model, Xfer OTT, Neural Amp Modeler, and supported FabFilter releases load with their original editors. Adding or removing a prepared folder in Files refreshes the browser. | Only specific ARM64 plug-in versions have preparation recipes. Raw desktop bundles require preparation on a Mac. |
| Projects and recording | Activated projects save and reopen on the iPad. Master Recording produces a playable WAV. | Saving and exporting require Bitwig activation. |
| Grid DSP rate | The optional 6.1.7 build setting adds per-device 1× and 4× processing to Poly Grid, FX Grid, and Note Grid. | Polymer is outside its scope. 4× is the default. |

[Compatibility details and audio routing](https://github.com/curlcomplex/bitwig-ipad/blob/epic/6.1.7-multitouch/docs/compatibility.md)

## Build setup

Use the [current branch, `epic/6.1.7-multitouch`](https://github.com/curlcomplex/bitwig-ipad/tree/epic/6.1.7-multitouch). The default branch contains an older implementation.

```sh
git clone --branch epic/6.1.7-multitouch https://github.com/curlcomplex/bitwig-ipad.git
cd bitwig-ipad
```

- Apple silicon Mac with Xcode, Python 3.10 or newer, and a macOS JDK for JNI headers (use JDK 25 or newer for 6.1.10 hosts and the 6.1.7 plug-in and Grid options). Set `BITWIG_JDK_HOME` to choose the JDK explicitly.
- A local ARM64 Bitwig Studio 6.1.10 or 6.1.7 app. The builders also accept 6.1.4.
- A compatible iOS Java 25 runtime at `vendor/java25-ios` with `lib/`, `conf/`, and `release`. See [runtime sources and local inputs](https://github.com/curlcomplex/bitwig-ipad/blob/epic/6.1.7-multitouch/THIRD_PARTY.md).

```sh
export BITWIG_APP="/path/to/Bitwig Studio 6.1.7.app"
```

Builds read your local binaries, leave the originals intact, and print the output path under `build/`.

## Install on an iPad

You need XcodeGen, a trusted iPad with Developer Mode enabled, and Apple development signing that supports App Groups and the Network Extensions capability. See [Apple’s capability matrix](https://developer.apple.com/help/account/reference/supported-capabilities-ios/) and [helper inputs and attribution](https://github.com/curlcomplex/bitwig-ipad/blob/epic/6.1.7-multitouch/THIRD_PARTY.md).

Set the following environment variables for the same target across all build commands. Keep the bundle prefix and groups when updating an existing installation.

| Variable | Value |
| --- | --- |
| `BITWIG_BUNDLE_PREFIX` | Your reverse-DNS prefix. The host identifier is `<prefix>.nativehost`. |
| `BITWIG_DEVELOPMENT_TEAM` | Your Apple Developer team ID. |
| `BITWIG_APP_GROUP` | Registered App Group for project and audio data. |
| `BITWIG_IPC_GROUP` | Registered App Group for named semaphores, at most 14 characters including `group.`. |

```sh
python3 scripts/audit-native-port.py
python3 scripts/build-native-engine-probe.py --device
# 6.1.7
python3 scripts/build-native-host.py --device --embedded-tunnel --embedded-engine

# 6.1.10, using a local copy of Bitwig Studio 6.1.10
python3 tests/grid-rate/6.1.10/build-factory-signed-dsp-catalog.py \
  "$BITWIG_APP" "$PWD/build/grid-catalog"
python3 scripts/build-native-host.py --device --embedded-tunnel --embedded-engine \
  --grid-rate-overlay --signed-dsp-catalog "$PWD/build/grid-catalog/catalog-ios.a"
```

Install the signed `.app` printed by the builder with Xcode’s Devices and Simulators window, or run `xcrun devicectl device install app --device <device-id> "/path/to/BitwigNativeHost.app"`. Copy your existing trusted developer pairing record to the installed app before opening it.

```sh
xcrun devicectl device copy to --device <device-id> \
  --domain-type appDataContainer --domain-identifier "$BITWIG_BUNDLE_PREFIX.nativehost" \
  --source "/path/to/pairing.plist" --destination Documents/pairing.plist
```

Open Bitwig on the iPad and approve the local tunnel when prompted. Keep pairing and signing materials private.

## Manage prepared plug-ins in Files

Add `--independent-plugins --surge-editor-clap-include /path/to/clap/include` to the iPad host build. Use headers from the [CLAP SDK](https://github.com/free-audio/clap). In Bitwig **Settings → Plug-ins**, select **with Bitwig**.

Prepare supported desktop plug-ins on the Mac with the same Apple Development signing identity used for the host. Pass `--library` to prepare a local library or provide individual bundle paths. Run `python3 scripts/prepare-plugins.py --help` for options and see the [supported FabFilter releases](https://github.com/curlcomplex/bitwig-ipad/blob/epic/6.1.7-multitouch/scripts/fabfilter_clap.py).

```sh
python3 scripts/prepare-plugins.py --library /Library/Audio/Plug-Ins \
  --output "$PWD/Prepared Plug-ins" --sign "Apple Development: Your Name"
```

1. Open Bitwig once, then go to **Files → On My iPad → Bitwig → Plug-ins**.
2. Copy each prepared folder directly into **Plug-ins**, keeping its `Package.plist` and contents together.
3. Return to Bitwig to refresh the browser on 6.1.7. Other supported builds pick up folder changes at the next launch.

Remove a plug-in by removing its prepared folder in Files. Loaded instances keep their current resources until the audio engine restarts. Existing prepared installs migrate to the Files folder once. Preparation preserves the original plug-in identities for saved projects. Automatic preparation of original desktop bundles added through Files is tracked in [issue #29](https://github.com/curlcomplex/bitwig-ipad/issues/29).

For local builds that bundle supported plug-ins inside the signed app, see the options in `python3 scripts/build-native-host.py --help` and the [supported releases and inputs](https://github.com/curlcomplex/bitwig-ipad/blob/epic/6.1.7-multitouch/THIRD_PARTY.md).

## Choose a Grid DSP rate

For the supported 6.1.7 and 6.1.10 builds, add `--grid-rate-overlay` to the iPad host build above. In the Poly Grid, FX Grid, or Note Grid device Inspector, **DSP rate** offers **1×** at the host sample rate and **4×** at the original rate. Each device saves its choice with the project and defaults to **4×**. Custom sources outside the supported profile keep the entire device at **4×**. Unmodified Bitwig opens the project at **4×** and drops the setting if it saves the project again.

At **1×**, oscillators and nonlinear modules can alias more. Modules with their own HQ stages may still oversample. CPU usage depends on the patch. The [Grid setup guide](https://github.com/curlcomplex/bitwig-ipad/blob/epic/6.1.7-multitouch/tests/grid-rate/README.md) also covers macOS preparation with Patchbay. The desktop loader has been checked headlessly.

## Run in Simulator

Install an ARM64 iPad Simulator runtime in Xcode. Use `xcrun simctl list devices` for local Simulator identifiers.

```sh
python3 scripts/audit-native-port.py
python3 scripts/build-native-java-probe.py
python3 scripts/build-native-host.py --run --simulator <simulator-id>
```

Omit `--run --simulator <simulator-id>` to build without installing or launching.

## Source and licensing

The repository provides source for the host and compatibility code. Bitwig Studio, generated apps, and proprietary assets come from your local inputs. See the [MIT license and its scope](https://github.com/curlcomplex/bitwig-ipad/blob/epic/6.1.7-multitouch/LICENSE), [third-party notices](https://github.com/curlcomplex/bitwig-ipad/blob/epic/6.1.7-multitouch/THIRD_PARTY.md), and [Bitwig’s terms](https://www.bitwig.com/terms-conditions/).
