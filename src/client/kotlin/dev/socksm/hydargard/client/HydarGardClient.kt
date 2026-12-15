package dev.socksm.hydargard.client

import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.ClientCommands
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents

object HydarGardClient : ClientModInitializer {
    private var openSettingsOnNextTick = false

    override fun onInitializeClient() {
        HyGardSettings.load()

        ClientTickEvents.END_CLIENT_TICK.register { client ->
            if (openSettingsOnNextTick) {
                openSettingsOnNextTick = false
                client.setScreenAndShow(HyGardSettingsScreen())
            }
        }

        ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
            listOf("hydar", "hg", "hydargard").forEach { name ->
                dispatcher.register(
                    ClientCommands.literal(name).executes {
                        openSettingsOnNextTick = true
                        1
                    }
                )
            }
        }
    }
}