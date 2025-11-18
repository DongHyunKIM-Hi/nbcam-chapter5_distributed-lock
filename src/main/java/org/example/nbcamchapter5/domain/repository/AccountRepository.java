package org.example.nbcamchapter5.domain.repository;

import org.example.nbcamchapter5.common.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {

}
