package com.tac5studios.elementsvault.backend;

import com.tac5studios.elementsvault.Account;
import com.tac5studios.elementsvault.Capability;
import com.tac5studios.elementsvault.Cause;
import com.tac5studios.elementsvault.Currency;
import com.tac5studios.elementsvault.Holding;
import com.tac5studios.elementsvault.Result;
import net.minecraft.resources.ResourceLocation;

import java.math.BigInteger;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * A money system: where one currency's balances live (digital, Aiycoin coins, CobbleDollars, ...).
 * The provider picks the backend for a currency and handles events, logs and limits around it.
 * A backend only reads and writes; it never posts events itself.
 * <p>
 * A backend may also keep named accounts itself (banks, team funds, ledger accounts). Turn that on
 * with {@link #supportsAccounts()}; the account methods below then route straight to the backend.
 * Backends that keep only player balances leave it off and the provider handles named accounts.
 *
 * Register one with {@link com.tac5studios.elementsvault.event.RegisterCurrencyBackendsEvent}.
 */
public interface CurrencyBackend {

    /** Optional authoritative read. Invoke on the server thread. Completion may run on any thread. */
    interface AsyncBalances {
        java.util.concurrent.CompletionStage<BigInteger> balanceAsync(UUID player);
    }

    /** Optional escrow rail. A failed result guarantees no posting. An exceptional
     * completion needs reconciliation. Never replay delivery from a duplicate key. */
    interface AsyncEscrow {
        record Posting(Result result, long transactionId) {}
        java.util.concurrent.CompletionStage<Posting> escrow(UUID operation, UUID player,
                BigInteger amount, boolean credit, Cause cause);
    }

    /** Opt-in for providers that can move both postings together off-thread. No fallback after submission. */
    interface AsyncTransfers {
        record Receipt(Result result, com.tac5studios.elementsvault.Money recipientAfter) {}

        /** Called on the server. Successful results must include both sender balances and recipientAfter. */
        java.util.concurrent.CompletionStage<Receipt> transferAsync(UUID from, UUID to, BigInteger amount, Cause cause);
    }


    /** e.g. elements_economy:digital, elements_economy:aiycoin */
    ResourceLocation id();

    Currency currency();

    default Set<Capability> capabilities() {
        return currency().capabilities();
    }

    /** True when the owning mod is installed and its code was found. */
    boolean isAvailable();

    /** Balance in the smallest unit. Zero when the player has none. */
    BigInteger balance(UUID player);

    /**
     * Optional nonblocking balance for menu labels only. Empty keeps the normal balance path.
     * The stage may complete on any thread. Never use a preview to authorize a payment.
     */
    default java.util.Optional<java.util.concurrent.CompletionStage<BigInteger>> previewBalance(UUID player) {
        return java.util.Optional.empty();
    }

    /** Takes money. Must fail without changing anything when the player doesn't have enough. */
    Result withdraw(UUID player, BigInteger amount, Cause cause);

    /**
     * Optionally move funds in one backend transaction. Empty means unsupported and must have
     * no side effects. A failed result is final and must never trigger a second attempt.
     */
    default java.util.Optional<Result> transferAtomic(UUID from, UUID to, BigInteger amount, Cause cause) {
        return java.util.Optional.empty();
    }

    /** Adds money. */
    Result deposit(UUID player, BigInteger amount, Cause cause);

    /** Sets the balance. Default: deposit or withdraw the difference. */
    default Result set(UUID player, BigInteger amount, Cause cause) {
        BigInteger now = balance(player);
        int cmp = amount.compareTo(now);
        if (cmp > 0) return deposit(player, amount.subtract(now), cause);
        if (cmp < 0) return withdraw(player, now.subtract(amount), cause);
        return Result.ok(currency().of(0), currency().of(now), currency().of(now));
    }

    /** Can this player pay this much right now? Default: the balance covers it. */
    default boolean canWithdraw(UUID player, BigInteger amount) {
        return balance(player).compareTo(amount) >= 0;
    }

    /** Can this player receive this much right now? (Room for coins, offline support ...) */
    default boolean canDeposit(UUID player, BigInteger amount) {
        return true;
    }

    /** Richest players, highest first. Only for backends with {@link Capability#LIST_ALL}. */
    default List<Holding> top(int limit) {
        return List.of();
    }

    // ---------- named accounts (optional) ----------

    /**
     * True when this backend keeps named accounts itself (see {@link Account}).
     * When false, only a player's default account goes to the player methods above.
     */
    default boolean supportsAccounts() {
        return false;
    }

    /** True when the account exists. A default account uses the player's balance. */
    default boolean hasAccount(Account account) {
        return account.isDefault();
    }

    /** The account's balance in the smallest unit. Zero when it doesn't exist. */
    default BigInteger balance(Account account) {
        return account.isDefault() ? balance(account.owner()) : BigInteger.ZERO;
    }

    /** Can this account pay this much right now? Backends with overdraft can say yes below zero. */
    default boolean canWithdraw(Account account, BigInteger amount) {
        return account.isDefault() ? canWithdraw(account.owner(), amount) : balance(account).compareTo(amount) >= 0;
    }

    /** Takes money from an account. Must fail without changing anything when it can't pay. */
    default Result withdraw(Account account, BigInteger amount, Cause cause) {
        return account.isDefault() ? withdraw(account.owner(), amount, cause)
                : Result.fail(Result.Reason.NOT_SUPPORTED, currency().of(amount));
    }

    /** Adds money to an account. */
    default Result deposit(Account account, BigInteger amount, Cause cause) {
        return account.isDefault() ? deposit(account.owner(), amount, cause)
                : Result.fail(Result.Reason.NOT_SUPPORTED, currency().of(amount));
    }

    /** Sets an account's balance. Default: deposit or withdraw the difference. */
    default Result set(Account account, BigInteger amount, Cause cause) {
        if (account.isDefault()) return set(account.owner(), amount, cause);
        if (!supportsAccounts()) return Result.fail(Result.Reason.NOT_SUPPORTED, currency().of(amount));
        BigInteger now = balance(account);
        int cmp = amount.compareTo(now);
        if (cmp > 0) return deposit(account, amount.subtract(now), cause);
        if (cmp < 0) return withdraw(account, now.subtract(amount), cause);
        return Result.ok(currency().of(0), currency().of(now), currency().of(now));
    }

    /** Can this account receive this much right now? */
    default boolean canDeposit(Account account, BigInteger amount) {
        return account.isDefault() ? canDeposit(account.owner(), amount) : hasAccount(account);
    }

    /** Named accounts owned by this owner. The default account is added by the provider. */
    default List<Account> accounts(UUID owner) {
        return List.of();
    }

    /** Makes an empty named account. Fails when it already exists. */
    default Result createAccount(Account account, Cause cause) {
        return Result.fail(Result.Reason.NOT_SUPPORTED, account.currency().zero());
    }

    /** Removes an empty named account. Fails when the balance isn't zero. */
    default Result deleteAccount(Account account, Cause cause) {
        return Result.fail(Result.Reason.NOT_SUPPORTED, account.currency().zero());
    }
}
