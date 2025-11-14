import org.gradle.api.Project
import org.gradle.kotlin.dsl.repositories

fun Project.repositoriesWithDefaults() {
    repositories {
        mavenCentral()
    }
}
