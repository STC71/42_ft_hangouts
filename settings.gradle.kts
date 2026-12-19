// Repositorios donde Gradle busca plugins usados en los archivos de compilación.
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

// La resolución centralizada evita que cada módulo declare repositorios propios.
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

// Nombre del proyecto y módulos que Gradle incluye en la compilación.
rootProject.name = "ft_hangouts"
include(":app")
