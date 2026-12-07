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

import geb.gradle.ToStringProviderValue
import geb.gradle.cloud.CloudBrowsersExtension
import org.gradle.api.Action
import org.gradle.api.NamedDomainObjectContainer
import org.gradle.api.Task
import org.gradle.api.model.ObjectFactory
import org.gradle.api.tasks.Nested
import org.gradle.api.tasks.TaskContainer
import org.gradle.api.tasks.TaskProvider

import javax.inject.Inject

import static geb.gradle.testingbot.TestingBotAccount.KEY_ENV_VAR
import static geb.gradle.testingbot.TestingBotAccount.SECRET_ENV_VAR
import static geb.gradle.testingbot.TestingBotTunnel.TUNNEL_IDENTIFIER_ENV_VAR

abstract class TestingBotExtension extends CloudBrowsersExtension {

    @Inject
    TestingBotExtension(
        ObjectFactory objectFactory, TaskContainer tasks, TaskProvider<? extends Task> allTestsLifecycleTask,
        TaskProvider<? extends Task> openTunnelInBackgroundTask, TaskProvider<? extends Task> closeTunnelTask,
        String tasksGroup
    ) {
        super(objectFactory, tasks, allTestsLifecycleTask, openTunnelInBackgroundTask, closeTunnelTask, tasksGroup)

        def tunnelIdentifier = useTunnel.zip(tunnel.identifier) { useTunnel, identifier ->
            useTunnel ? identifier : ""
        }

        task { test ->
            test.environment(
                (KEY_ENV_VAR): new ToStringProviderValue(account.key),
                (SECRET_ENV_VAR): new ToStringProviderValue(account.secret),
                (TUNNEL_IDENTIFIER_ENV_VAR): new ToStringProviderValue(tunnelIdentifier)
            )
        }

        tunnel.key.convention(account.key)
        tunnel.secret.convention(account.secret)
    }

    @Nested
    abstract TestingBotTunnel getTunnel()

    @Nested
    abstract TestingBotAccount getAccount()

    abstract NamedDomainObjectContainer<TestingBotBrowserSpec> getBrowsers()

    void tunnel(Action<? super TestingBotTunnel> action) {
        action.execute(tunnel)
    }

    void account(Action<? super TestingBotAccount> action) {
        action.execute(account)
    }
}
