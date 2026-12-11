# Config UI

Shared in-game configuration screen for MarryBye's Minecraft 1.7.10 mods.

The library provides the screen, categories, toggles, numeric fields, text fields, and reset action. Each mod registers a provider that describes its options and supplies getters, setters, and a save callback.

## Build

```bash
./gradlew build
```

Artifacts are written to `build/libs/` with the `ConfigUI-<version>-1.7.10-GMRS.jar` name.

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
