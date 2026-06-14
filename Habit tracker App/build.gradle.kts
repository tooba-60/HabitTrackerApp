// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.kotlin.compose) apply false
  alias(libs.plugins.google.devtools.ksp) apply false
  alias(libs.plugins.roborazzi) apply false
  alias(libs.plugins.secrets) apply false
}

tasks.register<Zip>("zipProject") {
  archiveFileName.set("HabitTracker_Android_Project.zip")
  destinationDirectory.set(layout.projectDirectory)
  from(layout.projectDirectory) {
    exclude(".gradle")
    exclude("**/build")
    exclude("local.properties")
    exclude("**/.git")
    exclude(".github")
    exclude("HabitTracker_Android_Project.zip")
  }
}

