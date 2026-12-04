# Listenn

Listenn is an independent, free and open-source audiobook player for Android. Play audiobooks stored on your device and pick up where you left off without an account.

## What you can do

- Add a single audio file, a folder containing one book, or a library folder with one subfolder per book.
- Browse and jump between chapters, save bookmarks, and resume from your last position.
- Adjust playback speed and equalizer settings, set separate rewind and fast-forward intervals, and use a sleep timer.
- Read a synopsis from embedded metadata or Open Library when available.
- Use Material You Dark by default or choose another theme in Preferences.

Audio playback and library management work offline. Online cover and book-detail lookups require an internet connection.

If Android loses access to an audiobook source, choose **Reconnect audiobook folders** in the library and select the original file or folder again. If the source is on removable storage, reconnect it first. If it was moved, return it to its original location to keep its listening progress and bookmarks.

## Download

Listenn requires Android 9 or later. Download the signed APK from the [latest GitHub release](https://github.com/False-Avarice/Listenn/releases/latest). Listenn can be installed alongside Clio and keeps its own library, settings, and playback progress.

## Build and run

Set up JDK 25 and Android SDK Platform 37. In Android Studio, select the `freeDebug` variant and run it on an Android device or emulator. To build the APK and run unit tests from the project root, use these commands.

```sh
./gradlew :app:assembleFreeDebug
./gradlew voiceUnitTest
```

To try a multi-file audiobook, copy its folder to the device, choose **Add content → Folder** in Listenn, and select **Single book** when prompted.

Local builds use Android debug signing by default. Maintainers can build and publish the production APK using the [release workflow and checklist](RELEASING.md).

## Contributing

Bug reports, feature ideas, translations, and code contributions are welcome. See [Architecture](ARCHITECTURE.md) for the module layout.

## License and credits

Listenn is licensed under the [GNU General Public License version 3](LICENSE.md).

Listenn is based on [Clio Audiobook Player](https://github.com/mryx007/clio-audiobook-player), which builds on [Voice Audiobook Player](https://github.com/PaulWoitaschek/Voice) by Paul Woitaschek. Thanks to the contributors to both projects.
