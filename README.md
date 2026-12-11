# Config UI

Shared in-game configuration screen for MarryBye's Minecraft 1.7.10 mods.

The library provides the screen, categories, toggles, numeric fields, text fields, and reset action. Each mod registers a provider that describes its options and supplies getters, setters, and a save callback.

## Requirements

Config UI runs on Minecraft 1.7.10 with Forge 10.13.4.1614 and the GT New Horizons runtime stack. Every entry below is
mandatory: the library is not loaded without it.

| Dependency | Minimum version | Manual download |
| --- | --- | --- |
| Minecraft Forge | 10.13.4.1614 | [Forge 1.7.10 downloads](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.7.10.html) |
| lwjgl3ify | 3.1.1 | [Modrinth](https://modrinth.com/mod/lwjgl3ify) |
| UniMixins | 0.3.2-all | [Modrinth](https://modrinth.com/mod/unimixins) |
| GTNHLib | 0.12.17 | [Modrinth](https://modrinth.com/mod/gtnhlib) |
| Hodgepodge | 2.8.23 | [Modrinth](https://modrinth.com/mod/hodgepodge) |
| Angelica | 2.2.52 | [Modrinth](https://modrinth.com/mod/angelica) |

lwjgl3ify provides the Java 25 runtime and UniMixins provides Mixin; neither can be skipped.

## Installation

### From a release

Config UI is a library, not a standalone mod: it does nothing on its own and is required by Neorism, Combat Backport,
Villager Trades Backport, Aqua Acrobatics, Fortune Ores Redropped, and Passable Leaves.

1. Download `ConfigUI-<version>-1.7.10-GMRS.jar` from
   [Releases](https://github.com/MarryBye/ConfigUI-1.7.10-GMRS/releases). The plain jar is the playable one; the `-dev`
   and `-sources` jars are not.
2. Put it in the `mods/` folder of the instance, next to the mod that uses it.
3. Add every dependency from the table above to the same `mods/` folder.

### From source

1. Install JDK 25. The build pins it in `.java-version` and `gradle/gradle-daemon-jvm.properties`.
2. Build the library:

   ```bash
   ./gradlew build
   ```

3. The playable jar is written to `build/libs/` as `ConfigUI-<version>-1.7.10-GMRS.jar`. Gradle resolves the
   dependencies from `dependencies.gradle`; do not place dependency jars in `libs/`.
4. `./gradlew runClient` starts a development client with the library and its dependencies on the classpath. Use a mod
   that registers a provider to open the screen.

Mods that build against the library resolve it from JitPack as
`com.github.MarryBye:ConfigUI-1.7.10-GMRS:<tag>`.

## Usage

```java
ConfigUiRegistry.register(new MyConfigProvider());

@Mod(modid = MyMod.MODID, guiFactory = MyGuiFactory.class)
public class MyMod {
}
```

```java
public class MyGuiFactory extends ConfigUiFactory {
    public MyGuiFactory() {
        super(MyMod.MODID, MyConfigScreen.class);
    }
}

public class MyConfigScreen extends GuiConfigScreen {
    public MyConfigScreen(GuiScreen parent) {
        super(parent, MyMod.MODID);
    }
}
```

The provider builds categories and entries:

```java
public class MyConfigProvider implements ConfigScreenProvider {
    @Override
    public String getModId() {
        return MyMod.MODID;
    }

    @Override
    public String getTitleKey() {
        return "config.mymod.title";
    }

    @Override
    public void build(ConfigScreenBuilder builder) {
        ConfigCategory general = builder.category("general", "config.mymod.category.general");
        builder.bool(general, "config.mymod.enabled", "config.mymod.enabled.tooltip",
            () -> MyConfig.enabled, value -> MyConfig.enabled = value, true);
        builder.onSave(MyConfig::save);
    }
}
```

## License

MIT. See `LICENSE`.
