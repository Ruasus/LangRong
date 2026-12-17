dependencies {
  api(libs.redis)
  api(libs.adventure.minimessage)
  api(project(":CoreAPI"))
  compileOnly(libs.luckperms.api)
  compileOnly(libs.gson)
  compileOnly(libs.log4j.api)
  compileOnly(libs.slf4j.api)
  implementation(libs.hikari)
  implementation(libs.mariadb)
  implementation(libs.mysql)
  implementation(libs.postgresql)
  implementation(libs.snakeyaml)
}