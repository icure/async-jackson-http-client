import com.github.jk1.license.render.CsvReportRenderer
import com.github.jk1.license.render.ReportRenderer

/*
 *    Copyright 2020 Taktik SA
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 *
 */

val kotlinVersion = "1.9.25"
val kotlinCoroutinesVersion = "1.8.1"
val jacksonVersion = "2.19.1"
val reactorNettyVersion = "1.2.7"
val nettyVersion = "4.1.122.Final"
val kotestVersion = "5.9.1"

plugins {
	kotlin("jvm") version "1.8.10"
	`maven-publish`
	id("com.github.jk1.dependency-license-report") version "2.0"
}

licenseReport {
	renderers = arrayOf<ReportRenderer>(CsvReportRenderer())
}

buildscript {
	repositories {
		mavenCentral()
		maven { url = uri("https://europe-west1-maven.pkg.dev/taktik-icure/maven-icure") }
		maven { url = uri("https://europe-west1-maven.pkg.dev/taktik-icure/maven-icure-public") }
	}
}

group = "io.icure"
// Computed from git by the publish workflow and passed with -PgitVersion=...
version = providers.gradleProperty("gitVersion").orNull ?: "0.0.1-SNAPSHOT"

tasks.jar {
	manifest { attributes("Implementation-Version" to project.version) }
}

repositories {
	mavenLocal()
	mavenCentral()
	maven { url = uri("https://europe-west1-maven.pkg.dev/taktik-icure/maven-icure") }
	maven { url = uri("https://europe-west1-maven.pkg.dev/taktik-icure/maven-icure-public") }
}

dependencies {
	implementation(group = "org.jetbrains.kotlin", name = "kotlin-stdlib", version = kotlinVersion)
	implementation(group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-core", version = kotlinCoroutinesVersion)
	implementation(group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-reactor", version = kotlinCoroutinesVersion)
	implementation(group = "io.projectreactor.netty", name = "reactor-netty", version = reactorNettyVersion)
	implementation(group = "com.fasterxml.jackson.core", name = "jackson-databind", version = jacksonVersion)
	implementation(group = "org.apache.httpcomponents", name = "httpclient", version = "4.5.14")

	testImplementation(group = "io.kotest", name = "kotest-runner-junit5", version = kotestVersion)
	testImplementation(group = "io.kotest", name = "kotest-assertions-core", version = kotestVersion)
	testImplementation(group = "com.fasterxml.jackson.module", name = "jackson-module-kotlin", version = jacksonVersion)
	testImplementation(group = "com.fasterxml.jackson.datatype", name = "jackson-datatype-jsr310", version = jacksonVersion)
}

tasks.withType<Test> {
	useJUnitPlatform()
}

java {
	sourceCompatibility = JavaVersion.VERSION_17
	targetCompatibility = JavaVersion.VERSION_17
	withSourcesJar()
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
	kotlinOptions {
		freeCompilerArgs = listOf("-Xjsr305=strict")
		jvmTarget = "17"
	}
}

publishing {
	publications {
		create<MavenPublication>("maven") {
			from(components["java"])
		}
	}
	repositories {
		// iCure's public Maven repository in Google Artifact Registry.
		maven {
			name = "ArtifactRegistry"
			url = uri(
				providers.gradleProperty("garMavenRepository").orNull
					?: "https://europe-west1-maven.pkg.dev/taktik-icure/maven-icure-public"
			)
			// Artifact Registry's password authentication: a service-account key, base64-encoded.
			// The publish workflow derives it from the GCP_SA_KEY secret.
			credentials {
				username = "_json_key_base64"
				password = providers.environmentVariable("GAR_SA_KEY_BASE64").orNull
			}
			authentication {
				create<BasicAuthentication>("basic")
			}
		}
	}
}
