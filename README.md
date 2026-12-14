# Razbary's Plugin Template

A starting point for a [Paper](https://papermc.io/) plugin on Minecraft **26.3**. Clone it, set the plugin’s name in one file, move the Java package to match, and build a jar you can drop on a server.

The sample plugin answers `/ping` with a string from `config.yml` (supports [MiniMessage](https://docs.advntr.dev/minimessage/format.html)). `/reloadconfig` lets operators and anyone with the `${pluginName}.reload` permission reload `config.yml`.

## What you need

- **JDK 25.** Paper 26.3 runs on Java 25, and this project compiles with a Java 25 toolchain. [Eclipse Temurin 25](https://adoptium.net/temurin/releases/?version=25) is a fine choice.
- **Gradle 9.** This project was last built with Gradle 9.7.1. Install it with your package manager (`brew install gradle` on macOS) or from [gradle.org](https://gradle.org/install/).
- **Paper 26.3 server** to try the jar. Download one from [papermc.io/downloads/paper](https://papermc.io/downloads/paper).

## Get the code

```bash
git clone https://github.com/Razbary/plugin-template.git
cd plugin-template
```

## Name the plugin

Everything that identifies the plugin is in `settings.gradle.kts`. `build.gradle.kts` reads those values, and the build writes them into `plugin.yml`.

| Key | What it becomes |
| --- | --- |
| `pluginName` | Plugin name. Also the folder name under `plugins/` on the server. |
| `pluginVersion` | Version in `plugin.yml` and in the jar name. |
| `pluginGroup` | Gradle `group`. |
| `pluginMain` | Fully qualified name of the class that extends `JavaPlugin`. The package on disk has to match this string. |
| `pluginApi` | `api-version` in `plugin.yml`, and the Paper API line `paper-api:<api>.build.+`. |
| `pluginJava` | Java toolchain version. Leave this at `25` for Paper 26.3. |
| `pluginAuthor` | `author` in `plugin.yml`. |
| `pluginDescription` | `description` in `plugin.yml`. |

`rootProject.name` is separate. It is the Gradle project name, and it is the jar’s file name. The published value is `plugin`, so the jar is `plugin-<version>.jar` until you change it.

Here is a full rename to a plugin called Homes, authored by Gleamier, in the package `com.example.homes`:

```kotlin
rootProject.name = "homes"

gradle.extra.apply {
    set("pluginName", "Homes")
    set("pluginVersion", "1.0.0")
    set("pluginGroup", "com.example.homes")
    set("pluginMain", "com.example.homes.Homes")
    set("pluginApi", "26.3")
    set("pluginJava", 25)
    set("pluginAuthor", "Gleamier")
    set("pluginDescription", "Homes for your server.")
}
```

Then make the source match `pluginMain`:

1. Move `src/main/java/razbary/plugin/plugin` to `src/main/java/com/example/homes`.
2. Rename `Plugin.java` to `Homes.java`, and rename the class from `Plugin` to `Homes`.
3. In every Java file, change the package `razbary.plugin.plugin` to `com.example.homes`, and update the imports and constructor parameter types that still say `Plugin`.

Leave the `${...}` tokens in `src/main/resources/plugin.yml` alone. `processResources` replaces them at build time. The reload permission is `${pluginPermission}.reload`, and `pluginPermission` is the plugin name in lower case, so this example registers `homes.reload`.

Build and you get `build/libs/homes-1.0.0.jar`.

## Build

From the project root, with JDK 25 on `JAVA_HOME`:

```bash
gradle build
```

The first build downloads the Paper API from `https://repo.papermc.io/repository/maven-public/`. The jar is written to `build/libs/`. Its name is `<rootProject.name>-<pluginVersion>.jar`, so the template as published produces `build/libs/plugin-1.0.0.jar`.

`gradlew` and `gradlew.bat` are in the repo. `.gitignore` excludes the whole `gradle/` directory, so a fresh clone has no `gradle/wrapper/gradle-wrapper.jar`. `./gradlew` needs that jar. Use a local Gradle install, as above. To generate a wrapper for yourself:

```bash
gradle wrapper
./gradlew build
```

Those generated files stay untracked until `gradle/wrapper/` is removed from `.gitignore` and committed.

## Run it on a server

1. Copy the jar into the server’s `plugins/` folder.
2. Restart the server. The first start copies the bundled `config.yml` to `plugins/<PluginName>/config.yml`. After that, edit the server copy. A new jar leaves an existing file in place.
3. In game, run `/ping`. The default reply is green “Pong” plus a clickable “click” that runs `/ping` again. Change the text in `ping-message`. MiniMessage tags are supported.
4. Run `/reloadconfig` to pick up config edits without a restart. Operators can run it. So can anyone granted the `${pluginName}.reload` permission (the plugin name in lower case, so the template node is `plugin.reload`). That node’s default is `op`, which is why operators have it until you grant it to someone else or change the default.

## Layout

```
settings.gradle.kts          name, version, main class, API, Java level
build.gradle.kts             Paper repository, Java toolchain, plugin.yml expansion
src/main/resources/
  plugin.yml                 manifest; ${...} values come from settings.gradle.kts
  config.yml                 default config, copied on first server start
src/main/java/razbary/plugin/plugin/
  Plugin.java                onEnable: loads config, registers commands
  command/Ping.java          /ping
  command/ReloadConfig.java  /reloadconfig
  config/PluginConfig.java   typed reads plus MiniMessage
```

`Plugin` is the only class that extends `JavaPlugin`. Commands are registered in code with `registerCommand`, which is only valid inside `onEnable`. `plugin.yml` carries the manifest and permissions.

```java
registerCommand("ping", "Replies with pong.", new Ping(this));
```

There is also an overload that takes aliases: `registerCommand(label, description, aliases, command)`.

## Add a command

Create a class that implements `BasicCommand`, then register it from `onEnable`.

```java
package razbary.plugin.plugin.command;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.command.CommandSender;

public final class Hello implements BasicCommand {

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        source.getSender().sendPlainMessage("Hello.");
    }

    @Override
    public boolean canUse(CommandSender sender) {
        return true;
    }
}
```

```java
registerCommand("hello", "Says hello.", new Hello());
```

`canUse` returning `true` means every sender can run it. To gate a command, implement `permission()` instead and declare that node in `plugin.yml`. `ReloadConfig` does this. Its node is `plugin.getName().toLowerCase() + ".reload"`, which matches `${pluginPermission}.reload` in `plugin.yml`. Operators can run it because that node defaults to `op`. Grant the same node to a non-op and they can reload too.

Override `suggest` on `BasicCommand` when a command should tab-complete.

## Add config

Put a key in `src/main/resources/config.yml`:

```yaml
greeting: "<gray>Hello</gray>"
```

Read it through `PluginConfig`. `getMessage` parses MiniMessage. The second argument is the fallback when the key is missing:

```java
source.getSender().sendMessage(
    plugin.config().getMessage("greeting", "<gray>Hello</gray>")
);
```

The same class exposes `getString`, `getInt`, `getBoolean`, `getDouble`, and `getStringList`, each with an overload that takes a default. `reload()` re-reads the server’s config file. That is what `/reloadconfig` calls.

Color and click text use MiniMessage. The default `ping-message` is a working example of color, hover, and a click that runs a command.

## Sample behavior

| Command | Who can run it | What it does |
| --- | --- | --- |
| `/ping` | Everyone | Sends `ping-message` from config. Default: `<green>Pong</green>` plus a click that runs `/ping`. |
| `/reloadconfig` | Operators, and anyone with `${pluginName}.reload` (`plugin.reload` while the plugin is still named Plugin) | Reloads `config.yml` and replies `Config reloaded.` |

## Further reading

- [Paper project setup](https://docs.papermc.io/paper/dev/project-setup/) covers the Gradle dependency and the Java 25 toolchain.
- [plugin.yml](https://docs.papermc.io/paper/dev/plugin-yml/) documents the manifest fields this template fills in.
- [Basic commands](https://docs.papermc.io/paper/dev/command-api/misc/basic-command/) documents `registerCommand` and `BasicCommand`.
- [MiniMessage format](https://docs.advntr.dev/minimessage/format.html) is the syntax used in `config.yml`.

## Use

This project has no license and you are welcome to do whatever you want with it. #opensourcetheworld :)
