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
  api(project(":CoreCommon"))
  bridge(libs.adventure.platform.bukkit)
  compileOnly(libs.auto.service)
  compileOnly(libs.bukkit.api)
  compileOnly(libs.placeholderapi)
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