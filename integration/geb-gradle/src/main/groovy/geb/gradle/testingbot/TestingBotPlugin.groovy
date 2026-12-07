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

import geb.gradle.cloud.task.SingleFileCopy
import geb.gradle.cloud.task.StartExternalTunnel
import geb.gradle.cloud.task.StopExternalTunnel
import geb.gradle.testingbot.task.DownloadTestingBotTunnel
import org.gradle.api.Plugin
import org.gradle.api.Project

class TestingBotPlugin implements Plugin<Project> {

    public static final String CLOSE_TUNNEL_TASK_NAME = 'closeTestingBotTunnel'
    public static final String OPEN_TUNNEL_IN_BACKGROUND_TASK_NAME = 'openTestingBotTunnelInBackground'
    public static final String UNZIP_TUNNEL_TASK_NAME = 'unzipTestingBotTunnel'
    public static final String DOWNLOAD_TUNNEL_TASK_NAME = 'downloadTestingBotTunnel'

    @Override
    void apply(Project project) {
        def allTestingBotTests = project.tasks.register("allTestingBotTests")

        def closeTunnel = project.tasks.register(CLOSE_TUNNEL_TASK_NAME, StopExternalTunnel)

        def openTestingBotTunnelInBackground = project.tasks.register(
            OPEN_TUNNEL_IN_BACKGROUND_TASK_NAME, StartExternalTunnel
        ) {
            inBackground = true
            finalizedBy closeTunnel
        }

        def openTestingBotTunnel = project.tasks.register('openTestingBotTunnel', StartExternalTunnel)

        def testingBotExtension = project.extensions.create(
            'testingBot', TestingBotExtension, allTestingBotTests, openTestingBotTunnelInBackground, closeTunnel,
            "TestingBot Test"
        )

        [openTestingBotTunnel, openTestingBotTunnelInBackground, closeTunnel]*.configure {
            tunnel = testingBotExtension.tunnel
        }

        def downloadTestingBotTunnel = project.tasks.register(DOWNLOAD_TUNNEL_TASK_NAME, DownloadTestingBotTunnel)

        def unzipTestingBotTunnel = project.tasks.register(UNZIP_TUNNEL_TASK_NAME, SingleFileCopy) {
            source.from(project.zipTree(downloadTestingBotTunnel.flatMap { it.tunnelZip }).matching {
                it.include '*.jar'
            })
            source.builtBy(downloadTestingBotTunnel)
            outputFile.set(project.layout.buildDirectory.file("testingbot/testingbot-tunnel.jar"))
        }

        testingBotExtension.tunnel.executable.set(unzipTestingBotTunnel.flatMap { it.outputFile })
    }
}
