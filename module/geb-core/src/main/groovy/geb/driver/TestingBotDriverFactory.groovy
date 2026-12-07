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

import com.google.common.collect.ImmutableMap
import org.openqa.selenium.WebDriver
import org.openqa.selenium.remote.DesiredCapabilities

class TestingBotDriverFactory extends CloudDriverFactory {

    public static final String DEFAULT_HUB_URL = "https://hub.testingbot.com/wd/hub"
    public static final String TUNNEL_IDENTIFIER_CAPABILITY = "tb:options.tunnel-identifier"

    private final String hubUrl

    TestingBotDriverFactory(String hubUrl = DEFAULT_HUB_URL) {
        this.hubUrl = hubUrl
    }

    WebDriver create(Map<String, Object> additionalCapabilities = [:]) {
        def specification = System.getProperty("geb.testingbot.browser")
        def key = System.getenv("GEB_TESTINGBOT_KEY")
        def secret = System.getenv("GEB_TESTINGBOT_SECRET")
        create(specification, key, secret, additionalCapabilities)
    }

    WebDriver create(String specification, String key, String secret, String tunnelIdentifier, Map<String, Object> capabilities = [:]) {
        def mergedCapabilities = ImmutableMap.builder().putAll(capabilities).put(TUNNEL_IDENTIFIER_CAPABILITY, tunnelIdentifier).build()
        create(specification, key, secret, mergedCapabilities)
    }

    @Override
    String assembleProviderUrl(String username, String password) {
        hubUrl
    }

    @Override
    protected void configureCapabilities(String key, String secret, DesiredCapabilities desiredCapabilities) {
        desiredCapabilities.setCapability("tb:options.key", key)
        desiredCapabilities.setCapability("tb:options.secret", secret)

        def tunnelIdentifier = System.getenv("GEB_TESTINGBOT_TUNNEL_IDENTIFIER")
        if (tunnelIdentifier) {
            desiredCapabilities.setCapability(TUNNEL_IDENTIFIER_CAPABILITY, tunnelIdentifier)
        }
    }
}
