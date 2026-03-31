package com.banking.service;

import com.banking.dto.ApiResponse;
import com.banking.dto.TransactionRequest;
import com.banking.entity.Account;
import com.banking.entity.Transaction;
import com.banking.repository.AccountRepository;
import com.banking.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    @Transactional
    public ApiResponse<Transaction> processTransaction(TransactionRequest request) {

        Account fromAccount = accountRepository
                .findByAccountNumber(request.getFromAccountNumber())
                .orElse(null);

        if (fromAccount == null) {
            return ApiResponse.error(404, "Account not found: "
                    + request.getFromAccountNumber());
        }

        String type = request.getType().toUpperCase();

        if (type.equals("DEPOSIT")) {
            fromAccount.setBalance(
                    fromAccount.getBalance().add(request.getAmount())
            );
            accountRepository.save(fromAccount);
            Transaction tx = buildTransaction(fromAccount, null, request,
                    Transaction.TransactionStatus.SUCCESS);
            transactionRepository.save(tx);
            return ApiResponse.created("Deposit successful", tx);

        } else if (type.equals("WITHDRAW")) {
            if (fromAccount.getBalance().compareTo(request.getAmount()) < 0) {
                return ApiResponse.error(422, "Insufficient funds");
            }
            fromAccount.setBalance(
                    fromAccount.getBalance().subtract(request.getAmount())
            );
            accountRepository.save(fromAccount);
            Transaction tx = buildTransaction(fromAccount, null, request,
                    Transaction.TransactionStatus.SUCCESS);
            transactionRepository.save(tx);
            return ApiResponse.created("Withdrawal successful", tx);

        } else if (type.equals("TRANSFER")) {
            Account toAccount = accountRepository
                    .findByAccountNumber(request.getToAccountNumber())
                    .orElse(null);

            if (toAccount == null) {
                return ApiResponse.error(404, "Recipient account not found: "
                        + request.getToAccountNumber());
            }
            if (fromAccount.getBalance().compareTo(request.getAmount()) < 0) {
                return ApiResponse.error(422, "Insufficient funds for transfer");
            }

            fromAccount.setBalance(
                    fromAccount.getBalance().subtract(request.getAmount())
            );
            toAccount.setBalance(
                    toAccount.getBalance().add(request.getAmount())
            );
            accountRepository.save(fromAccount);
            accountRepository.save(toAccount);

            Transaction tx = buildTransaction(fromAccount, toAccount, request,
                    Transaction.TransactionStatus.SUCCESS);
            transactionRepository.save(tx);
            return ApiResponse.created("Transfer successful", tx);
        }

        return ApiResponse.error(400,
                "Invalid type. Use DEPOSIT, WITHDRAW, or TRANSFER");
    }

    public ApiResponse<List<Transaction>> getHistory(String accountNumber) {
        Account account = accountRepository
                .findByAccountNumber(accountNumber).orElse(null);
        if (account == null) {
            return ApiResponse.error(404, "Account not found");
        }
        List<Transaction> history = transactionRepository
                .findByFromAccountOrToAccountOrderByCreatedAtDesc(account, account);
        return ApiResponse.success("Transaction history", history);
    }

    private Transaction buildTransaction(Account from, Account to,
                                         TransactionRequest request,
                                         Transaction.TransactionStatus status) {
        Transaction tx = new Transaction();
        tx.setFromAccount(from);
        tx.setToAccount(to);
        tx.setAmount(request.getAmount());
        tx.setType(Transaction.TransactionType.valueOf(
                request.getType().toUpperCase()));
        tx.setStatus(status);
        tx.setDescription(request.getDescription());
        return tx;
    }
}