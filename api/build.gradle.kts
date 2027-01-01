import com.vanniktech.maven.publish.JavaLibrary
import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.SourcesJar

plugins {
    alias(libs.plugins.maven.publish)
}

tasks.withType<Javadoc>().configureEach {
    options.encoding = "UTF-8"
}

// Maven Central. The credentials and the signing key come from the environment of the release workflow.
mavenPublishing {
    configure(JavaLibrary(javadocJar = JavadocJar.Javadoc(), sourcesJar = SourcesJar.Sources()))
    coordinates(project.group.toString(), "api", project.version.toString())
    publishToMavenCentral()
    // Signed when a key is given: always in the release workflow, never needed for a local build
    if (providers.gradleProperty("signingInMemoryKey").isPresent) {
        signAllPublications()
    }

    pom {
        name.set("MoreChickens API")
        description.set("API of MoreChickens, a Paper plugin that adds chickens that lay resources")
        inceptionYear.set("2026")
        url.set("https://github.com/Traqueur-dev/MoreChickens")
        licenses {
            license {
                name.set("MIT License")
                url.set("https://opensource.org/licenses/MIT")
                distribution.set("repo")
            }
        }
        developers {
            developer {
                id.set("traqueur")
                name.set("Traqueur")
                url.set("https://github.com/Traqueur-dev")
            }
        }
        scm {
            connection.set("scm:git:git://github.com/Traqueur-dev/MoreChickens.git")
            developerConnection.set("scm:git:ssh://git@github.com/Traqueur-dev/MoreChickens.git")
            url.set("https://github.com/Traqueur-dev/MoreChickens")
        }
        issueManagement {
            system.set("GitHub")
            url.set("https://github.com/Traqueur-dev/MoreChickens/issues")
        }
    }
}
