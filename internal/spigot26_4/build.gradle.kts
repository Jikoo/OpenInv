import com.github.jikoo.openinv.SpigotDependencyExtension
import com.github.jikoo.openinv.SpigotSetup

plugins {
  alias(libs.plugins.shadow)
}

repositories {
  maven("https://repo.papermc.io/repository/maven-public/")
}

java {
  toolchain.languageVersion = JavaLanguageVersion.of(25)
}

apply<SpigotSetup>()

dependencies {
  val spigotVersion = "26.4.1-R0.1-SNAPSHOT"
  extensions.getByType(SpigotDependencyExtension::class.java).version = spigotVersion
  val spigotApi = libs.spigotapi.get()
  compileOnly("${spigotApi.group}:${spigotApi.name}:$spigotVersion")
  compileOnly("com.mojang:logging:1.7.12")
  compileOnly("com.mojang:brigadier:1.3.11")
  compileOnly("com.mojang:datafixerupper:11.0.22")
  compileOnly("com.mojang:authlib:13.0.85")

  compileOnly(project(":openinvapi"))
  compileOnly(project(":openinvcommon"))
}
