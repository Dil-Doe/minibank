package com.minibank;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {

    java.util.List<Account> findByClient_Id(Long clientId);

}
