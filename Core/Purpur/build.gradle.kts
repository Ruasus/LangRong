plugins {
  id("com.gradleup.shadow")
}

dependencies {
  compileOnly(libs.purpur.api)
  implementation(project(":CorePaper"))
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
    dependsOn(":CorePaper:shadowJar", ":CoreBukkit:shadowJar")
    mergeServiceFiles()
  }
}