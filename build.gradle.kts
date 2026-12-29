import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    id("application")
    id("com.gradleup.shadow").version("9.6.1")
    id("com.refinedmods.refinedarchitect.root")
}

application {
    mainClass.set("com.refinedmods.refinedsites.RefinedSites")
}

group = "com.refinedmods"
base {
    archivesName.set("refinedsites")
}

dependencies {
    compileOnly("org.projectlombok:lombok:1.18.48")
    implementation("com.google.code.gson:gson:2.15.0")
    annotationProcessor("org.projectlombok:lombok:1.18.48")
    implementation("org.thymeleaf:thymeleaf:3.1.8.RELEASE")
    implementation("nz.net.ultraq.thymeleaf:thymeleaf-layout-dialect:4.0.1")
    implementation("org.asciidoctor:asciidoctorj:3.1.0")
    implementation("com.github.slugify:slugify:4.0.1")
    implementation("com.vdurmont:semver4j:3.1.0")
    implementation("org.slf4j:slf4j-api:2.0.20")
    implementation("org.slf4j:slf4j-simple:2.0.20")
    implementation("org.kohsuke:github-api:1.331")
    implementation("org.commonmark:commonmark:0.33.0")
    implementation("com.github.dfabulich:sitemapgen4j:1.1.2")
    implementation("com.rometools:rome:2.2.0")
    implementation("org.apache.commons:commons-text:1.15.0")
}

// https://github.com/ultraq/thymeleaf-layout-dialect/issues/220#issuecomment-944874151
tasks {
    named<ShadowJar>("shadowJar") {
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
        mergeGroovyExtensionModules()
    }
}
