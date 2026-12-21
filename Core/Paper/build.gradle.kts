plugins {
  id("com.gradleup.shadow")
}

dependencies {
  api(project(":CoreBukkit"))
  compileOnly(libs.paper.api)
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