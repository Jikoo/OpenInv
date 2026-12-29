repositories {
  maven("https://hub.spigotmc.org/nexus/content/groups/public/")
}

dependencies {
  compileOnly(libs.spigotapi)
}

java {
  toolchain.languageVersion = JavaLanguageVersion.of(25)
}

dependencies {
  implementation(project(":openinvapi"))
  compileOnly(libs.slf4j.api)
}
