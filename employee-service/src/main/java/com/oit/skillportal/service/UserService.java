package com.oit.skillportal.service;

import com.oit.skillportal.constants.EntityModificationType;
import com.oit.skillportal.entity.*;
import com.oit.skillportal.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import static com.oit.skillportal.utility.CommonHelper.objectToJson;

@Slf4j
@Service
@AllArgsConstructor
@NoArgsConstructor
public class UserService {

	@Autowired
	UserRepository userRepository;

	@Autowired(required=true)
	UserRoleRepository userRoleRepository;
	@Autowired
	RoleRepository  roleRepository;

	@Autowired
	EmployeeRepository employeeRepository;

	@Autowired
	private AuditTrailService auditTrailService;


	public User saveUser(Employee employee)
	{
		log.info("UserService : saveUser() ");
		User user = new User();
		user.setEmployee(employee);
		user.setEmail(employee.getEmail());
		Role dbRole = roleRepository.getById(employee.getRoleId());
		User newUser =userRepository.save(user);
		if(newUser!=null ) 
			{
				UserRole  userRole =new UserRole();
				userRole.setUser(newUser);
				userRole.setRole(dbRole);
				
				userRoleRepository.save(userRole);
			}
		log.info("UserService : saveUser() success: user saved");
		return newUser;
		
	}
	
	
	public void editUser(Employee employee)

    {
        User newUser = userRepository.findByEmployee(employee.getEmployeeId());

        if(newUser!=null)
        {

            UserRole userRole = userRoleRepository.findByUser(newUser.getId());
            Role dbRole = roleRepository.getById(employee.getRoleId());
            if(userRole!=null)
            {

                userRole.setRole(dbRole);
            }
            else
            {
                UserRole  userRoleNew =new UserRole();
                userRoleNew.setUser(newUser);
                userRoleNew.setRole(dbRole);
                userRoleRepository.save(userRoleNew);
            }
        }
        //return newUser;

    }

	public User saveUserWithAuditTrail(Employee employee, String auEmployeeId, String remark, String apiName, String auditTrailUUID)
	{
		log.info("UserService : saveUser() ");
		User user = new User();
		user.setEmployee(employee);
		user.setEmail(employee.getEmail());
		Role dbRole = roleRepository.getById(employee.getRoleId());
		User newUser =userRepository.save(user);
		//Audit Trail
		auditTrailService.createAuditTrailForEntity(null, newUser, User.class, auEmployeeId, remark, apiName, EntityModificationType.CreateUser, auditTrailUUID);

		if(newUser!=null )
		{
			UserRole  userRole =new UserRole();
			userRole.setUser(newUser);
			userRole.setRole(dbRole);

			UserRole newUserRole = userRoleRepository.save(userRole);

			//Audit Trail
			auditTrailService.createAuditTrailForEntity(null, newUserRole, UserRole.class, auEmployeeId, remark, apiName, EntityModificationType.CreateUserRole, auditTrailUUID);
		}
		log.info("UserService : saveUser() success: user saved");
		return newUser;

	}

	public void editUserWithAuditTrail(Employee employee, String auEmployeeId, String remark, String apiName, String auditTrailUUID)

	{
		User newUser = userRepository.findByEmployee(employee.getEmployeeId());

		if(newUser!=null)
		{

			UserRole userRole = userRoleRepository.findByUser(newUser.getId());
			Role dbRole = roleRepository.getById(employee.getRoleId());
			if(userRole!=null)
			{

				userRole.setRole(dbRole);
			}
			else
			{
				UserRole  userRoleNew =new UserRole();
				userRoleNew.setUser(newUser);
				userRoleNew.setRole(dbRole);
				UserRole savedUserRole = userRoleRepository.save(userRoleNew);

				//Audit Trail
				auditTrailService.createAuditTrailForEntity(null, savedUserRole, UserRole.class, auEmployeeId, remark, apiName, EntityModificationType.CreateUserRole, auditTrailUUID);
			}
		}
		//return newUser;

	}
	
}
