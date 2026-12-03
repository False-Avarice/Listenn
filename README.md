# Listenn

Listenn is a free, open-source audiobook player for Android. It plays files stored on your device, remembers where you stopped, and works without an account. Anyone is welcome to use it, report a bug, suggest a feature, or contribute.

Listenn is a fork of [Clio Audiobook Player](https://github.com/mryx007/clio-audiobook-player), which is based on [Voice](https://github.com/PaulWoitaschek/Voice) by Paul Woitaschek.

## What you can do

- Add a single audio file, a folder containing one book, or a library folder with one subfolder per book.
- Browse and jump between chapters, save bookmarks, and resume from your last position.
- Adjust playback speed and equalizer settings, set separate rewind and fast-forward intervals, and use a sleep timer.
- Read a synopsis from embedded metadata or Open Library when available.
- Use Material You Dark by default or choose another theme in Preferences.

Audio playback and library management work offline. Online cover and book-detail lookups require an internet connection.

## Download

[Download the signed Android APK](https://github.com/False-Avarice/Listenn/releases/latest). Listenn installs alongside Clio and keeps a separate library, settings, and playback progress. The APK is provided as-is.

## Build and run

Open the project in Android Studio, select the `freeDebug` variant, and run it on an Android device or emulator. You can also build the APK or run the unit tests from the project root.

```sh
./gradlew :app:assembleFreeDebug
./gradlew voiceUnitTest
```

To try a multi-file audiobook, copy its folder to the device, choose **Add content → Folder** in Listenn, and select **Single book** when prompted.

To sign the APK with the Listenn distribution key, place the private keystore at `signing/listenn.p12` and supply its password in `LISTENN_SIGNING_PASSWORD` before running `./gradlew :app:assembleFreeDebug --no-configuration-cache`. The keystore uses the alias `listenn`.

## Contributing

Bug reports, feature ideas, translations, and code contributions are welcome. See [Architecture](ARCHITECTURE.md) for the module layout.

## License

Listenn is licensed under the [GNU General Public License v3.0](LICENSE).
