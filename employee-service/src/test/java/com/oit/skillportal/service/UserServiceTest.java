package com.oit.skillportal.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.oit.skillportal.constants.EntityModificationType;
import com.oit.skillportal.entity.*;
import com.oit.skillportal.repository.*;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;

import com.oit.skillportal.constants.EmployeeStatus;
import com.oit.skillportal.enums.CommonStatus;

import java.util.UUID;


@TestInstance(PER_CLASS)
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

	@InjectMocks
	UserService  userService;
	
	@Mock
	UserRepository userRepository;

	@Mock
	UserRoleRepository userRoleRepository;
	
	@Mock
	RoleRepository  roleRepository;

	@Mock
	private AuditTrailService auditTrailService;

	@Mock
	AuditTrailRepository auditTrailRepository;

	private String testRemark;

	private String testAuEmployeeId = "E25432";
	private Employee testAuEmployee;

	private String auditTrailUUID;

	private String testAPIName;

	private AuditTrail testAuditTrail;

	private String testModifiedEntityName;


	@BeforeAll
	public void init() {
		userRepository = mock(UserRepository.class);
		userRoleRepository= mock(UserRoleRepository.class);
		testAuEmployee = Employee.builder().employeeId(testAuEmployeeId).firstName("AuFirstName")
				.lastName("AuLastName").ga(Long.valueOf(50)).oh(Long.valueOf(50)).build();
		testAPIName = "\testAPI";
		auditTrailUUID = UUID.randomUUID().toString();
		testModifiedEntityName = "TestEntity";
		testRemark = "Test Remark";

		testAuditTrail = AuditTrail.builder()
				.employee(testAuEmployee)
				.apiCalled(testAPIName)
				.modifiedEntityName(testModifiedEntityName)
				.entityBeforeModification("")
				.entityAfterModification("")
				.modificationType(EntityModificationType.Test)
				.remark("")
				.transactionId(auditTrailUUID)
				.build();
		
	}

	@Test
    @DisplayName("save  user")
	void saveUserTest()
	{
		Employee employee =buildEmployeeObject();
		User user = new User();
		user.setEmployee(employee);
		user.setEmail(employee.getEmail());
		Role role=Role.builder().id(6l).name("Employee").build();
		
		UserRole  userRole =new UserRole();
		userRole.setUser(user);
		userRole.setRole(role);
		Mockito.when(roleRepository.getById(employee.getRoleId())).thenReturn(role);
		Mockito.when(
				userRepository.save(any(User.class))).thenReturn(user);
		
		User actualUser=userService.saveUser(employee);
	
		 Assertions.assertThat(actualUser).isNotNull();
		 Assertions.assertThat(actualUser.getEmail()).isEqualTo(user.getEmail());
	}
	

	private Employee buildEmployeeObject() {

		Employee employee =  Employee.builder().employeeId("E232323")
				                     .firstName("ravi").lastName("sdfsfd").roleId(6l)
				                     .email("sfsf.sdfsf@gmail.com").education("BE").status(EmployeeStatus.ACTIVE).dbStatus(CommonStatus.ACTIVE)
				                     .deployable(100l).ga(0l).oh(0l).build();
				
				
				

		return employee;
	}
	
	
	@Test
    @DisplayName("edit  user")
    void editUserTest()
    {
		 Role role=Role.builder().id(6l).name("Employee").build();
		 Employee employee =buildEmployeeObject();
		
		
      
     User user=User.builder().id(1L).employee(employee).build();
    UserRole userRole=UserRole.builder().role(role).id(1L).user(user).build();
     
     
     UserRole  userRoleNew =new UserRole();
		userRole.setUser(user);
		userRole.setRole(role);
		Mockito.when(roleRepository.getById(employee.getRoleId())).thenReturn(role);
//		Mockito.when(
//				userRepository.save(any(User.class))).thenReturn(user);
		


           when(userRoleRepository.findByUser(1L)).thenReturn(userRole);
            
            when(userRepository.findByEmployee("E232323")).thenReturn(user);
            
        lenient().when(
                userRepository.save(any(User.class))).thenReturn(user);
        
       userService.editUser(employee);



         //Assertions.assertThat(newUser).isNotNull();

    }

	
	@Test
    @DisplayName("edit  user:user null")
    void editUserwhenuserROleNullTest()
    {
		Employee employee =buildEmployeeObject();
        User user = new User();
        user.setEmployee(employee);
        user.setEmail(employee.getEmail());
        Role role=Role.builder().id(6l).name("Employee").build();

        UserRole  userRole =new UserRole();
        userRole.setUser(user);
        userRole.setRole(role);
     //   Mockito.when(roleRepository.getById(employee.getRoleId())).thenReturn(role);


         //  when(userRoleRepository.findByUser(1L)).thenReturn(userRole);
            
            when(userRepository.findByEmployee("E232323")).thenReturn(user);
            
        lenient().when(
                userRepository.save(any(User.class))).thenReturn(user);
        
       userService.editUser(employee);



         //Assertions.assertThat(newUser).isNotNull();

    }

	@Test
	@DisplayName("save  user with AuditTrail")
	void saveUserTestWithAuditTrail()
	{
		Employee employee =buildEmployeeObject();
		User user = new User();
		user.setEmployee(employee);
		user.setEmail(employee.getEmail());
		Role role=Role.builder().id(6l).name("Employee").build();

		UserRole  userRole =new UserRole();
		userRole.setUser(user);
		userRole.setRole(role);
		Mockito.when(roleRepository.getById(employee.getRoleId())).thenReturn(role);
		Mockito.when(
				userRepository.save(any(User.class))).thenReturn(user);

		User actualUser=userService.saveUserWithAuditTrail(
				employee,
				testAuEmployeeId,
				testRemark,
				testAPIName,
				auditTrailUUID
				);

		Assertions.assertThat(actualUser).isNotNull();
		Assertions.assertThat(actualUser.getEmail()).isEqualTo(user.getEmail());
	}

	@Test
	@DisplayName("edit  user with Audit Trail")
	void editUserWithAuditTrail()
	{
		Role role=Role.builder().id(6l).name("Employee").build();
		Employee employee =buildEmployeeObject();



		User user=User.builder().id(1L).employee(employee).build();
		UserRole userRole=UserRole.builder().role(role).id(1L).user(user).build();


		UserRole  userRoleNew =new UserRole();
		userRole.setUser(user);
		userRole.setRole(role);
		Mockito.when(roleRepository.getById(employee.getRoleId())).thenReturn(role);
//		Mockito.when(
//				userRepository.save(any(User.class))).thenReturn(user);



		when(userRoleRepository.findByUser(1L)).thenReturn(userRole);

		when(userRepository.findByEmployee("E232323")).thenReturn(user);

		lenient().when(
				userRepository.save(any(User.class))).thenReturn(user);

		userService.editUserWithAuditTrail(
				employee,
				testAuEmployeeId,
				testRemark,
				testAPIName,
				auditTrailUUID
		);



		//Assertions.assertThat(newUser).isNotNull();

	}



	
}
