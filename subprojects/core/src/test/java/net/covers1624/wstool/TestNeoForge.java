package net.covers1624.wstool;

import net.covers1624.wstool.test.CoreTestBase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;

import java.io.IOException;

/**
 * Created by covers1624 on 5/22/25.
 */
// These golden tests output platform specific paths and libraries
// it's impractical at the moment to generalize their outputs for all platforms
// or store golden outputs for their respective platforms.
@EnabledOnOs (OS.LINUX)
public class TestNeoForge extends CoreTestBase {

    @Test
    public void testNF_1_21_1_ng() throws IOException {
        try (var test = newTestInstance("nf_1_21_1_ng")) {
            test.cloneRepo(
                    "CodeChicken/CodeChickenLib", "https://github.com/TheCBProject/CodeChickenLib", "master", "d6667cb693b2b28fb784a2d42987917b06f5114e"
            );
            test.emitWorkspaceFile("""
                    frameworks:
                      - type: 'neoforge:1.21'
                        path: "NeoForge"
                        url: "https://github.com/neoforged/NeoForge.git"
                        branch: "1.21.x"
                        commit: "f7a5bc85bff4ba5d5a2fd5e521eaa375d52dbadf"
                    
                    modules:
                      - "CodeChicken/**"
                    
                    workspace:
                      type: "intellij"
                      runs:
                      - name: Client
                        run_dir: ./run
                        config:
                          type: 'client'
                      - name: Client Login
                        run_dir: "./run"
                        config:
                          type: 'client'
                          dev_login: 'default'
                      - name: Server
                        run_dir: "./run"
                        config:
                          type: 'server'
                      - name: Data
                        run_dir: "./run"
                        config:
                          type: 'data'
                    """);
            test.run();
        }
    }

    @Test
    public void testNF_1_21_1_buildSrc() throws IOException {
        try (var test = newTestInstance("nf_1_21_1_buildSrc")) {
            test.cloneRepo(
                    "CodeChicken/CodeChickenLib", "https://github.com/TheCBProject/CodeChickenLib", "master", "d6667cb693b2b28fb784a2d42987917b06f5114e"
            );
            test.gradleProject("WithAnnotationProcessorDeps", "WithCompileOnlyDeps", e -> e
                    .rootProject()
                    .withFile("gradle/wrapper/gradle-wrapper.properties", """
                            distributionBase=GRADLE_USER_HOME
                            distributionPath=wrapper/dists
                            distributionUrl=https\\://services.gradle.org/distributions/gradle-9.6.1-bin.zip
                            zipStoreBase=GRADLE_USER_HOME
                            zipStorePath=wrapper/dists
                            """)
                    .withBuildGradle("""
                            plugins {
                                id 'java'
                            }
                            
                            repositories {
                                mavenCentral()
                            }
                            
                            dependencies {
                                annotationProcessor 'net.sf.trove4j:core:3.1.0'
                            }
                            """)
            );
            test.emitWorkspaceFile("""
                    frameworks:
                      - type: 'neoforge:1.21'
                        path: "NeoForge"
                        url: "https://github.com/neoforged/NeoForge.git"
                        branch: "1.21.x"
                        commit: "a9a8f46c05f70bdf85f5ba587af83d2b507de449"
                    
                    modules:
                      - "CodeChicken/**"
                      - "WithAnnotationProcessorDeps"
                    
                    workspace:
                      type: "intellij"
                      compilerHeapMemory: 2048
                      runs:
                      - name: Client
                        run_dir: ./run
                        config:
                          type: 'client'
                      - name: Server
                        run_dir: "./run"
                        config:
                          type: 'server'
                      - name: Data
                        run_dir: "./run"
                        config:
                          type: 'data'
                    """);
            test.run();
        }
    }

    @Test
    public void testNF_1_21_4() throws IOException {
        try (var test = newTestInstance("nf_1_21_4")) {
            test.cloneRepo(
                    "CodeChicken/CodeChickenLib", "https://github.com/TheCBProject/CodeChickenLib", "master", "d6667cb693b2b28fb784a2d42987917b06f5114e"
            );
            test.emitWorkspaceFile("""
                    frameworks:
                      - type: 'neoforge:1.21.4'
                        path: "NeoForge"
                        url: "https://github.com/neoforged/NeoForge.git"
                        branch: "1.21.x"
                        commit: "28b7490e5863f57281f778e40654c710a5306151"
                    
                    modules:
                      - "CodeChicken/**"
                    
                    workspace:
                      type: "intellij"
                      runs:
                      - name: Client
                        run_dir: ./run
                        config:
                          type: 'client'
                      - name: Server
                        run_dir: "./run"
                        config:
                          type: 'server'
                      - name: Data
                        run_dir: "./run"
                        config:
                          type: 'client_data'
                    """);
            test.run();
        }
    }

    @Test
    public void testNF_1_21_5() throws IOException {
        try (var test = newTestInstance("nf_1_21_5")) {
            test.cloneRepo(
                    "CodeChicken/CodeChickenLib", "https://github.com/TheCBProject/CodeChickenLib", "master", "d6667cb693b2b28fb784a2d42987917b06f5114e"
            );
            test.emitWorkspaceFile("""
                    frameworks:
                      - type: 'neoforge:1.21.4'
                        path: "NeoForge"
                        url: "https://github.com/neoforged/NeoForge.git"
                        branch: "1.21.x"
                        commit: "ab770be1626b9832db2a4119e22cecede38bfefd"
                    
                    modules:
                      - "CodeChicken/**"
                    
                    workspace:
                      type: "intellij"
                      runs:
                      - name: Client
                        run_dir: ./run
                        config:
                          type: 'client'
                      - name: Server
                        run_dir: "./run"
                        config:
                          type: 'server'
                      - name: Data
                        run_dir: "./run"
                        config:
                          type: 'client_data'
                    """);
            test.run();
        }
    }

    @Test
    public void testNF_1_21_11() throws IOException {
        try (var test = newTestInstance("nf_1_21_11")) {
            test.cloneRepo(
                    "CodeChicken/CodeChickenLib", "https://github.com/TheCBProject/CodeChickenLib", "master", "d6667cb693b2b28fb784a2d42987917b06f5114e"
            );
            test.gradleProject("IsAGameLibrary", "IsAGameLibrary", e -> e
                    .rootProject()
                    .withFile("gradle/wrapper/gradle-wrapper.properties", """
                            distributionBase=GRADLE_USER_HOME
                            distributionPath=wrapper/dists
                            distributionUrl=https\\://services.gradle.org/distributions/gradle-9.6.1-bin.zip
                            zipStoreBase=GRADLE_USER_HOME
                            zipStorePath=wrapper/dists
                            """)
                    .withFile("src/main/resources/META-INF/MANIFEST.MF", """
                            FMLModType: GAMELIBRARY
                            Automatic-Module-name: testgamelibrary
                            """
                    )
                    .withSettingsGradle("""
                            pluginManagement {
                                repositories {
                                    gradlePluginPortal()
                                    maven { url 'https://maven.neoforged.net/releases' }
                                }
                            }
                            
                            plugins {
                                id 'org.gradle.toolchains.foojay-resolver-convention' version '0.7.0'
                            }
                            """
                    )
                    .withBuildGradle("""
                            plugins {
                                id 'eclipse'
                                id 'idea'
                                id 'maven-publish'
                                id 'net.neoforged.moddev' version '2.0.76'
                            }
                            
                            sourceSets {
                                data
                            }
                            
                            neoForge {
                                version '21.1.72'
                            
                                addModdingDependenciesTo(sourceSets.data)
                            
                                mods {
                                    main {
                                        sourceSet sourceSets.main
                                    }
                                }
                            }
                            """
                    )
            );
            test.emitWorkspaceFile("""
                    frameworks:
                      - type: 'neoforge:1.21.10'
                        path: "NeoForge"
                        url: "https://github.com/neoforged/NeoForge.git"
                        branch: "1.21.x"
                        commit: "0753a6a7dd9ed0bafc5441142206f33618f031b3"
                    
                    modules:
                      - "CodeChicken/**"
                      - "IsAGameLibrary"
                    
                    workspace:
                      type: "intellij"
                      linkingMode: 'force_broken_symlinks'
                      runs:
                      - name: Client
                        run_dir: ./run
                        config:
                          type: 'client'
                      - name: Server
                        run_dir: "./run"
                        config:
                          type: 'server'
                      - name: Data
                        run_dir: "./run"
                        args:
                          - '$root/CodeChicken/CodeChickenLib'
                        vm_args:
                          - '$root/CodeChicken/CodeChickenLib'
                        sys_props:
                          test.sysprop: '$root/CodeChicken/CodeChickenLib'
                        env:
                          TEST_ENV: '$root/CodeChicken/CodeChickenLib'
                        config:
                          type: 'client_data'
                    """);
            test.run();
        }
    }
}
