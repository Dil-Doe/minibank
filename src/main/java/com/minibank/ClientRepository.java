package com.minibank;

import org.springframework.data.jpa.repository.Query;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<Client, Long> {
    @Query("SELECT DISTINCT c FROM Client c LEFT JOIN FETCH c.accounts")
    List<Client> findAllWithAccounts();
}
