plugins {
  id("com.gradleup.shadow")
}

val bridge by configurations.creating

configurations {
  compileOnly {
    extendsFrom(bridge)
  }
  runtimeClasspath {
    extendsFrom(bridge)
  }
}

dependencies {
  annotationProcessor(libs.auto.service)
  compileOnly(libs.auto.service)
  compileOnly(libs.bungee.api)
  compileOnly(libs.skinsrestorer.api)
  bridge(libs.adventure.platform.bungeecord)
  implementation(libs.adventure.minimessage)
  implementation(project(":CoreCommon"))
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