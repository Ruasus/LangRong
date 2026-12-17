dependencies {
  api(project(":AuthAPI"))
  compileOnly(project(":CoreCommon"))
  implementation(libs.bcrypt)
}