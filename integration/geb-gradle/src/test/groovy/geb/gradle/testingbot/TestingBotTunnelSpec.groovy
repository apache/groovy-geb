/*
 *  Licensed to the Apache Software Foundation (ASF) under one
 *  or more contributor license agreements.  See the NOTICE file
 *  distributed with this work for additional information
 *  regarding copyright ownership.  The ASF licenses this file
 *  to you under the Apache License, Version 2.0 (the
 *  "License"); you may not use this file except in compliance
 *  with the License.  You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing,
 *  software distributed under the License is distributed on an
 *  "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 *  KIND, either express or implied.  See the License for the
 *  specific language governing permissions and limitations
 *  under the License.
 */
package geb.gradle.testingbot

import org.gradle.api.Project
import org.gradle.testfixtures.ProjectBuilder
import spock.lang.Specification

class TestingBotTunnelSpec extends Specification {

    Project project = ProjectBuilder.builder().build()

    TestingBotExtension extension

    def setup() {
        project.pluginManager.apply(TestingBotPlugin)
        extension = project.extensions.getByType(TestingBotExtension)
        extension.account {
            it.key.set("test-key")
            it.secret.set("test-secret")
        }
        extension.tunnel {
            it.javaExecutable.set("java")
        }
    }

    def "tunnel jar is started with the account credentials and a generated tunnel identifier"() {
        when:
        def commandLine = extension.tunnel.assembleCommandLine()*.toString()

        then:
        commandLine[0..4] == ["java", "-jar", jarPath(), "test-key", "test-secret"]
        commandLine[5] == "--tunnel-identifier"
        UUID.fromString(commandLine[6])
        commandLine.size() == 7
    }

    def "configured tunnel options are passed on the command line"() {
        given:
        extension.tunnel {
            it.identifier.set("my-tunnel")
            it.shared.set(true)
            it.sePort.set("4446")
            it.proxy.set("proxy.example.com:8080")
            it.proxyUserPwd.set("user:secret")
            it.noCache.set(true)
            it.noBump.set(true)
            it.logFile.set("/tmp/testingbot-tunnel.log")
            it.additionalOptions.set(["--dns", "8.8.8.8"])
        }

        expect:
        extension.tunnel.assembleCommandLine()*.toString() == [
            "java", "-jar", jarPath(), "test-key", "test-secret",
            "--tunnel-identifier", "my-tunnel",
            "--shared",
            "--se-port", "4446",
            "--proxy", "proxy.example.com:8080",
            "--proxy-userpwd", "user:secret",
            "--nocache",
            "--nobump",
            "--logfile", "/tmp/testingbot-tunnel.log",
            "--dns", "8.8.8.8"
        ]
    }

    def "tunnel identifier is not passed when it is set to an empty string"() {
        given:
        extension.tunnel {
            it.identifier.set("")
        }

        expect:
        extension.tunnel.assembleCommandLine()*.toString() == ["java", "-jar", jarPath(), "test-key", "test-secret"]
    }

    private String jarPath() {
        new File(project.layout.buildDirectory.asFile.get(), "testingbot/testingbot-tunnel.jar").absolutePath
    }
}
