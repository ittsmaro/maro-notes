pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "MaroNotes"
include(":app")
include(":core:model")
include(":core:data")
include(":core:design")
include(":feature:folders")
include(":feature:editor")
include(":feature:trash")
include(":feature:settings")
include(":feature:notes")
include(":feature:search")
include(":core:common")
