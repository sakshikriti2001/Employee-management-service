package com.oit.skillportal.controller;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;
import javax.servlet.http.HttpServletResponse;
import javax.transaction.Transactional;
import javax.validation.Valid;

import com.amazonaws.util.IOUtils;
import com.oit.skillportal.dto.*;
import com.oit.skillportal.dto.EmployeeEsSearchPaginatedDto;
import com.oit.skillportal.entity.EmployeeES;
import com.oit.skillportal.entity.ExcludedEmailForResume;
import com.oit.skillportal.repository.ExcludedEmailRepository;
import com.oit.skillportal.service.EmployeeESService;
import com.oit.skillportal.service.AuditTrailService;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;
import com.oit.skillportal.entity.Employee;
import com.oit.skillportal.enums.CommonStatus;
import com.oit.skillportal.service.CompetencyService;
import com.oit.skillportal.service.EmployeeService;
import com.oit.skillportal.service.UploadService;
import com.oit.skillportal.utility.MessageResult;
import com.oit.skillportal.utility.ResponseData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping("/api/employee")
public class EmployeeController {

	@Autowired
	EmployeeService employeeService;

	@Autowired
	CompetencyService competencyService;

	@Autowired
	AuditTrailService auditTrailService;

	private String allowedImageFormat = ".jpg,.gif,.png,.jpeg";

	private String allowedResumeFormat = ".doc,.pdf,.docx";

	@Autowired
	private UploadService storageService;

	@Autowired
	private EmployeeESService employeeESService;

	@Autowired
	private ExcludedEmailRepository excludedEmailRepository;



	/**
	 * 
	 */

	@GetMapping("/isServiceUp")
	public String checkHealth() {
		return "Server is running 2.2.8";
	}

	
	public static final String VALUE="value";
	public static final String LABEL="label";
	/**
	 * 
	 * @param employeeDto
	 * @return
	 * @throws //EmployeeAlreadyExistsException
	 */

	@PostMapping("/createEmployee")
	public MessageResult saveEmployee(@Valid @RequestBody EmployeeDto employeeDto) {

		log.info("EmployeeController :createEmployee() ");

		if (employeeService.checkEmployeeEmail(employeeDto.getEmail())) {
			return MessageResult.error("email already exists");
		}
		if (employeeService.checkEmployeeId(employeeDto.getEmployeeId())) {
			return MessageResult.error("employeeId already exists");
		}
		String auEmployeeId = employeeDto.getAuEmployeeId();
		if(!checkIfModifiedByProvided(auEmployeeId)){
			return MessageResult.error("Valid user needs to be provided for Saving an Employee.");
		}


		EmployeeDto newEmployee = null;
		
		try {
			newEmployee = employeeService.saveEmpolyee(employeeDto);

			if(newEmployee != null){
				employeeESService.saveEmployeeToElasticSearch(newEmployee.getEmployeeId());
			}


		} catch (Throwable e) {

			log.info("EmployeeController :createEmployee() : error: {}", e.fillInStackTrace());
		}

		if (newEmployee == null) {
			log.info("EmployeeController :createEmployee() : failure");
			return MessageResult.error("Error in creating employee");
		}
		log.info("EmployeeController :createEmployee() : success");
		return MessageResult.success("Employee created successfully");

	}

	/**
	 * 
	 * @param //id
	 * @param employeeDto
	 * @return
	 * @throws //EmployeeDoesNotExistsException
	 */

	@PutMapping("/editEmployee")
	public MessageResult editEmployee(@Valid @RequestBody EmployeeDto employeeDto) {
		log.info("EmployeeController :editEmployee()", employeeDto);
		Employee employee = null;
		String auEmployeeId = employeeDto.getAuEmployeeId();

		if(!checkIfModifiedByProvided(auEmployeeId)){
			return MessageResult.error("Valid user needs to be provided for Edit of an Employee.");
		}

		try {
			employee = employeeService.editEmpolyee(employeeDto);
			if(employee != null){
				employeeESService.saveEmployeeToElasticSearch(employee.getEmployeeId());
			}

		} catch (Throwable e) {

			log.info("EmployeeController :editEmployee() : error: {}", e.fillInStackTrace());

		}

		if (employee == null) {
			log.info("EmployeeController :editEmployee() : failure:");
			return MessageResult.error("Error in modifying employee");
		}
		log.info("EmployeeController :editEmployee() : success:");
		return MessageResult.success("Employee modified successfully");

	}
	
//	@PutMapping("/editEmployee1")
//	public MessageResult editEmployee1(@Valid @RequestBody EmployeeDto employeeDto) {
//		log.info("EmployeeController :editEmployee1()", employeeDto);
//
//		Employee employee = null;
//
//		
//		String auEmployeeId = employeeDto.getAuEmployeeId();
//		if(!checkIfModifiedByProvided(auEmployeeId)){
//			return MessageResult.error("Valid user needs to be provided for Edit of an Employee.");
//		}
//
//		try {
////			employee = employeeService.editEmpolyee(employeeDto);
//			employee = employeeService.editEmpolyeeNew(employeeDto);
//
//		} catch (Throwable e) {
//
//			log.info("EmployeeController :editEmployee1() : error: {}", e.fillInStackTrace());
//
//		}
//
//	
//		
//		if (employee == null) {
//			log.info("EmployeeController :editEmployee1() : failure:");
//			return MessageResult.error("Error in modifying employee");
//		}
//		log.info("EmployeeController :editEmployee1() : success:");
//		return MessageResult.success("Employee modified successfully");
//
//	}

	/**
	 * 
	 * @param id
	 * @return
	 */
	@DeleteMapping("/deleteEmployee/{id}/{auEmployeeId}")
	public MessageResult deleteEmployee(@PathVariable String id, @PathVariable String auEmployeeId) {
		Assert.hasText(id, "input employee id required");
		Assert.hasText(auEmployeeId, "input auEmployeeId is required");

		log.info("EmployeeController : deleteEmployee() {}", id);

		if(!checkIfModifiedByProvided(auEmployeeId)){
			return MessageResult.error("Valid user needs to be provided for Delete of an Employee.");
		}

		boolean isDeleted = employeeService.deleteEmployee(id, auEmployeeId);

		if (!isDeleted) {
			return MessageResult.error("Error in deleting employee");
		}

		try {
			employeeESService.saveEmployeeToElasticSearch(id);
		} catch (Exception ex) {
			return MessageResult.error("Employee deleted successfully! However update of Elastic Search failed");
		}


		return MessageResult.success("Employee deleted successfully");

	}

	/**
	 * 
	 * @param //filters
	 * @return
	 * @throws ParseException 
	 */
	@GetMapping("/getAllEmployee")
	public MessageResult getAllEmployee() throws ParseException {

		log.info("EmployeeController :getAllEmployee()");
 
		List<EmployeeListProjection> resultList = employeeService.findAllEmployee();

		if (resultList == null) {
			log.info("EmployeeController :getAllEmployee(): data not found");
			return MessageResult.noContent();
		}
		ResponseData data = new ResponseData();
		data.setFilters(prepareFilterList());
		data.setActions(new ArrayList<>(Arrays.asList("view", "edit", "delete")));
		data.setData(resultList);
		log.info("EmployeeController :getAllEmployee():  data found");
		return MessageResult.dataFound(data);

	}

	/**
	 * 
	 * @return
	 */
	private List<Map<String, String>> prepareFilterList() {

		List<Map<String, String>> list = new ArrayList<>();

		Map<String, String> map1 = new HashMap<>();
		map1.put(VALUE, "firstName");
		map1.put(LABEL, "First Name");
		Map<String, String> map2 = new HashMap<>();
		map2.put(VALUE, "lastName");
		map2.put(LABEL, "Last Name");
		Map<String, String> map3 = new HashMap<>();
		map3.put(VALUE, "primarySkill");
		map3.put(LABEL, "Primary Skill");
		Map<String, String> map4 = new HashMap<>();
		map4.put(VALUE, "departmentName");
		map4.put(LABEL, "Department Name");
		Map<String, String> map5 = new HashMap<>();
		map5.put(VALUE, "education");
		map5.put(LABEL, "Education");

		Map<String, String> map6 = new HashMap<>();
		map6.put(VALUE, "employeeId");
		map6.put(LABEL, "Employee Id");

		Map<String, String> map7 = new HashMap<>();
		map7.put(VALUE, "email");
		map7.put(LABEL, "Email");

		Map<String, String> map8 = new HashMap<>();
		map8.put(VALUE, "officeLocation");
		map8.put(LABEL, "Office Location");

		Map<String, String> map9 = new HashMap<>();
		map9.put(VALUE, "designation");
		map9.put(LABEL, "Designation");

		Map<String, String> map10 = new HashMap<>();
		map10.put(VALUE, "permanent_address_city");
		map10.put(LABEL, "Permanent City");


		list.add(map10);
		list.add(map1);
		list.add(map2);
		list.add(map3);
		list.add(map4);
		list.add(map5);
		list.add(map6);
		list.add(map7);
		list.add(map8);
		list.add(map9);

		return list;
	}

	/**
	 * 
	 * @param id
	 * @return
	 * @throws ParseException 
	 */

	@GetMapping("/getEmployee/{id}")
	public MessageResult getEmployeeByID(@PathVariable String id) throws ParseException {
		log.info("EmployeeController :getEmployeeByID() {}", id);

		EmployeeDto employeeDto = employeeService.findEmployeeById(id);

		if (employeeDto == null) {
			log.info("EmployeeController :getEmployeeByID() : data not found");
			return MessageResult.noContent();
		}
		log.info("EmployeeController :getEmployeeByID() : data  found");
		return MessageResult.dataFound(employeeDto);

	}

	/**   
	 * 
	 * @param email
	 * @return
	 */

	@GetMapping("/checkEmployeeEmail/{email}")
	public MessageResult checkEmployeeEmail(@PathVariable String email) {
		log.info("EmployeeController :checkEmployeeEmail() {} ", email);

		boolean check = employeeService.checkEmployeeEmail(email);

		return MessageResult.dataFound(check);

	}

	/**
	 * 
	 * @param id
	 * @return
	 */
	@GetMapping("/checkEmployeeId/{id}")
	public MessageResult checkEmployeeId(@PathVariable String id) {
		log.info("EmployeeController :checkEmployeeId() {}", id);

		boolean check = employeeService.checkEmployeeId(id);

		return MessageResult.dataFound(check);

	}

	/* comptency -api */

	/**
	 * 
	 * @param id
	 * @return
	 */

	@GetMapping("/getCompetency/{id}")
	public MessageResult getSkill(@PathVariable Long id) {
		log.info("EmployeeController :getSkill() {}", id);
		CompetencyDto skillDto = competencyService.getCompetency(id);

		if (skillDto == null) {
			log.info("EmployeeController :getSkill() : data not found");
			return MessageResult.noContent();
		}
		log.info("EmployeeController :getSkill() : data found");
		return MessageResult.dataFound(skillDto);
	}
	/**
	 * 
	 * @return
	 */
	@GetMapping("/getAllCompetency")
	public MessageResult getSkills() {
		log.info("EmployeeController : getSkills()");
		List<CompetencyDto> skillsList = competencyService.getAllCompetency();

		if (skillsList == null) {
			log.info("EmployeeController : getSkills() : no data");
			return MessageResult.noContent();
		}

		ResponseData data = new ResponseData();

		data.setActions(new ArrayList<>(Arrays.asList("edit", "delete")));
		data.setData(skillsList);
		log.info("EmployeeController : getSkills() : data found");
		return MessageResult.dataFound(data);
	}

	/**
	 * get only competency names*
	 * 
	 * @return
	 */
	@GetMapping("/getAllCompetencyList")
	public MessageResult getSkillsList() {
		log.info("EmployeeController : getSkillsList()");
		List<CompetencyListDto> skillsList = competencyService.getAllCompetencyList();

		if (skillsList == null) {
			log.info("EmployeeController : getSkillsList() : no data");
			return MessageResult.noContent();
		}
		log.info("EmployeeController : getSkillsList() : data found");
		return MessageResult.dataFound(skillsList);
	}

	/**
	 * all attributes names from all competencies
	 * 
	 * @return
	 */
	@GetMapping("/getAllAttributeNames")
	public MessageResult getAllAttributeNames() {
		log.info("EmployeeController : getAllAttributeNames()");
		List<String> attributes = competencyService.getAllAttributeNames();

		if (attributes == null) {
			log.info("EmployeeController : getAllAttributeNames() : no data");
			return MessageResult.noContent();
		}
		log.info("EmployeeController : getAllAttributeNames() : data found");
		return MessageResult.dataFound(attributes);
	}

	/**
	 * 
	 * @return
	 */

	@GetMapping("/getAllCompetencyNames")
	public MessageResult getAllSkillNames() {
		log.info("EmployeeController : getAllSkillNames()");
		List<String> skills = competencyService.getAllSkillNames();

		if (skills == null) {
			log.info("EmployeeController : getAllSkillNames() : no data");
			return MessageResult.noContent();
		}
		log.info("EmployeeController : getAllSkillNames() : data found");
		return MessageResult.dataFound(skills);
	}

	/**
	 * get all attributes under competency by id
	 */
	@GetMapping("/getAttributesByCompetency/{id}")
	public MessageResult getAttributes(@PathVariable Long id) {
		log.info("EmployeeController : getAttributes() {}", id);
		List<AttributeListDto> attributeList = competencyService.getAllAttributesList(id);

		if (attributeList == null) {
			log.info("EmployeeController : getAttributes(): no data");
			return MessageResult.noContent();
		}
		log.info("EmployeeController : getAttributes() : data found");
		return MessageResult.dataFound(attributeList);
	}

	/**
	 * 
	 * @param skill
	 * @return
	 */

	@PostMapping("/createCompetency")
	public MessageResult saveCompetency(@Valid @RequestBody CompetencyDto skill) {

		log.info("EmployeeController : saveCompetency() ", skill);
		CompetencyDto obj = null;
		if (competencyService.checkCompetency(skill.getName()))
			return MessageResult.validationError("skill already exists");

		String auEmployeeId = skill.getAuEmployeeId();
		if(!checkIfModifiedByProvided(auEmployeeId)){
			return MessageResult.error("Valid user needs to be provided for Creating Competency.");
		}

		try {
			obj = competencyService.saveCompetency(skill);
		} catch (Exception e) {
			log.error("EmployeeController : saveCompetency(): error", e.fillInStackTrace());
		}

		if (obj == null) {
			log.info("EmployeeController :saveCompetency() : failure");
			return MessageResult.error("Error in creating competency");
		}
		log.info("EmployeeController :saveCompetency() : success");
		return MessageResult.success("competency added successfully");
	}

	/**
	 * 
	 */
	@PutMapping("/editCompetency")
	public MessageResult editCompetency(@RequestBody CompetencyDto skill) {
		log.info("EmployeeController : editCompetency()", skill);

		String auEmployeeId = skill.getAuEmployeeId();
		if(!checkIfModifiedByProvided(auEmployeeId)){
			return MessageResult.error("Valid user needs to be provided for Edit of Competency.");
		}

		CompetencyDto obj = null;
		try {
			obj=competencyService.editCompetency(skill);
		} catch (Exception e) {
			log.error("EmployeeController : editCompetency(): error", e.fillInStackTrace());
			
		}

		if (obj == null) {
			log.info("EmployeeController :editCompetency() : failure");
			return MessageResult.error("Error in editing competency");
		}
		log.info("EmployeeController :editCompetency() : success");
		return MessageResult.success("competency edited successfully.");
	}

	/**
	 * 
	 */
	@DeleteMapping("/deleteCompetency/{id}/{auEmployeeId}")
	public MessageResult deleteCompetency(@PathVariable Long id, @PathVariable String auEmployeeId) {
		log.info("EmployeeController : deleteCompetency() {}", id);

		Assert.hasText(auEmployeeId, "input auEmployeeId is required");

		if (!competencyService.checkCompetency(id)) {
			return MessageResult.error("competency you trying to delete does not exists.");
		}

		if(!checkIfModifiedByProvided(auEmployeeId)){
			return MessageResult.error("Valid user needs to be provided for Delete of Competency.");
		}

		try {
			competencyService.deleteCompetency(id, auEmployeeId);
		} catch (Exception e) {
			log.error("EmployeeController : deleteCompetency(): error", e.fillInStackTrace());
			
		}
		log.info("EmployeeController : deleteCompetency() :success");
		return MessageResult.success("competency deleted successfully.");
	}

	/**
	 * 
	 */



	

	/**
	 * 
	 * 
	 * @return
	 */

	@GetMapping("/getAllEmployeeStaticData")
	public MessageResult allEmployeeStaticData() {
		log.info("EmployeeController : allEmployeeStaticData ()");
		EmployeeDataDto allemployeedata = employeeService.findAllSaticEmployeeData();
		if (allemployeedata != null) {
			log.info("EmployeeController : allEmployeeStaticData ():data found");
			return MessageResult.dataFound(allemployeedata);
		}
		log.info("EmployeeController : allEmployeeStaticData ():no data found");
		return MessageResult.noContent();
	}
    /**
     * 
     * @return
     */
	@GetMapping("/getReportingTo")
	public MessageResult getAllEmployeeRoles() {
		log.info("EmployeeController : getAllEmployeeRoles() ");
		List<Long> roleIds = new ArrayList<>();
		// add code to fetch role's id from DB
		roleIds.add(Long.valueOf(1));
		roleIds.add(Long.valueOf(2));
		roleIds.add(Long.valueOf(3));
		roleIds.add(Long.valueOf(4));
		roleIds.add(Long.valueOf(5));
		roleIds.add(Long.valueOf(6));
		roleIds.add(Long.valueOf(7));
		roleIds.add(Long.valueOf(8));
		roleIds.add(Long.valueOf(9));
		roleIds.add(Long.valueOf(10));
		

		List<EmployeesRoleDto> allroles = employeeService.findAllRoleNames(roleIds);
		if (allroles != null) {
			log.info("EmployeeController : getAllEmployeeRoles() : data found");
			return MessageResult.dataFound(allroles);
		}
		log.info("EmployeeController : getAllEmployeeRoles() :no data found");
		return MessageResult.noContent();
	}
   /**
    * 
    * @return
    */
	@GetMapping("/getAllProjectManangers")
	public MessageResult getAllProjectManagers() {
		log.info("EmployeeController : getAllProjectManangers() ");
		// add code to fetch role's id from DB
		List<Long> roleNames = new ArrayList<>();
		roleNames.add(Long.valueOf(4));
		roleNames.add(Long.valueOf(2));
		roleNames.add(Long.valueOf(5));

		List<EmployeesRoleDto> allroles = employeeService.findAllRoleNames(roleNames);
		if (allroles != null) {
			log.info("EmployeeController : getAllProjectManangers() : data found");
			return MessageResult.dataFound(allroles);
		}
		log.info("EmployeeController : getAllProjectManangers() :no data found");
		return MessageResult.noContent();
	}

	/**
	 * 
	 * @param file
	 * @return
	 */
	
	@PostMapping("/upload/image")
	public MessageResult upload(@RequestParam("file") MultipartFile file) {
		log.info("EmployeeController : upload() ");
		if (file == null || file.isEmpty()) {

			return MessageResult.error("Image not found");

		}
		if (file.getSize() > 2097152) {

			return MessageResult.error("Image too Large : max size 2MB");

		}
	
		String fileName = org.apache.commons.io.FilenameUtils.getName(file.getOriginalFilename());
		String suffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());

		if (!allowedImageFormat.contains(suffix.trim().toLowerCase())) {
			return MessageResult.error("format not supported");
		}

		String url = storageService.uploadPofileImage(suffix.trim().toLowerCase(), file);

		if (url == null || url.isBlank()) {
			log.info("EmployeeController : upload() : failed");

			return MessageResult.uploadError();
		}
		log.info("EmployeeController : upload() : success");
		return MessageResult.uploadSuccess(url);

	}

	/**
	 * 
	 * @param file
	 * @return
	 */

	@PostMapping("/upload/resume")
	public MessageResult uploadDoc(@RequestParam("file") MultipartFile file) {
		log.info("EmployeeController : uploadDoc() ");
		if (file == null || file.isEmpty()) {
			return MessageResult.error("File not found.");
		}

		String fileName = org.apache.commons.io.FilenameUtils.getName(file.getOriginalFilename());
		String suffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());

		if (!allowedResumeFormat.contains(suffix.trim().toLowerCase())) {
			return MessageResult.error("format not supported : supported formats .doc/.pdf");
		}

		String url = storageService.uploadResume(suffix.trim().toLowerCase(), file);

		if (url == null || url.isBlank()) {
			return MessageResult.uploadError();
		}
		return MessageResult.uploadSuccess(url);
	}

	/**
	 * update resume only
	 * **/

	@PostMapping("/v2/upload/resume")
	public MessageResult uploadResume(@Valid @ModelAttribute UploadResumeDto uploadResumeDto) throws ParseException {
		log.info("EmployeeController : uploadResume()");

		if (uploadResumeDto == null || uploadResumeDto.getFile() == null || uploadResumeDto.getFile().isEmpty()) {
			return MessageResult.error("Resume data cannot be null.");
		}

		MultipartFile file = uploadResumeDto.getFile();
		String fileName = org.apache.commons.io.FilenameUtils.getName(file.getOriginalFilename());

		if (fileName == null || !fileName.contains(".")) {
			return MessageResult.error("Invalid file name.");
		}

		String suffix = fileName.substring(fileName.lastIndexOf(".")).toLowerCase().trim();
		String allowedFormat = ".doc,.docx";
		if (!allowedFormat.contains(suffix)) {
			return MessageResult.error("Unsupported format: Only .doc/.docx are allowed.");
		}

		String url = storageService.uploadResume(suffix, file);
		if (url.isBlank()) {
			return MessageResult.error("Internal server error while uploading resume.");
		}

		String fileNameOnly = url.substring(url.lastIndexOf('/') + 1);

		EmployeeDto employeeDto = employeeService.findEmployeeById(uploadResumeDto.getEmployeeId());
		if (employeeDto == null) {
			return MessageResult.error("Employee does not exist!");
		}
		String existingResumeName = employeeDto.getUploadResume();

		employeeDto.setUploadResume(fileNameOnly);
		employeeDto.setUpdateDate(LocalDateTime.now());
		employeeDto.setResumeUploaded(true);

		try {
			Employee employee = employeeService.justUpdateEmployee(uploadResumeDto.getEmployeeId(), fileNameOnly);
			if (employee != null) {
				employeeESService.saveEmployeeToElasticSearch(employee.getEmployeeId());
			}
			deleteS3Resume(employee.getUploadResume(), fileNameOnly); // deletes old resume
		} catch (Throwable e) {
			log.error("Error occurred during resume upload: {}", e.getMessage(), e);
			return MessageResult.error("Internal server error while updating resume.");
		}
		return MessageResult.uploadSuccess(url);
	}

	private void deleteS3Resume(String existingResumeName, String newResumeName){
		if(existingResumeName == null || existingResumeName.isBlank()){
			return;
		}
		if (!existingResumeName.equals(newResumeName)) {
			try {
				log.info("Attempting to delete resume: {}", existingResumeName);
				String result = storageService.deleteResume(existingResumeName);
				if (result.contains("deleted.")) {
					log.info("Successfully deleted resume: {}", existingResumeName);
				} else {
					log.warn("Resume deletion may not have completed as expected for: {}", existingResumeName);
				}
			} catch (Exception e) {
				log.error("Error occurred during resume deletion for {}: {}", existingResumeName, e.getMessage(), e);
			}
		} else {
			log.info("Skipping delete resume both files are same: {}, {}", existingResumeName, newResumeName);
		}
	}

	/**
	 * download resume only
	 */

	@GetMapping("/download/{fileName}")
	public ResponseEntity<ByteArrayResource> downloadFile(@PathVariable String fileName) {
		log.info("EmployeeController : downloadFile() ");
		
		String suffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
		ByteArrayResource resource =null;
		int length=0;
		if (allowedImageFormat.contains(suffix.trim().toLowerCase())) {
			log.info("ProjectController : deleteFile(): downloading profile picture..");
			byte[] data = storageService.downloadImage(fileName);
			resource = new ByteArrayResource(data);
			length=data.length;
		}
		if (allowedResumeFormat.contains(suffix.trim().toLowerCase())) {
			log.info("ProjectController : downloadResume(): downloading resume...");
			byte[] data = storageService.downloadResume(fileName);
			resource = new ByteArrayResource(data);
			length=data.length;
		}
		
	
		
		return ResponseEntity.ok().contentLength(length).header("Content-type", "application/octet-stream")
				.header("Content-disposition", "attachment; filename=\"" + fileName + "\"").body(resource);
	}

	/**
	 * 
	 * @param fileName
	 * @return
	 */

	@DeleteMapping("/delete/{fileName}")
	public MessageResult deleteFile(@PathVariable String fileName) {
		log.info("EmployeeController : deleteFile()");

		String suffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
		if (allowedImageFormat.contains(suffix.trim().toLowerCase())) {
			log.info("ProjectController : deleteFile(): deleting profile picture");
			return MessageResult.success(storageService.deleteImage(fileName) + "");
		}
		if (allowedResumeFormat.contains(suffix.trim().toLowerCase())) {
			log.info("ProjectController : deleteFile(): deleting resume");
			return MessageResult.success(storageService.deleteResume(fileName) + "");
		}

		return MessageResult.error("Error in deleting file");
	}
	
	

	@DeleteMapping("/deleteEmployeeCompetency/{id}/{auEmployeeId}")
	public MessageResult deleteEmployeeCompetency(@PathVariable Long id, @PathVariable String auEmployeeId) {
		log.info("EmployeeController : deleteEmployeeCompetency() {}", id);
		Assert.hasText(auEmployeeId, "input auEmployeeId is required");

		if (!employeeService.checkEmployeeCompetency(id)) {
			return MessageResult.error("competency you trying to delete does not exists.");
		}

		if(!checkIfModifiedByProvided(auEmployeeId)){
			return MessageResult.error("Valid user needs to be provided for Delete of Employee Competency.");
		}

		try {
			employeeService.deleteCompetency(id, auEmployeeId);
		} catch (Exception e) {
			log.error("EmployeeController : deleteEmployeeCompetency(): error", e.fillInStackTrace());
			
		}
		log.info("EmployeeController : deleteCompetency() :success");
		return MessageResult.success("Employeecompetency deleted successfully.");
	}
	
	
	@GetMapping("/getEmployeeCompetency/{id}")
	public MessageResult getEmployeeSkill(@PathVariable Long id) {
		log.info("EmployeeController :getEmployeeSkill() {}", id);
		EmployeeCompetencyDto skillDto = employeeService.getEmployeeCompetency(id);

		if (skillDto == null) {
			log.info("EmployeeController :getEmployeeSkill() : data not found");
			return MessageResult.noContent();
		}
		log.info("EmployeeController :getEmployeeSkill() : data found");
		return MessageResult.dataFound(skillDto);
	}

	private Boolean checkIfModifiedByProvided(String modifiedBy) {
		if(modifiedBy == null || modifiedBy.isEmpty() || modifiedBy.isBlank()) {
			return false;
		}

		boolean checkIfValidUser = employeeService.checkEmployeeId(modifiedBy);
		if(!checkIfValidUser) {
			return false;
		}

		return true;
	}
	
	@GetMapping("/getEmployeeCompetency_new/{id}")
	public MessageResult getEmployeeNewSkill(@PathVariable String id) {
		log.info("EmployeeController :getEmployeeNewSkill() {}", id);
		List<EmployeeCompetency_NewDto> skillDto = employeeService.getEmployeeCompetencyNewById(id);

		if (skillDto == null) {
			log.info("EmployeeController :getEmployeeNewSkill() : data not found");
			return MessageResult.noContent();
		}
		log.info("EmployeeController :getEmployeeNewSkill() : data found");
		return MessageResult.dataFound(skillDto);
	}

	@PostMapping("/auTrail")
	public MessageResult fetchAuTrials(@Valid @RequestBody AuTrailRequestDto auTrailRequest) {
		log.info("EmployeeController :fetchAuTrials() ");

//		String auEmployeeId = auTrailRequest.getAuEmployeeId();
//		if (auEmployeeId != null && !employeeService.checkEmployeeId(auEmployeeId)) {
//			return MessageResult.error("employeeId do not exists");
//		}

		List<AuTrailResponseDto> auTrailsResponse = null;

		try {
			auTrailsResponse = auditTrailService.fetchAuTrails(auTrailRequest);

		} catch (Throwable e) {

			log.info("EmployeeController :fetchAuTrials() : error: {}", e.fillInStackTrace());
		}

		if (auTrailsResponse == null) {
			log.info("EmployeeController :fetchAuTrials() : failure");
			return MessageResult.error("Error in fetching audit trails");
		}
		log.info("EmployeeController :fetchAuTrials() : success");
		return MessageResult.dataFound(auTrailsResponse);
	}
	/**
	 * 
	 * New Competency For UI Edit data presentation
	 */
	@GetMapping("/getCompetencyNew/{id}")
	public MessageResult getSkillById(@PathVariable Long id) {
		log.info("EmployeeController :getSkill() {}", id);
		Competency_newDto skillDto = competencyService.getCompetencyById(id);

		if (skillDto == null) {
			log.info("EmployeeController :getSkill() : data not found");
			return MessageResult.noContent();
		}
		log.info("EmployeeController :getSkill() : data found");
		return MessageResult.dataFound(skillDto);
	}
	/**
	 * 
	 * New Competency List for UI with name and type
	 */
	@GetMapping("/getAllCompetencyNew")
	public MessageResult getSkillsNew() {
		log.info("EmployeeController : getSkills()");
		List<Competency_newDto> skillsList = competencyService.getAllActiveCompetency();

		if (skillsList == null) {
			log.info("EmployeeController : getSkills() : no data");
			return MessageResult.noContent();
		}

		ResponseData data = new ResponseData();

		data.setActions(new ArrayList<>(Arrays.asList("edit", "delete")));
		data.setData(skillsList);
		log.info("EmployeeController : getSkills() : data found");
		return MessageResult.dataFound(data);
	}
	@GetMapping("/getAllInactiveCompetency")
	public MessageResult getInactiveSkills() {
		log.info("EmployeeController : getSkills()");
		List<Competency_newDto> skillsList = competencyService.getAllInactiveCompetency();

		if (skillsList == null) {
			log.info("EmployeeController : getSkills() : no data");
			return MessageResult.noContent();
		}

		ResponseData data = new ResponseData();

		data.setActions(new ArrayList<>(Arrays.asList("reactive")));
		data.setData(skillsList);
		log.info("EmployeeController : getSkills() : data found");
		return MessageResult.dataFound(data);
	}
	/**
	 * 
	 * New Competency create
	 */
	@PostMapping("/createCompetencynew")
	public MessageResult saveCompetencyNew(@Valid @RequestBody Competency_newDto skill) {

		log.info("EmployeeController : saveCompetencyNew() ", skill);
		Competency_newDto obj = null;
		if (competencyService.checkCompetencyNew(skill.getName(),CommonStatus.ACTIVE))
			return MessageResult.validationError("Skill already exists");
		if (competencyService.checkCompetencyNew(skill.getName(),CommonStatus.INACTIVE))
			return MessageResult.validationError("Skill already inactive, make it active");

		String auEmployeeId = skill.getAuEmployeeId();
		if(!checkIfModifiedByProvided(auEmployeeId)){
			return MessageResult.error("Valid user needs to be provided for Creating Competency.");
		}

		try {
			obj = competencyService.saveCompetencyNew(skill);
		} catch (Exception e) {
			log.error("EmployeeController : saveCompetency(): error", e.fillInStackTrace());
		}

		if (obj == null) {
			log.info("EmployeeController :saveCompetency() : failure");
			return MessageResult.error("Error in creating competency");
		}
		log.info("EmployeeController :saveCompetency() : success");
		return MessageResult.success("competency added successfully");
	}
	/**
	 * 
	 * New Competency Edit
	 */
	@PutMapping("/editCompetencyNew")
	public MessageResult editCompetencyNew(@RequestBody Competency_newDto skill) {
		log.info("EmployeeController : editCompetencyNew()", skill);
//		if (competencyService.checkCompetencyNewID(skill.getId())){
//			return MessageResult.validationError("Id not exist");
//			}
		String auEmployeeId = skill.getAuEmployeeId();
		if(!checkIfModifiedByProvided(auEmployeeId)){
			return MessageResult.error("Valid user needs to be provided for Edit of Competency.");
		}

		Competency_newDto obj = null;
		try {
			obj=competencyService.editCompetencyNew(skill);
		} catch (Exception e) {
			log.error("EmployeeController : editCompetencyNew(): error", e.fillInStackTrace());
			
		}

		if (obj == null) {
			log.info("EmployeeController :editCompetencyNew() : failure");
			return MessageResult.error("Error in editing competency");
		}
		log.info("EmployeeController :editCompetencyNew() : success");
		return MessageResult.success("Competency edited successfully.");
	}
	@PutMapping("/reactiveCompetency")
	public MessageResult reactiveCompetency(@RequestBody Competency_newDto skill) {
		log.info("EmployeeController : editCompetencyNew()", skill);
		String auEmployeeId = skill.getAuEmployeeId();
		if(!checkIfModifiedByProvided(auEmployeeId)){
			return MessageResult.error("Valid user needs to be provided for Edit of Competency.");
		}

		Competency_newDto obj = null;
		try {
			obj=competencyService.reactiveCompetency(skill);
		} catch (Exception e) {
			log.error("EmployeeController : editCompetencyNew(): error", e.fillInStackTrace());
			
		}

		if (obj == null) {
			log.info("EmployeeController :editCompetencyNew() : failure");
			return MessageResult.error("Error in recative competency");
		}
		log.info("EmployeeController :editCompetencyNew() : success");
		return MessageResult.success("Competency reactive successfully.");
	}
	/**
	 * 
	 * New Competency Delete
	 */
	@DeleteMapping("/deleteCompetencyNew/{id}/{auEmployeeId}")
	public MessageResult deleteCompetencyNew(@PathVariable Long id, @PathVariable String auEmployeeId) {
		log.info("EmployeeController : deleteCompetencyNew() {}", id);

		Assert.hasText(auEmployeeId, "input auEmployeeId is required");

		if (!competencyService.checkCompetencyNew(id)) {
			return MessageResult.error("competency you trying to delete does not exists.");
		}

		if(!checkIfModifiedByProvided(auEmployeeId)){
			return MessageResult.error("Valid user needs to be provided for Delete of Competency.");
		}

		try {
			competencyService.deleteCompetencyNew(id, auEmployeeId);
		} catch (Exception e) {
			log.error("EmployeeController : deleteCompetencyNew(): error", e.fillInStackTrace());
			
		}
		log.info("EmployeeController : deleteCompetencyNew() :success");
		return MessageResult.success("competency deleted successfully.");
	}
	
	@DeleteMapping("/deleteEmployeeCompetencyNew/{id}/{auEmployeeId}")
	public MessageResult deleteEmployeeCompetencyNew(@PathVariable Long id, @PathVariable String auEmployeeId) {
		log.info("EmployeeController : deleteEmployeeCompetencyNew() {}", id);
		Assert.hasText(auEmployeeId, "input auEmployeeId is required");

		if (!employeeService.checkEmployeeCompetencyNew(id)) {
			return MessageResult.error("competency you trying to delete does not exists.");
		}

		if(!checkIfModifiedByProvided(auEmployeeId)){
			return MessageResult.error("Valid user needs to be provided for Delete of Employee Competency.");
		}

		try {
			employeeService.deleteCompetencyNew(id, auEmployeeId);
		} catch (Exception e) {
			log.error("EmployeeController : deleteEmployeeCompetencyNew(): error", e.fillInStackTrace());
			
		}
		log.info("EmployeeController : deleteEmployeeCompetency() :success");
		return MessageResult.success("Employeecompetency deleted successfully.");
	}

	/**
	 * author: Abdul Hamid
	 * @param inactiveEmployee
	 * @param offset
	 * @param pageSize
	 * @return
	 * @throws ParseException
	 */
	@GetMapping("/getAllEmployeePagination/{inactiveEmployee}/{offset}/{pageSize}")
	public MessageResult getAllEmployeeWithPagination(
			@PathVariable("inactiveEmployee") Integer inactiveEmployee,
			@PathVariable("offset") Integer offset,
			@PathVariable("pageSize") Integer pageSize
	) throws ParseException {
		log.info("EmployeeController :getAllEmployeePaginated() {}, {}", offset, pageSize);
		try {
			Page<EmployeeListProjection> employeeProjectionWithPagination = employeeService.findAllEmployeeWithPagination(inactiveEmployee, offset, pageSize);

			if(employeeProjectionWithPagination.isEmpty()) {
				return MessageResult.noContent();
			}

			ResponseData data = new ResponseData();
			data.setFilters(prepareFilterList());
			data.setActions(new ArrayList<>(Arrays.asList("view", "edit", "delete")));
			data.setData(employeeProjectionWithPagination);
			log.info("EmployeeController :getAllEmployee():  data found");
			return MessageResult.dataFound(data);
		} catch (Exception e) {
			return MessageResult.error("Fetch Employee Failed");
		}

	}

	/**
	 * author: Abdul Hamid
	 * @param employeeSearchPaginatedDto
	 * @return
	 */
	@PostMapping("/searchAllEmployeePagination")
	public MessageResult searchEmployeeWithPagination(@Valid @RequestBody EmployeeSearchPaginatedDto employeeSearchPaginatedDto) {
		log.info("EmployeeController: searchEmployeeWithPagination() {}, {}, {}", employeeSearchPaginatedDto.getKeyWord(), employeeSearchPaginatedDto.getOffset(), employeeSearchPaginatedDto.getPageSize());
		try {
			Page<EmployeeListProjection> employeeProjectionWithPagination = employeeService.searchEmployeeWithPagination(
					employeeSearchPaginatedDto
			);

			if(employeeProjectionWithPagination.isEmpty()) {
				return MessageResult.noContent();
			}

			ResponseData data = new ResponseData();
			data.setFilters(prepareFilterList());
			data.setActions(new ArrayList<>(Arrays.asList("view", "edit", "delete")));
			data.setData(employeeProjectionWithPagination);
			log.info("EmployeeController :getAllEmployee():  data found");
			return MessageResult.dataFound(data);

		} catch (Exception ex) {
			return MessageResult.error("Search Employee Failed");
		}
	}

	@GetMapping("/filterEmployeeByStatus/{inactiveEmployee}")
	public MessageResult filterEmployeeByStatus(@PathVariable("inactiveEmployee") Integer inactiveEmployee) {
		try {
			List<EmployeeListProjection> employeeProjection = employeeService.filterEmployeeByStatus(inactiveEmployee);
			if(employeeProjection.isEmpty()) {
				return MessageResult.noContent();
			}

			ResponseData data = new ResponseData();
			data.setFilters(prepareFilterList());
			data.setActions(new ArrayList<>(Arrays.asList("view", "edit", "delete")));
			data.setData(employeeProjection);
			log.info("EmployeeController :getAllEmployee():  data found");
			return MessageResult.dataFound(data);

		} catch (Exception ex) {
			return MessageResult.error("Filter Employee Failed");
		}

	}

	/**
	 * author Abdul Hamid
	 * @param inactiveEmployee
	 * @param offset
	 * @param pageSize
	 * @return
	 * @throws ParseException
	 */
	@GetMapping("/getAllEmployeeEsPagination/{inactiveEmployee}/{offset}/{pageSize}")
	public MessageResult getAllEmployeeEsPagination(
			@PathVariable("inactiveEmployee") Integer inactiveEmployee,
			@PathVariable("offset") Integer offset,
			@PathVariable("pageSize") Integer pageSize
	) throws ParseException {
		log.info("EmployeeController :getAllEmployeePaginated() {}, {}", offset, pageSize);
		try {
			Page<EmployeeES> employeeESWithPagination = employeeESService.findAllEmployeeESWithPagination(inactiveEmployee, offset, pageSize);

			if(employeeESWithPagination.isEmpty()) {
				return MessageResult.noContent();
			}

			ResponseData data = new ResponseData();
			data.setFilters(prepareFilterList());
			data.setActions(new ArrayList<>(Arrays.asList("view", "edit", "delete")));
			data.setData(employeeESWithPagination);
			log.info("EmployeeController :getAllEmployeeES():  data found");

			return MessageResult.dataFound(data);
		} catch (Exception e) {
			return MessageResult.error("Fetch Employee Elastic Search Failed");
		}
	}

	/**
	 * author Abdul Hamid
	 * @param employeeEsSearchPaginatedDto
	 * @return
	 */
	@PostMapping("/searchAllEmployeeEsPagination")
	public MessageResult searchEmployeeEsWithPagination(@Valid @RequestBody @NotNull EmployeeEsSearchPaginatedDto employeeEsSearchPaginatedDto) {
		log.info("EmployeeController: searchEmployeeEsWithPagination() {}, {}, {}", employeeEsSearchPaginatedDto.getKeyWord(), employeeEsSearchPaginatedDto.getOffset(), employeeEsSearchPaginatedDto.getPageSize());
		try {
			Page<EmployeeES> employeeProjectionWithPagination = employeeESService.searchEmployeeEsWithPagination(
					employeeEsSearchPaginatedDto
			);

			if(employeeProjectionWithPagination.isEmpty()) {
				return MessageResult.noContent();
			}

			ResponseData data = new ResponseData();
			data.setFilters(prepareFilterList());
			data.setActions(new ArrayList<>(Arrays.asList("view", "edit", "delete")));
			data.setData(employeeProjectionWithPagination);
			log.info("EmployeeController :getAllEmployee():  data found");
			return MessageResult.dataFound(data);

		} catch (Exception ex) {
			return MessageResult.error("Search Employee Failed");
		}
	}

	@PostMapping("/exportEmployeeDataAsCSV")
	public void exportEmployeeDataAsCSV(HttpServletResponse response, @Valid @RequestBody EmployeeEsExportDto employeeEsExportDto) throws Exception {
		response.setContentType("text/csv");
		DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
		String currentDateTime = dateFormatter.format(new Date());
		String headerKey = "Content-Disposition";
		String headerValue = "attachment; filename=employeesNotImported_" + currentDateTime + ".csv";
		response.setHeader(headerKey, headerValue);

		employeeESService.exportEmployeeDataAsCSV(response.getWriter(), employeeEsExportDto);
	}


	@GetMapping("/view/{fileName}")
	public ResponseEntity<ByteArrayResource> viewResumePdf(@PathVariable String fileName) {
		log.info("EmployeeController : viewResumePdf() : start for file {}", fileName);

		String suffix = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();

		byte[] pdfBytes;
		try {
			byte[] fileBytes = storageService.downloadResume(fileName);

			if ("doc".equals(suffix) || "docx".equals(suffix)) {
				pdfBytes = storageService.convertDocToPdf(fileBytes, fileName);

				if (pdfBytes == null) {
					String message = "Failed to convert DOC/DOCX to PDF.";
					log.error("EmployeeController : viewResumePdf() : {}", message);
					return ResponseEntity.internalServerError()
							.body(new ByteArrayResource(message.getBytes()));
				}
			} else {
				String message = "Unsupported file type. Only .doc and .docx are supported.";
				log.warn("EmployeeController : viewResumePdf() : {}", message);
				return ResponseEntity.badRequest()
						.body(new ByteArrayResource(message.getBytes()));
			}

			ByteArrayResource resource = new ByteArrayResource(pdfBytes);

			return ResponseEntity.ok()
					.contentLength(pdfBytes.length)
					.contentType(MediaType.APPLICATION_PDF)
					.header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName.replaceAll("\\.docx?$", ".pdf") + "\"")
					.body(resource);

		} catch (Exception e) {
			log.error("EmployeeController : viewResumePdf() : Unexpected error for file {}: {}", fileName, e.getMessage(), e);
			return ResponseEntity.internalServerError()
					.body(new ByteArrayResource("Unexpected error occurred.".getBytes()));
		}
	}

// Manual trigger cron job
	@PostMapping("/triggerResumeReminder")
	public ResponseEntity<String> triggerResumeReminder() {
		log.info("EmployeeController : triggerResumeReminder() : Manual trigger initiated");

		try {
			storageService.processResumeReminderCycle();
			log.info("EmployeeController : triggerResumeReminder() : Resume reminder job executed successfully");
			return ResponseEntity.ok("Resume reminder job executed successfully.");
		} catch (Exception e) {
			log.error("Manual trigger failed", e);
			log.error("EmployeeController : triggerResumeReminder() : Failed to execute resume reminder job: {}", e.getMessage(), e);
			return ResponseEntity.internalServerError().body("Resume reminder job failed: " + e.getMessage());
		}
	}

		@GetMapping("/get-all-excluded-emails")
	public ResponseEntity<?> getAllExcludedEmails() {
		log.info("EmployeeController : getAllExcludedEmails() called");
		try {
			List<ExcludedEmailForResume> emails = excludedEmailRepository.findAll();
			log.info("Fetched {} excluded emails", emails.size());
			return ResponseEntity.ok(emails);
		} catch (Exception e) {
			log.error("Error fetching excluded emails", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to fetch excluded emails. Please try again later.");
		}
	}

	@GetMapping("/sample-resume-url")
	public ResponseEntity<?> redirectToS3(HttpServletResponse response) {
		String s3Url = "https://skill-portal-bucket-045126220599-resume-template.s3.ap-south-1.amazonaws.com/New_Resume_Template.docx";
		log.info("EmployeeController : redirectToS3() called");
		try {
			response.sendRedirect(s3Url);
			log.info("Redirected successfully to {}", s3Url);
			return ResponseEntity.ok().build();
		} catch (IOException e) {
			log.error("Error while redirecting to S3 URL", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to redirect to resume template. Please try again later.");
		}
	}

}
