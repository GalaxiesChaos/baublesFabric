plugins {
	id("net.fabricmc.fabric-loom")
	`java-library`
	`maven-publish`
}

repositories {
	// Add repositories to retrieve artifacts from in here.
	// You should only use this when depending on other mods because
	// Loom adds the essential maven repositories to download Minecraft and libraries from automatically.
	// See https://docs.gradle.org/current/userguide/declaring_repositories.html
	// for more information about repositories.
}

loom {
	splitEnvironmentSourceSets()

	// Makes AbstractContainerScreen.leftPos/topPos accessible (used by BlaublesButton).
	accessWidenerPath = file("src/main/resources/blaubles.classtweaker")
}

// Development-only example addon in src/example. It sees both the common and the client code of the mod.
sourceSets {
	create("example") {
		val main = sourceSets.main.get()
		val client = sourceSets.getByName("client")
		compileClasspath += main.compileClasspath + main.output + client.compileClasspath + client.output
		runtimeClasspath += main.runtimeClasspath + main.output + client.runtimeClasspath + client.output
	}
}

loom {
	mods {
		register("blaubles") {
			sourceSet(sourceSets.main.get())
			sourceSet(sourceSets.getByName("client"))
		}
		register("blaubles_example") {
			sourceSet(sourceSets.getByName("example"))
		}
	}

	// Load the example addon (test rings) when running the game from the IDE. It is never part of the built jar.
	runs {
		named("client") { source(sourceSets.getByName("example")) }
		named("server") { source(sourceSets.getByName("example")) }
	}
}

fabricApi {
	configureDataGeneration {
		client = true
		modId = "blaubles"
	}
}

dependencies {
	// To change the versions see the gradle.properties file
	minecraft("com.mojang:minecraft:${providers.gradleProperty("minecraft_version").get()}")
	implementation("net.fabricmc:fabric-loader:${providers.gradleProperty("loader_version").get()}")

	// Fabric API. This is technically optional, but you probably want it anyway.
	implementation("net.fabricmc.fabric-api:fabric-api:${providers.gradleProperty("fabric_api_version").get()}")
}

// Fill in ${version} in fabric.mod.json, for the mod and the example addon.
listOf("processResources", "processExampleResources").forEach { taskName ->
	tasks.named<ProcessResources>(taskName) {
		val version = version
		inputs.property("version", version)

		filesMatching("fabric.mod.json") {
			expand("version" to version)
		}
	}
}

tasks.withType<JavaCompile>().configureEach {
	options.release = 25
}

java {
	// Loom will automatically attach sourcesJar to a RemapSourcesJar task and to the "build" task
	// if it is present.
	// If you remove this line, sources will not be generated.
	withSourcesJar()
	withJavadocJar()

	sourceCompatibility = JavaVersion.VERSION_25
	targetCompatibility = JavaVersion.VERSION_25
}

// Javadoc must not fail the build on minor doc-comment problems.
tasks.javadoc {
	(options as StandardJavadocDocletOptions).addStringOption("Xdoclint:none", "-quiet")
}

tasks.jar {
	val projectName = project.name
	inputs.property("projectName", projectName)

	from("LICENSE") {
		rename { "${it}_$projectName" }
	}
}

// configure the maven publication
publishing {
	publications {
		create<MavenPublication>("maven") {
			from(components["java"])
			pom {
				name.set("BlaublesFabric")
				description.set("An small library for adding trinkets etc to Minecraft(You should know this by now)")
				url.set("https://github.com/GalaxiesChaos/blaublesFabric")
				licenses {
					license {
						name.set("CC BY-NC-SA 3.0")
						url.set("https://creativecommons.org/licenses/by-nc-sa/3.0/")
					}
				}
				scm {
					url.set("https://github.com/GalaxiesChaos/blaublesFabric")
					connection.set("scm:git:https://github.com/GalaxiesChaos/blaublesFabric.git")
					developerConnection.set("scm:git:ssh://git@github.com/GalaxiesChaos/blaublesFabric.git")
				}
			}
		}
	}

	// See https://docs.gradle.org/current/userguide/publishing_maven.html for information on how to set up publishing.
	repositories {
		// Add repositories to publish to here.
		// Notice: This block does NOT have the same function as the block in the top level.
		// The repositories here will be used for publishing your artifact, not for
		// retrieving dependencies.
	}
}
