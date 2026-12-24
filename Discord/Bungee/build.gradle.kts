plugins {
  id("com.gradleup.shadow")
}

dependencies {
  annotationProcessor(libs.auto.service)
  compileOnly(libs.auto.service.annotations)
  compileOnly(libs.bungee.api)
  compileOnly(project(":CoreCommon"))
  compileOnly(project(":CoreBungee"))
  implementation(project(":DiscordCommon"))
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
