plugins {
  id("com.gradleup.shadow")
}

dependencies {
  annotationProcessor(libs.auto.service)
  compileOnly(libs.auto.service.annotations)
  compileOnly(libs.bungee.api)
  compileOnly(libs.skinsrestorer.api)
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