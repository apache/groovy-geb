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
package geb.driver

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import org.openqa.selenium.remote.RemoteWebDriver
import ratpack.test.embed.EmbeddedApp
import spock.lang.AutoCleanup
import spock.lang.Specification

import static ratpack.jackson.Jackson.fromJson
import static ratpack.jackson.Jackson.json

class TestingBotDriverFactorySpec extends Specification {

    @AutoCleanup
    EmbeddedApp mockWebDriverServer = EmbeddedApp.of {
        it.handlers {
            it.post("session") {
                it.render(
                        it.parse(fromJson(NewSessionCommand)).map { command ->
                            json(
                                    value: [
                                            sessionId: UUID.randomUUID(),
                                            capabilities: command.capabilities.firstMatch[0],
                                            status: 0
                                    ]
                            )
                        }
                )
            }
        }
    }

    TestingBotDriverFactory factory = new TestingBotDriverFactory(mockWebDriverServer.address.toString()[0..-2])

    def "key and secret are sent in the tb:options capability"() {
        when:
        def driver = factory.create("browserName=chrome\nplatformName=WIN11", "test-key", "test-secret") as RemoteWebDriver

        then:
        driver.capabilities.browserName == "chrome"
        driver.capabilities.getCapability("tb:options") == [key: "test-key", secret: "test-secret"]
    }

    def "tunnel identifier is sent in the tb:options capability"() {
        when:
        def driver = factory.create("browserName=firefox", "test-key", "test-secret", "my-tunnel") as RemoteWebDriver

        then:
        driver.capabilities.getCapability("tb:options") == [key: "test-key", secret: "test-secret", "tunnel-identifier": "my-tunnel"]
    }

    def "additional tb:options capabilities are merged with the credentials"() {
        when:
        def driver = factory.create("browserName=chrome", "test-key", "test-secret", ["tb:options.name": "Geb test"]) as RemoteWebDriver

        then:
        driver.capabilities.getCapability("tb:options") == [key: "test-key", secret: "test-secret", name: "Geb test"]
    }

    def "default hub url"() {
        expect:
        new TestingBotDriverFactory().assembleProviderUrl("key", "secret") == "https://hub.testingbot.com/wd/hub"
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class NewSessionCommand {
        Map<String, Object> capabilities
    }

}
