rootProject.name = "LangRong"

fun sex(dir: File) {
  dir.listFiles {
    file -> file.isDirectory && !file.name.startsWith(".")
  }?.forEach {
    child ->
    if (File(child, "build.gradle.kts").exists()) {
      val name = dir.name + child.name
      include(name)
      project(":$name").projectDir = child
    } else
      sex(child)
  }
}

sex(rootDir)