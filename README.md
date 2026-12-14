# Coordinate Calculator (CoordCalc by NW)

A client-side Fabric mod for Minecraft 26.4: an Overworld <-> Nether coordinate calculator.

- **V** (rebindable) opens the calculator screen.
- Type X / Y / Z in either the Overworld or the Nether row and the other row is converted live. X and Z are divided or multiplied by 8; Y stays the same.
- Your current position is filled in when the screen opens, in the row of the dimension you are in.
- A **Copy** button next to each row puts the coordinates on the clipboard.

**Requirements:** Minecraft 26.4, Fabric Loader 0.19.5+, Fabric API, Java 25.

## Building

```
./gradlew build
```
The jar is written to `build/libs/`.

## License

GPL-3.0-or-later. See [LICENSE](LICENSE).
