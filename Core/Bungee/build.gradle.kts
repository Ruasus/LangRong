plugins {
  id("com.gradleup.shadow")
}

dependencies {
  annotationProcessor(libs.auto.service)
  compileOnly(libs.auto.service)
  compileOnly(libs.bungee.api)
  compileOnly(libs.skinsrestorer.api)
  implementation(libs.adventure.minimessage)
  implementation(project(":CoreCommon"))
  "bridge"(libs.adventure.platform.bungeecord)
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