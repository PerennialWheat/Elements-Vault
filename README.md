# Elements: Vault

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1--26.3-62B47A?style=for-the-badge) ![NeoForge](https://img.shields.io/badge/NeoForge-21.1.x--26.3.x-E68A2E?style=for-the-badge) ![Side](https://img.shields.io/badge/Side-Server-5865F2?style=for-the-badge) ![Type](https://img.shields.io/badge/Type-Library%20%2F%20API-8A2BE2?style=for-the-badge) [![Source](https://img.shields.io/badge/Source-GitHub-181717?style=for-the-badge&logo=github)](https://github.com/Telmarine/elements-vault)

A shared economy API for NeoForge (Minecraft 1.21.1 to 26.3). Vault holds no money itself. A provider (Elements: Economy) registers the service, and any other mod can use it to read balances, take or pay money, and hook in its own shops or currency.

```java
class Example {
    void charge(ServerPlayer player) {
        EconomyAPI.get().ifPresent(eco -> {
            Money price = eco.primaryCurrency().of(250);
            Result r = eco.withdraw(player.getUUID(), price, Cause.plugin("mymod"));
        });
    }
}
```

- `EconomyService`: balances, transfers, dry runs, conversion, coin items.
- Named accounts (`Account`): team banks and shared accounts, for currencies where `supportsAccounts` is true.
- `backend/CurrencyBackend`: plug in a money system.
- `shop/ShopBridge`: plug in a shop or auction mod.
- `shop/ShopRegistry`: read only view of the server's shops, their listings and live stock.
- `event/*`: transactions, balance changes, currency switch, shop and auction events (game bus).

Only currencies that come with a mod are currencies. Vanilla items count only after the server owner lists them and an admin confirms.

## Versions

Every jar has the same API. Grab the one for your Minecraft version.

| Minecraft | Jar |
| --- | --- |
| 1.21.1 | `elements_vault-<version>.jar` |
| 1.21.3 - 1.21.10 | `elements_vault-<version>-1.21.3-10.jar` |
| 1.21.11 | `elements_vault-<version>-1.21.11.jar` |
| 26.1.x | `elements_vault-<version>-26.1.jar` |
| 26.2.x | `elements_vault-<version>-26.2.jar` |
| 26.3.x | `elements_vault-<version>-26.3.jar` |

From 1.21.11 on, Minecraft calls `ResourceLocation` `Identifier`, so `Currency.id()`, `CurrencyBackend.id()`, `ShopBridge.id()` and `EconomyService.currency(...)` use `Identifier` there. Build against the Vault jar for the same Minecraft version as your mod.

## Using it in your mod

Vault is on CurseForge, so you can pull it with CurseMaven. Use the file id for your Minecraft version:

```groovy
repositories {
    maven {
        url = "https://cursemaven.com"
        content { includeGroup "curse.maven" }
    }
}

dependencies {
    compileOnly "curse.maven:elements-vault-1730724:<file id>"
}
```

| Minecraft | File id |
| --- | --- |
| 1.21.1 | `10727216` |
| 1.21.3 - 1.21.10 | `10727254` |
| 1.21.11 | `10727270` |
| 26.1.x | `10727296` |
| 26.2.x | `10727327` |
| 26.3.x | `10727347` |

Always check `EconomyAPI.isAvailable()` (or use `EconomyAPI.get()`) before calling anything, since the service only exists while a provider is running.

## Building

All jars land in `build/libs/`.

- 1.21.1: `gradlew build`, then `gradlew publishToMavenLocal` (`com.tac5studios:elements_vault:<version>`)
- 1.21.3 and up: `gradlew -p versions assemble` (the 26.x jars need JDK 25; Gradle downloads it if it's missing), then `gradlew -p versions publishToMavenLocal` (`com.tac5studios:elements_vault:<version>-<minecraft>`, for example `1.0.2-1.21.11`)

The 1.21.1 code is in `src/`. The newer versions share the code in `versions/common`; the rename lists for 1.21.11 and 26.x are in `versions/common11` and `versions/mc26_*`.
