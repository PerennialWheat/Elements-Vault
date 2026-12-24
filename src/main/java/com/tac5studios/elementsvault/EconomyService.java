package com.tac5studios.elementsvault;

import com.tac5studios.elementsvault.shop.ShopRegistry;
import com.tac5studios.elementsvault.shop.ShopSettings;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Everything other mods can do with money. Get it from {@link EconomyAPI#get()}.
 * <p>
 * Call the sync methods on the server thread. For offline players, or currencies marked
 * {@link Capability#ASYNC_ONLY}, use the async versions.
 * <p>
 * Rule: only currencies that come with a mod are currencies. Vanilla items count only after
 * the server owner lists them in currency_values.toml and an admin confirms.
 */
public interface EconomyService {

    /** Name of the mod providing this service, for logs. */
    String providerName();

    // ---------- currencies ----------

    /** The currency shops use by default (the detected currency mod, or digital money). */
    Currency primaryCurrency();

    /** Every currency shops may accept. One unless the owner turned on multiple currencies. */
    List<Currency> activeCurrencies();

    /** Every currency that is installed and recognised. */
    Collection<Currency> currencies();

    Optional<Currency> currency(ResourceLocation id);

    // ---------- reading ----------

    /** The player's balance. Zero when they have none. */
    Money balance(UUID player, Currency currency);

    default boolean has(UUID player, Money money) {
        return balance(player, money.currency()).compareTo(money) >= 0;
    }

    /** Richest players, highest first. Empty when the currency can't list everyone. */
    List<Holding> top(Currency currency, int limit);

    // ---------- dry runs (nothing changes) ----------

    Result canWithdraw(UUID player, Money money);

    Result canDeposit(UUID player, Money money);

    // ---------- changes ----------

    Result withdraw(UUID player, Money money, Cause cause);

    Result deposit(UUID player, Money money, Cause cause);

    Result set(UUID player, Money money, Cause cause);

    /** Moves money from one player to another. All or nothing. */
    Result transfer(UUID from, UUID to, Money money, Cause cause);

    // ---------- named accounts (team banks, shared accounts) ----------

    /**
     * True when this currency can hold named accounts (see {@link Account}).
     * When false, every account call below fails with {@link Result.Reason#NOT_SUPPORTED},
     * except calls on a player's default account, which go to the normal player methods.
     */
    default boolean supportsAccounts(Currency currency) {
        return false;
    }

    /** True when the account exists. A player's default account always exists. */
    default boolean hasAccount(Account account) {
        return account.isDefault();
    }

    /** Makes an empty named account. Fails when it already exists. */
    default Result createAccount(Account account, Cause cause) {
        return Result.fail(Result.Reason.NOT_SUPPORTED, account.currency().zero());
    }

    /**
     * Removes an empty named account. Fails when the balance isn't zero, so the caller
     * has to pay the money out first.
     */
    default Result deleteAccount(Account account, Cause cause) {
        return Result.fail(Result.Reason.NOT_SUPPORTED, account.currency().zero());
    }

    /** Named accounts owned by this owner (a player, a team, a business) in this currency. */
    default List<Account> accounts(UUID owner, Currency currency) {
        return List.of(Account.of(owner, currency));
    }

    /** The account's balance. Zero when it doesn't exist. */
    default Money balance(Account account) {
        return account.isDefault() ? balance(account.owner(), account.currency()) : account.currency().zero();
    }

    /** Dry run: can this account pay this much right now? Backends with overdraft may allow it. */
    default Result canWithdraw(Account account, Money money) {
        if (account.isDefault()) return canWithdraw(account.owner(), money);
        return hasAccount(account) && balance(account).compareTo(money) >= 0
                ? Result.allowed(money)
                : Result.fail(Result.Reason.INSUFFICIENT_FUNDS, money);
    }

    /** Dry run: can this account receive this much right now? */
    default Result canDeposit(Account account, Money money) {
        return account.isDefault() ? canDeposit(account.owner(), money) : Result.allowed(money);
    }

    default Result withdraw(Account account, Money money, Cause cause) {
        return account.isDefault() ? withdraw(account.owner(), money, cause)
                : Result.fail(Result.Reason.NOT_SUPPORTED, money);
    }

    default Result deposit(Account account, Money money, Cause cause) {
        return account.isDefault() ? deposit(account.owner(), money, cause)
                : Result.fail(Result.Reason.NOT_SUPPORTED, money);
    }

    /** Moves money from one account to another. All or nothing. */
    default Result transfer(Account from, Account to, Money money, Cause cause) {
        if (from.isDefault() && to.isDefault()) return transfer(from.owner(), to.owner(), money, cause);
        return Result.fail(Result.Reason.NOT_SUPPORTED, money);
    }

    // ---------- shops ----------

    /** Read only view of the shops on this server. Empty when the provider has none or the API is turned off. */
    default Optional<ShopRegistry> shopRegistry() {
        return Optional.empty();
    }

    /** Display settings for shops and players. Empty when the provider has none or the API is turned off. */
    default Optional<ShopSettings> shopSettings() {
        return Optional.empty();
    }

    /** Whether shops may trade at a zero price (a free side). */
    default boolean allowFreePrices() {
        return false;
    }

    /**
     * Whether two stacks count as the same item for shop trading and shorthand naming. Providers
     * may ignore configured item components (e.g. repair cost) in this comparison.
     */
    default boolean sameItem(ItemStack one, ItemStack two) {
        return ItemStack.isSameItemSameComponents(one, two);
    }

    // ---------- converting ----------

    /** The same value in another currency, using the owner's rates. Empty when there is no rate. */
    Optional<Money> convert(Money money, Currency target);

    /** Coin stacks for an amount of an item currency, fewest coins first. Empty for other currencies. */
    List<ItemStack> toItems(Money money);

    /** The value of these stacks in a currency. Items that aren't that currency are ignored. */
    Money fromItems(Collection<ItemStack> stacks, Currency currency);

    /** True when this item is a recognised currency item. */
    boolean isCurrencyItem(ItemStack stack);

    // ---------- async (offline players, async-only currencies) ----------

    default CompletableFuture<Money> balanceAsync(UUID player, Currency currency) {
        return CompletableFuture.completedFuture(balance(player, currency));
    }

    default CompletableFuture<Result> withdrawAsync(UUID player, Money money, Cause cause) {
        return CompletableFuture.completedFuture(withdraw(player, money, cause));
    }

    default CompletableFuture<Result> depositAsync(UUID player, Money money, Cause cause) {
        return CompletableFuture.completedFuture(deposit(player, money, cause));
    }

    default CompletableFuture<Result> setAsync(UUID player, Money money, Cause cause) {
        return CompletableFuture.completedFuture(set(player, money, cause));
    }

    default CompletableFuture<Result> transferAsync(UUID from, UUID to, Money money, Cause cause) {
        return CompletableFuture.completedFuture(transfer(from, to, money, cause));
    }
}
