plugins {
  id("com.gradleup.shadow")
}

dependencies {
  annotationProcessor(libs.auto.service)
  api(project(":CoreCommon"))
  compileOnly(libs.auto.service.annotations)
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