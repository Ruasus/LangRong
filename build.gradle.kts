plugins {
  id("com.gradleup.shadow") version "9.6.1" apply false
}

val apiVersion by extra("26.4")

val pluginVersions = mapOf(
  "Auth" to "1.0.0",
  "Core" to "1.0.0",
  "Custom" to "1.0.0",
  "Discord" to "1.0.0",
  "Hub" to "1.0.0",
  "Shield" to "1.0.0",
  "Vanish" to "1.0.0"
)

val relocateMap = mapOf(
  "jedis" to "redis.clients.jedis",
  "hikari" to "com.zaxxer.hikari",
  "snakeyaml" to "org.yaml.snakeyaml",
  "mariadb" to "org.mariadb.jdbc",
  "mysql" to "com.mysql.cj",
  "postgresql" to "org.postgresql",
  "h2" to "org.h2",
  "sqlite" to "org.sqlite"
)

val mavenRepos = listOf(
  "oss.sonatype.org/content/repositories/snapshots" to null,
  "repo.codemc.org/repository/maven-public" to null,
  "hub.spigotmc.org/nexus/content/repositories/snapshots" to null,
  "repo.papermc.io/repository/maven-public" to null,
  "repo.purpurmc.org/snapshots" to null,
  "repo.extendedclip.com/content/repositories/placeholderapi" to "me.clip"
)

allprojects {
  repositories {
    mavenCentral()
    mavenRepos.forEach {
      repo -> maven("https://${repo.first}") {
        repo.second?.let {
          group -> content {
            includeGroup(group)
          }
        }
      }
    }
  }
}

subprojects {
  apply(plugin = "java-library")

  val bridge by configurations.creating
  configurations.named("compileOnly") {
    extendsFrom(bridge)
  }
  configurations.named("runtimeClasspath") {
    extendsFrom(bridge)
  }

  val pluginName = "LR" + projectDir.parentFile.name
  val module = projectDir.name
  val platform = when (module) {
    "BungeeCord" -> "Bungee"
    else -> module
  }
  val main = "me.ruasus.lrcore.${platform.lowercase()}.external.plugin.bootstrap.${platform}Bootstrap"

  group = "ruasus.langrong"
  version = pluginVersions[projectDir.parentFile.name] ?: error("Missing version for plugin: ${projectDir.parentFile.name}")

  extensions.configure<BasePluginExtension> {
    archivesName.set("$pluginName-$module")
  }

  tasks.withType<JavaCompile>().configureEach {
    options.release.set(25)
    options.compilerArgs.addAll(
      listOf("-Xlint:deprecation", "-Xlint:unchecked")
    )
    options.encoding = "UTF-8"
  }

  val metaFiles = listOf(
    "bungee.yml",
    "plugin.yml",
    "velocity-plugin.json"
  )

  val metaDir = layout.buildDirectory.dir("generated/meta")
  val resDir = layout.buildDirectory.dir("resources/main")

  val expandMeta = tasks.register<Copy>("expandMeta") {
    from(layout.projectDirectory.dir("src/main/resources")) {
      include(metaFiles)
    }
    into(metaDir)
    expand(
      "id" to pluginName.lowercase(),
      "main" to main,
      "name" to pluginName,
      "api_version" to apiVersion,
      "version" to project.version
    )
  }

  tasks.withType<AbstractArchiveTask>().configureEach {
    dependsOn(expandMeta)
    from(metaDir)
    eachFile {
      if (file.toPath().startsWith(resDir.get().asFile.toPath()) && name in metaFiles)
        exclude()
    }
  }

  plugins.withId("com.gradleup.shadow") {
    tasks.named<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>("shadowJar") {
      archiveClassifier.set("")
      relocateMap.forEach {
        (name, source) -> relocate(source, "me.ruasus.lrcore.relocate.$name")
      }
    }
  }
}
