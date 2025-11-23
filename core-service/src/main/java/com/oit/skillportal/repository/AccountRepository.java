package com.oit.skillportal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.oit.skillportal.entity.Account;
import com.oit.skillportal.enums.CommonStatus;

@Repository
public interface AccountRepository extends JpaRepository<Account, String>, JpaSpecificationExecutor<Account> {

	Account findAccountByName(String name);

	Account findAccountByAccountIdAndStatus(String accountId, CommonStatus status);

	List<Account> findAccountByStatus(CommonStatus status);

	List<Account> findAllByOrderByCreatedOnDesc();

	Account findFirstByName(String name);

//	Account findFirstById(Long id);
	Account findTopByOrderByAccountIdDesc();

	boolean existsByName(String name);
	
	boolean existsByContactEmail(String contactEmail);
	
	boolean existsByAccountId(String accountId);

	List<Account> findAllByOrderByName();
}
