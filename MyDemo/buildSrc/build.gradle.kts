plugins {
    `java-gradle-plugin`
}

gradlePlugin {
    plugins {
        create("dependencyReport") {
            id = "com.example.dependencyreport"
            implementationClass = "com.example.mydemo.build.DependencyReportPlugin"
            displayName = "Dependency Report Plugin"
            description = "Generates dependency graph summary after builds."
        }
    }
}
