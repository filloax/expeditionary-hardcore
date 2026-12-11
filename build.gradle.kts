val modVersion = property("modVersion") as String

plugins {
    alias(libs.plugins.ideaext)
}

tasks.register("modVersion") {
    println("VERSION=$modVersion")
}
