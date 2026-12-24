plugins {
  id("com.gradleup.shadow")
}

dependencies {
  annotationProcessor(libs.auto.service)
  compileOnly(libs.auto.service.annotations)
  compileOnly(libs.paper.api)
  compileOnly(libs.log4j.api)
  compileOnly(project(":CoreCommon"))
  compileOnly(project(":CoreBukkit"))
  compileOnly(project(":CorePaper"))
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
  }
}
