package com.bank.core.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * 계좌 엔티티. 외부에서 필드를 직접 수정할 수 없도록 setter를 두지 않고 도메인 메서드로만 상태를 바꾼다.
 */
@Entity
@Table(name = "account")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_number", nullable = false, unique = true, length = 20)
    private String accountNumber;

    @Column(name = "owner_name", nullable = false, length = 50)
    private String ownerName;

    @Column(nullable = false)
    private long balance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Account() {
        // JPA가 리플렉션으로 객체를 생성할 때 사용하는 기본 생성자
    }

    private Account(String accountNumber, String ownerName, long balance, AccountStatus status, Instant createdAt) {
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        this.balance = balance;
        this.status = status;
        this.createdAt = createdAt;
    }

    /**
     * 신규 계좌를 잔액 0원, ACTIVE 상태로 개설한다.
     */
    public static Account open(String accountNumber, String ownerName) {
        return new Account(accountNumber, ownerName, 0L, AccountStatus.ACTIVE, Instant.now());
    }

    public Long getId() {
        return id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public long getBalance() {
        return balance;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
