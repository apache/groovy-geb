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

import geb.gradle.cloud.ExternalTunnel
import org.gradle.api.file.ProjectLayout
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Internal
import org.gradle.process.ExecOperations

import javax.inject.Inject

abstract class TestingBotTunnel extends ExternalTunnel {

    public static final String TUNNEL_IDENTIFIER_ENV_VAR = "GEB_TESTINGBOT_TUNNEL_IDENTIFIER"

    final String outputPrefix = 'testingbot-tunnel'

    @Inject
    TestingBotTunnel(ExecOperations execOperations, ProjectLayout projectLayout) {
        super(execOperations, projectLayout)
        tunnelReadyMessage.convention("You may start your tests")
        identifier.convention(UUID.randomUUID().toString())
        javaExecutable.convention(defaultJavaExecutable())
    }

    @Internal
    abstract Property<String> getKey()

    @Internal
    abstract Property<String> getSecret()

    @Internal
    abstract Property<String> getIdentifier()

    @Internal
    abstract Property<String> getJavaExecutable()

    @Internal
    abstract Property<Boolean> getShared()

    @Internal
    abstract Property<String> getSePort()

    @Internal
    abstract Property<String> getProxy()

    @Internal
    abstract Property<String> getProxyUserPwd()

    @Internal
    abstract Property<Boolean> getNoCache()

    @Internal
    abstract Property<Boolean> getNoBump()

    @Internal
    abstract Property<String> getLogFile()

    @Override
    List<Object> assembleCommandLine() {
        def commandLine = [javaExecutable.get(), '-jar', executablePath, key.get(), secret.get()]
        if (identifier.getOrElse("")) {
            commandLine << '--tunnel-identifier' << identifier.get()
        }
        if (shared.getOrElse(false)) {
            commandLine << '--shared'
        }
        if (sePort.present) {
            commandLine << '--se-port' << sePort.get()
        }
        if (proxy.present) {
            commandLine << '--proxy' << proxy.get()
        }
        if (proxyUserPwd.present) {
            commandLine << '--proxy-userpwd' << proxyUserPwd.get()
        }
        if (noCache.getOrElse(false)) {
            commandLine << '--nocache'
        }
        if (noBump.getOrElse(false)) {
            commandLine << '--nobump'
        }
        if (logFile.present) {
            commandLine << '--logfile' << logFile.get()
        }
        commandLine.addAll(additionalOptions.get())
        commandLine
    }

    private static String defaultJavaExecutable() {
        def executableName = System.getProperty("os.name").toLowerCase().contains("windows") ? "java.exe" : "java"
        new File(new File(System.getProperty("java.home"), "bin"), executableName).absolutePath
    }
}
