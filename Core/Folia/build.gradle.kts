plugins {
  id("com.gradleup.shadow")
}

dependencies {
  compileOnly(libs.folia.api)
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