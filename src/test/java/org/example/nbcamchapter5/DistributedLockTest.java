package org.example.nbcamchapter5;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.example.nbcamchapter5.common.entity.Account;
import org.example.nbcamchapter5.domain.repository.AccountRepository;
import org.example.nbcamchapter5.domain.service.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class DistributedLockTest {

    @Autowired
    AccountService accountService;

    @Autowired
    AccountRepository accountRepository;


    @Test
    void redis_분산락_테스트() throws InterruptedException {

        Account account = accountRepository.save(new Account(100));

        ExecutorService executor = Executors.newFixedThreadPool(2);

        Runnable task = () -> {
            try {
                accountService.withdraw(account.getId(), 10);
            } catch (Exception e) {
                System.out.println("실패");
            }
        };

        executor.submit(task);
        executor.submit(task);

        executor.shutdown();

        Thread.sleep(1000);

        Account result = accountRepository.findById(account.getId()).orElseThrow();

        System.out.println("최종 결과 : " + result.getBalance());





    }
}
