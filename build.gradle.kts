import net.neoforged.nfrtgradle.CreateMinecraftArtifacts
import net.neoforged.nfrtgradle.DownloadAssets
import org.gradle.jvm.tasks.Jar

plugins {
    id("com.refinedmods.refinedarchitect.root")
    id("com.refinedmods.refinedarchitect.neoforge")
    id("me.modmuss50.mod-publish-plugin") version "2.1.1"
}

repositories {
    maven {
        name = "Refined Storage"
        url = uri("https://maven.creeperhost.net")
        content {
            includeGroup("com.refinedmods.refinedstorage")
        }
    }
    maven {
        url = uri("https://modmaven.dev/")
        content {
            includeGroup("dev.technici4n")
        }
    }
    maven {
        url = uri("https://maven.blamejared.com/")
    }
    maven {
        name = "EMI"
        url = uri("https://maven.terraformersmc.com/")
    }
    maven {
        url = uri("https://maven.theillusivec4.top/")
        content {
            includeGroup("top.theillusivec4.curios")
        }
    }
    maven {
        name = "GeckoLib"
        url = uri("https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/")
        content {
            includeGroup("software.bernie.geckolib")
        }
    }
    maven {
        name = "TerraBlender"
        url = uri("https://maven.minecraftforge.net")
    }
    exclusiveContent {
        forRepository {
            maven {
                url = uri("https://cursemaven.com")
            }
        }
        filter {
            includeGroup("curse.maven")
        }
    }
}

val modVersion: String by project

refinedarchitect {
    modId = "refinedtypes"
    version = modVersion
    neoForge()
    dataGeneration(project(":"))
}

// Refined Architect 1.7.1 pins 26.1.2.78. IF Souls needs 26.1.2.126 in development runs.
val neoForgeVersion: String by project
val neoForgeModule = "net.neoforged:neoforge:$neoForgeVersion"
configurations.configureEach {
    resolutionStrategy.force(neoForgeModule)
}
tasks.withType<CreateMinecraftArtifacts>().configureEach {
    neoForgeArtifact.set("$neoForgeModule:userdev")
}
tasks.withType<DownloadAssets>().configureEach {
    neoForgeArtifact.set("$neoForgeModule:userdev")
}

group = "com.ultramega.refinedtypes"

base {
    archivesName.set("refined-types")
}

sourceSets {
    main {
        resources {
            srcDir("src/generated/resources")
            exclude(".cache/")
        }
    }
}

val refinedstorageVersion: String by project
val arsNouveauVersion: String by project
val industrialForegoingVersion: String by project
val industrialForegoingSoulsVersion: String by project
val titaniumVersion: String by project
val thaumaturgeVersion: String by project
val lithostitchedVersion: String by project
val curiosVersion: String by project
val refinedstorageJeiIntegrationVersion: String by project
val refinedstorageEmiIntegrationVersion: String by project
val minecraftVersion: String by project
val jeiVersion: String by project
val emiVersion: String by project

dependencies {
    api("com.refinedmods.refinedstorage:refinedstorage-neoforge:${refinedstorageVersion}")

//    implementation("com.hollingsworth.ars_nouveau:ars_nouveau-${minecraftVersion}:${arsNouveauVersion}")
    implementation("com.buuz135:industrialforegoing:${industrialForegoingVersion}") { isTransitive = false }
    implementation("curse.maven:industrial-foregoing-souls-904394:${industrialForegoingSoulsVersion}")
    implementation("curse.maven:titanium-287342:${titaniumVersion}")
    implementation("curse.maven:thaumaturge-1628024:${thaumaturgeVersion}")
    implementation("curse.maven:lithostitched-936015:${lithostitchedVersion}")
    implementation("curse.maven:curios-309927:${curiosVersion}")

    runtimeOnly("com.refinedmods.refinedstorage:refinedstorage-jei-integration-neoforge:${refinedstorageJeiIntegrationVersion}")
    // runtimeOnly("com.refinedmods.refinedstorage:refinedstorage-emi-integration-neoforge:${refinedstorageEmiIntegrationVersion}")

    runtimeOnly("mezz.jei:jei-${minecraftVersion}-neoforge:${jeiVersion}")
    compileOnlyApi("mezz.jei:jei-${minecraftVersion}-common-api:${jeiVersion}")
    testCompileOnly("mezz.jei:jei-${minecraftVersion}-common:${jeiVersion}")
    compileOnlyApi("mezz.jei:jei-${minecraftVersion}-neoforge-api:${jeiVersion}")
    // runtimeOnly("dev.emi:emi-neoforge:${emiVersion}")
//    compileOnlyApi("dev.emi:emi-neoforge:${emiVersion}")
}

val currentChangelog: String by project

publishMods {
    changelog = currentChangelog
    type = STABLE
    modLoaders.add("neoforge")
    file.set(tasks.named<Jar>("jar").flatMap { it.archiveFile })

    curseforge {
        accessToken = providers.environmentVariable("CURSEFORGE_TOKEN")
        projectId = "1327983"
        minecraftVersions.add(minecraftVersion)
        changelogType = "html"
        displayName = file.map { it.asFile.name }
        client = true
        server = true
        requires("refined-storage")
        optional("industrial-foregoing-souls")
    }

    modrinth {
        accessToken = providers.environmentVariable("MODRINTH_TOKEN")
        projectId = "WvQIise1"
        minecraftVersions.add(minecraftVersion)
        requires("refined-storage")
        optional("industrial-foregoing-souls")
    }
}

