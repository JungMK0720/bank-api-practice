package com.bank.core.service;

import com.bank.core.domain.Account;
import com.bank.core.domain.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;

/**
 * 계좌 개설과 조회를 처리하는 애플리케이션 서비스.
 */
@Service
@Transactional(readOnly = true)
public class AccountService {

    private static final int MAX_NUMBER_GENERATION_ATTEMPTS = 10;

    private final AccountRepository accountRepository;
    private final SecureRandom random = new SecureRandom();

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    /**
     * 중복되지 않는 12자리 계좌번호를 발급해 계좌를 개설한다.
     */
    @Transactional
    public Account openAccount(String ownerName) {
        String accountNumber = generateUniqueAccountNumber();
        Account account = Account.open(accountNumber, ownerName.trim());
        return accountRepository.save(account);
    }

    public Account getAccount(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
    }

    private String generateUniqueAccountNumber() {
        for (int i = 0; i < MAX_NUMBER_GENERATION_ATTEMPTS; i++) {
            String candidate = String.format("%012d", random.nextLong(1_000_000_000_000L));
            if (!accountRepository.existsByAccountNumber(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("고유한 계좌번호 생성에 실패했습니다.");
    }
}
