package vn.axionmc.giftgiangsinh.integration

import java.util.concurrent.ConcurrentHashMap

class ItemProviderRegistry {

    private val providers = ConcurrentHashMap<String, ItemProvider>()

    init {
        register(VanillaProvider())
        register(MMOItemsProvider())
        register(NexoProvider())
        register(ItemsAdderProvider())
        register(OraxenProvider())
    }

    fun register(provider: ItemProvider) {
        providers[provider.key] = provider
    }

    fun get(key: String): ItemProvider? = providers[key.lowercase()]

    fun availableProviders(): List<ItemProvider> = providers.values.filter { it.isAvailable() }

    fun allProviders(): Collection<ItemProvider> = providers.values
}
