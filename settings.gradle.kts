rootProject.name = "plugin"

gradle.extra.apply {
    set("pluginName", "Plugin")
    set("pluginVersion", "1.0.0")
    set("pluginGroup", "razbary.plugin")
    set("pluginMain", "razbary.plugin.plugin.Plugin")
    set("pluginApi", "26.3")
    set("pluginJava", 25)
    set("pluginAuthor", "Razbary")
    set("pluginDescription", "Template plugin created by Razbary. https://github.com/razbary/plugin-template")
}
