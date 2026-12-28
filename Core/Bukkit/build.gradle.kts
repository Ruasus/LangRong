plugins {
  id("com.gradleup.shadow")
}

dependencies {
  annotationProcessor(libs.auto.service)
  api(project(":CoreCommon"))
  compileOnly(libs.auto.service)
  compileOnly(libs.bukkit.api)
  compileOnly(libs.placeholderapi)
  "bridge"(libs.adventure.platform.bukkit)
}

tasks {
  build {
    dependsOn(shadowJar)
  }

  jar {
    enabled = false
  }

  shadowJar {
    archiveClassifier.set("")
    mergeServiceFiles()
  }
}