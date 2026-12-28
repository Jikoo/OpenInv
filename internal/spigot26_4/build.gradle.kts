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

tasks.withType<JavaCompile>().configureEach {
  options.release = 21
}

// The code is shared with adapters for older versions, so we target Java 21, but Mojang's libraries require Java 25.
configurations.matching { it.isCanBeResolved && it.name.endsWith("Classpath") }.all {
  attributes {
    attribute(TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE, 25)
  }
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
