rootProject.name = "openinvparent"

include(":openinvapi")
project(":openinvapi").projectDir = file("api")

if (!java.lang.Boolean.getBoolean("jitpack")) {
  val addons = listOf(
    "togglepersist"
  )
  for (addon in addons) {
    include(":addon$addon")
    val proj = project(":addon$addon")
    proj.projectDir = file("addon/$addon")
    proj.name = "openinv$addon"
  }

  include(":openinvcommon")
  project(":openinvcommon").projectDir = file("common")

  val internals = listOf(
    "paper26_4",
    "paper26_3",
    "paper26_2",
    "paper26_1",
    "paper1_21_11",
    "spigot26_4",
    "spigot26_3",
    "spigot26_2",
    "spigot26_1"
  )
  for (internal in internals) {
    include(":openinvadapter$internal")
    project(":openinvadapter$internal").projectDir = file("internal/$internal")
  }

  include(":resource-pack")

  include(":plugin")
  project(":plugin").name = "openinvplugin"
}
