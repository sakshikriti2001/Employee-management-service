package com.oit.skillportal.service;

import java.util.*;
import java.util.stream.Collectors;

import com.oit.skillportal.constants.CompetencySet;
import com.oit.skillportal.constants.CompetencyType;
import com.oit.skillportal.constants.EntityModificationType;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.oit.skillportal.dto.AttributeListDto;
import com.oit.skillportal.dto.CompetencyAttributeDto;
import com.oit.skillportal.dto.CompetencyDto;
import com.oit.skillportal.dto.CompetencyListDto;
import com.oit.skillportal.dto.Competency_newDto;
import com.oit.skillportal.entity.Competency;
import com.oit.skillportal.entity.CompetencyAttribute;
import com.oit.skillportal.entity.Competency_new;
import com.oit.skillportal.enums.CommonStatus;

import com.oit.skillportal.repository.CompetencyAttributeRepository;
import com.oit.skillportal.repository.CompetencyRepository;
import com.oit.skillportal.repository.Competency_newRepository;
import com.oit.skillportal.utility.CommonUtils;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
@Service
public class CompetencyService {

	@Autowired
	CompetencyRepository competencyRepository;
	
	@Autowired
	Competency_newRepository competency_newRepository;
	
	@Autowired
	private ModelMapper modelMapper;
	
	
	@Autowired
	private CompetencyAttributeRepository competencyAttributeRepository;



	
	@Autowired
	private AuditTrailService auditTrailService;  //Audit Trail Autowiring

	/**
	 * 
	 * @param id
	 * @return
	 */

	public CompetencyDto getCompetency(Long id) {
		log.info("CompetencyService : getCompetency() :{} ",id);
		Optional<Competency> competency = competencyRepository.findById(id);
		CompetencyDto dto = null;
		if (competency.isPresent()) {
			dto = modelMapper.map(competency.get(), CompetencyDto.class);
		}

		return dto;

	}

	/**
	 * 
	 * @param name
	 * @return
	 */
	public CompetencyDto getCompetencyByName(String name) {

		log.info("CompetencyService : getCompetencyByName()");
		Optional<Competency> competency = competencyRepository.findByName(name);
		CompetencyDto dto = null;
		if (competency.isPresent()) {
			dto = modelMapper.map(competency.get(), CompetencyDto.class);
		}
		return dto;

	}

	/**
	 * 
	 * @param competencyDto
	 * @return
	 */

	public CompetencyDto saveCompetency(CompetencyDto competencyDto) {

		log.info("CompetencyService : saveCompetency() :{} ", competencyDto);
		String[] elements = competencyDto.getAttributesString().split(",");
		List<String> tagsList = Arrays.asList(elements);

		List<CompetencyAttributeDto> attributesList=buildAttributes(tagsList);
		competencyDto.setAttribute(attributesList);
		

		Competency competency = modelMapper.map(competencyDto, Competency.class);
	
		List<CompetencyAttributeDto> list = competencyDto.getAttribute();

		if (list != null && !list.isEmpty()) {
			List<CompetencyAttribute> attrlist = mapList(list, CompetencyAttribute.class);

			for (CompetencyAttribute attribute : attrlist) {
				attribute.setCompetency(competency);
			}
		competency.setAttribute(attrlist);
		}

		Competency newCompetency = competencyRepository.save(competency);
		log.info("CompetencyService : saveCompetency(): success");
		//Audit Trail
//		String auditTrailUUID = UUID.randomUUID().toString();
//		auditTrailService.createAuditTrailForEntity(null, competency, Competency.class, competencyDto.getAuEmployeeId(), "", "/createCompetency", EntityModificationType.CreateCompetency, auditTrailUUID );
		return modelMapper.map(newCompetency, CompetencyDto.class);

	}
	/**
	 * 
	 * @param tagsList
	 * @return
	 */

	private List<CompetencyAttributeDto> buildAttributes(List<String> tagsList) {
		log.info("CompetencyService : buildAttributes() :{} ");
		List<CompetencyAttributeDto> list=new ArrayList<>();
		for (String tag:tagsList)
		{
			CompetencyAttributeDto attributeDto =new CompetencyAttributeDto();
			attributeDto.setName(tag);
			list.add(attributeDto);
		}
		return list;
	}

	/**
	 * 
	 * @return
	 */

	public List<CompetencyDto> getAllCompetency() {
		log.info("CompetencyService : getAllCompetency()");
		List<Competency> list = competencyRepository.findAllByStatusOrderByCreatedOnDesc(CommonStatus.ACTIVE);
		
		List<CompetencyDto> skillsList = null;
		if (list != null && !list.isEmpty())
			{
			    
			     skillsList = mapList(list, CompetencyDto.class);
			}

		return skillsList;
	}
	/**
	 * 
	 * @return
	 */
	
	public List<CompetencyListDto> getAllCompetencyList() {
		log.info("CompetencyService : getAllCompetencyList()");
		List<Competency> list = competencyRepository.findAllByStatusOrderByCreatedOnDesc(CommonStatus.ACTIVE);
		
		List<CompetencyListDto> skillsList = null;
		if (list != null && !list.isEmpty())
			{
			    
			     skillsList = mapList(list, CompetencyListDto.class);
			}
		log.info("CompetencyService : getAllCompetencyList() list: {}",list);
		return skillsList;
	}

	/**
	 * 
	 * @param competencyDto
	 * @return
	 */

	public CompetencyDto editCompetency(CompetencyDto competencyDto) {

		log.info("CompetencyService : editCompetency() : {}", competencyDto);
        
		
		Competency competency = competencyRepository.getById(competencyDto.getId());
//		String entityBeforeEdit = auditTrailService.getJsonFromEntity(competency, Competency.class);

		List<CompetencyAttributeDto> list = competencyDto.getAttribute();
		
		if (list != null && !list.isEmpty()) {
			
			log.info("input attributes {}"+list.toString());
			
			
		    competency.setName(competencyDto.getName());
			
			
			List<CompetencyAttribute> attrlist = mapList(list, CompetencyAttribute.class);

				for (CompetencyAttribute attribute : attrlist) {
					attribute.setCompetency(competency);
				}
				
				
		
				competency.getAttribute().clear();
				competency.getAttribute().addAll(attrlist);
			
		}

		Competency newCompetency = competencyRepository.save(competency);

		log.info("CompetencyService : editCompetency(): success");
		//Audit Trail
//		String auditTrailUUID = UUID.randomUUID().toString();
//		String entityAfterEdit = auditTrailService.getJsonFromEntity(newCompetency, Competency.class);
//		auditTrailService.createAuditTrailForEntity(entityBeforeEdit, entityAfterEdit, Competency.class.getSimpleName(), competencyDto.getAuEmployeeId(), "", "/editCompetency", EntityModificationType.EditCompetency, auditTrailUUID);

		return modelMapper.map(newCompetency, CompetencyDto.class);

	}

	/**
	 * 
	 * @param <S>
	 * @param <T>
	 * @param source
	 * @param targetClass
	 * @return
	 */

	<S, T> List<T> mapList(List<S> source, Class<T> targetClass) {
		return source.stream().map(element -> modelMapper.map(element, targetClass)).collect(Collectors.toList());
	}
	
	/**
	 * 
	 * @param id
	 */
	

	public void deleteCompetency(Long id, String auEmployeeId) {

		Optional<Competency> competencyToDelete = competencyRepository.findById(id);

		if(competencyToDelete.isPresent()){
			competencyRepository.deleteById(id);
			log.info("CompetencyService : deleteCompetency(): success");

			//Audit Trail
			String auditTrailUUID = UUID.randomUUID().toString();
			auditTrailService.createAuditTrailForEntity(competencyToDelete.get(), null, Competency.class, auEmployeeId, "", "/deleteCompetency", EntityModificationType.DeleteCompetency, auditTrailUUID);
		}

	}
	
	/**
	 * 
	 * @param id
	 * @return
	 */
	public boolean checkCompetency(Long id) {

		return competencyRepository.existsById(id);
		
	}
	
  /**
   * 
   * @param name
   * @return
   */
	public boolean checkCompetency(String name) {
		log.info("CompetencyService :checkCompetency()");
		return competencyRepository.existsByName(name);
		
	}
    /**
     * 
     * @param id
     * @return
     */
	public List<AttributeListDto> getAllAttributesList(Long id) {
		log.info("CompetencyService :getAllAttributesList()");
	Competency competency=competencyRepository.getById(id);
		List<AttributeListDto> competencyAttributes=null;
	
			List<CompetencyAttribute> list=
			 competencyAttributeRepository.findAllByCompetency(competency);
			
			if(list!=null && !list.isEmpty())
			{
				
				competencyAttributes=mapList(list, AttributeListDto.class);
				
			}
			
			
		
		
		return competencyAttributes;
	}

   /**
    * 
    * @return
    */

	public List<String> getAllAttributeNames() {
		log.info("CompetencyService :getAllAttributeNames()");
       return competencyAttributeRepository.getAllNames();
          
		
	}

	/**
	 * 
	 * @return
	 */
	public List<String> getAllSkillNames() {
		log.info("CompetencyService :getAllSkillNames()");
		 return competencyRepository.getAllNames();
		
	}
	/**
	 * 
	 * New skill all new implementations
	 * */
	public boolean checkCompetencyNew(Long id) {

		return competency_newRepository.existsById(id);
		
	}
	public boolean checkCompetencyNew(String name,CommonStatus status) {
		log.info("CompetencyService :checkCompetency()");
		return competency_newRepository.existsByNameAndStatus(name,status);
		
	}
	public Competency_newDto getCompetencyById(Long id) {
		log.info("CompetencyService : getCompetency() :{} ",id);
		Optional<Competency_new> competency = competency_newRepository.findById(id);
		Competency_newDto dto = null;
		if (competency.isPresent()) {
			dto = modelMapper.map(competency.get(), Competency_newDto.class);
		}

		return dto;

	}
	public List<Competency_newDto> getAllActiveCompetency() {
		log.info("CompetencyService : getAllCompetency()");
		List<Competency_new> list = competency_newRepository.findAllByStatusOrderByCreatedOnDesc(CommonStatus.ACTIVE);
		
		List<Competency_newDto> skillsList = null;
		if (list != null && !list.isEmpty())
			{
			    
			     skillsList = mapList(list, Competency_newDto.class);
			}

		return skillsList;
	}
	public List<Competency_newDto> getAllInactiveCompetency() {
		log.info("CompetencyService : getAllCompetency()");
		List<Competency_new> list = competency_newRepository.findAllByStatusOrderByCreatedOnDesc(CommonStatus.INACTIVE);
		
		List<Competency_newDto> skillsList = null;
		if (list != null && !list.isEmpty())
			{
			    
			     skillsList = mapList(list, Competency_newDto.class);
			}

		return skillsList;
	}
	public Competency_newDto saveCompetencyNew(Competency_newDto competency_newDto) {
	log.info("CompetencyService : saveCompetency() :{} ", competency_newDto);

	String competencyType = CommonUtils.capitalizeStringRemoveSpace(competency_newDto.getCompetencyType());
	Competency_new competency_new=new Competency_new();
	competency_new = modelMapper.map(competency_newDto, Competency_new.class);
	competency_new.setName(competency_newDto.getName());
	competency_new.setCompetencyType(CompetencyType.valueOf(competencyType));
	competency_new.setCatagory(competency_newDto.getCatagory());
	competency_new.setStatus(CommonStatus.ACTIVE);
	Competency_new newCompetency=competency_newRepository.save(competency_new);
	
	log.info("CompetencyService : saveCompetencyNew(): success");
	//Audit Trail
	String auditTrailUUID = UUID.randomUUID().toString();
	auditTrailService.createAuditTrailForEntity(null, competency_new, Competency_new.class, competency_newDto.getAuEmployeeId(), "", "/createCompetency", EntityModificationType.CreateCompetency, auditTrailUUID );
	return modelMapper.map(newCompetency, Competency_newDto.class);

}
	public Competency_newDto editCompetencyNew(Competency_newDto competency_newDto) {

		log.info("CompetencyService : editCompetencyNew() : {}", competency_newDto);
        
		Competency_new competency_new = competency_newRepository.getById(competency_newDto.getId());
		String entityBeforeEdit = auditTrailService.getJsonFromEntity(competency_new, Competency_new.class);
		String competencyType = CommonUtils.capitalizeStringRemoveSpace(competency_newDto.getCompetencyType());
		competency_new.setName(competency_newDto.getName());
		competency_new.setCompetencyType(CompetencyType.valueOf(competencyType));
		competency_new.setCatagory(competency_newDto.getCatagory());
//		competency_new.setStatus(CommonStatus.ACTIVE);
		
		Competency_new newCompetency = competency_newRepository.save(competency_new);

		log.info("CompetencyService : editCompetency(): success");
		//Audit Trail
		String auditTrailUUID = UUID.randomUUID().toString();
		String entityAfterEdit = auditTrailService.getJsonFromEntity(newCompetency, Competency_new.class);
		auditTrailService.createAuditTrailForEntity(entityBeforeEdit, entityAfterEdit, Competency_new.class.getSimpleName(), competency_newDto.getAuEmployeeId(), "", "/editCompetency", EntityModificationType.EditCompetency, auditTrailUUID);

		return modelMapper.map(newCompetency, Competency_newDto.class);

	}
	public Competency_newDto reactiveCompetency(Competency_newDto competency_newDto) {

		log.info("CompetencyService : reactiveCompetencyNew() : {}", competency_newDto);
        
		Competency_new competency_new = competency_newRepository.getById(competency_newDto.getId());
		String entityBeforeEdit = auditTrailService.getJsonFromEntity(competency_new, Competency_new.class);
		competency_new.setStatus(CommonStatus.ACTIVE);
		
		Competency_new newCompetency = competency_newRepository.save(competency_new);

		log.info("CompetencyService : editCompetency(): success");
		//Audit Trail
		String auditTrailUUID = UUID.randomUUID().toString();
		String entityAfterEdit = auditTrailService.getJsonFromEntity(newCompetency, Competency_new.class);
		auditTrailService.createAuditTrailForEntity(entityBeforeEdit, entityAfterEdit, Competency_new.class.getSimpleName(), competency_newDto.getAuEmployeeId(), "", "/reactiveCompetency", EntityModificationType.EditCompetency, auditTrailUUID);

		return modelMapper.map(newCompetency, Competency_newDto.class);

	}
	public void deleteCompetencyNew(Long id, String auEmployeeId) {

		Competency_new competencyToDelete = competency_newRepository.getById(id);
		Optional<Competency_new> competencyOptional = competency_newRepository.findById(id);
		if(competencyOptional.isPresent()) {
			competencyToDelete.setStatus(CommonStatus.INACTIVE);           
			competency_newRepository.save(competencyToDelete);
			
		}
//			competency_newRepository.deleteById(id);
			log.info("CompetencyService : deleteCompetencyNew(): success");

			//Audit Trail
			String auditTrailUUID = UUID.randomUUID().toString();
			auditTrailService.createAuditTrailForEntity(competencyToDelete, 
					null, Competency_new.class, auEmployeeId, 
					"", "/deleteCompetency",
					EntityModificationType.DeleteCompetency, auditTrailUUID);

	}
	

}
