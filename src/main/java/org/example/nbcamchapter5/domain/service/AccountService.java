package org.example.nbcamchapter5.domain.service;

import lombok.RequiredArgsConstructor;
import org.example.nbcamchapter5.common.annotation.RedisLock;
import org.example.nbcamchapter5.common.entity.Account;
import org.example.nbcamchapter5.domain.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    @Transactional
    @RedisLock(key = "lock:account")
    public void withdraw(Long accountId, int amount) {
        Account account = accountRepository.findById(accountId).orElseThrow();

        account.decrease(amount);
        System.out.println(Thread.currentThread().getName() + " → 출금 완료 (잔액: " + account.getBalance() + ")");
    }

    @Transactional
    public void withdrawNoLock(Long accountId, int amount) {

        Account account = accountRepository.findById(accountId).orElseThrow(); // 🔒 락 획득

        account.decrease(amount);
        System.out.println(Thread.currentThread().getName() + " → 출금 완료 (잔액: " + account.getBalance() + ")");
    }
}
