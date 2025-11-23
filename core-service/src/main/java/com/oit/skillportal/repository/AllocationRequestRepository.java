package com.oit.skillportal.repository;

import com.oit.skillportal.constants.AllocationRequestStatus;
import com.oit.skillportal.entity.AllocationRequest;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface AllocationRequestRepository extends JpaRepository<AllocationRequest,Integer> {
	
	List<AllocationRequest> findAllByOrderByCreatedOnDesc();
	
	List <AllocationRequest> findAllByOrderById();
	
	List<AllocationRequest> findByStatus(AllocationRequestStatus status);
	
	AllocationRequest findFirstById(Long id);
	
	@Query(value="select a.* from allocation_request a where a.status=\"PENDING\" ORDER BY a.created_on Desc",nativeQuery=true)
	List<AllocationRequest> findAllbyStatus(AllocationRequestStatus status);

	
	
}
