package com.oit.skillportal.service;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.HttpMethod;
import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.GeneratePresignedUrlRequest;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectInputStream;
import com.amazonaws.util.IOUtils;
import com.oit.skillportal.config.AwsS3Config;
import com.oit.skillportal.entity.Employee;
import com.oit.skillportal.repository.EmployeeRepository;
import com.oit.skillportal.utility.CommonUtils;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Instant;


import org.apache.poi.hwpf.usermodel.Paragraph;
import org.apache.poi.hwpf.usermodel.Range;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.docx4j.Docx4J;
import org.docx4j.Docx4jProperties;
import org.docx4j.convert.out.html.AbstractHtmlExporter;
import org.docx4j.openpackaging.packages.WordprocessingMLPackage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

@Component
@Slf4j
@AllArgsConstructor
@NoArgsConstructor
public class UploadService {
	@Autowired
	EmployeeRepository employeeRepository;

	@Autowired
	private AwsS3Config awsS3Config;

	@Autowired
	private SendEmailService emailService;

	@Value("${application.name.aws.upload}")
	private String applicationName;

	@Value("${aws.s3.bucketName}")
	private String bucketName;
	
	@Value("${spring.servlet.multipart.max-request-size}")
	private String multipartSize;

	
	public static final String RESUME_FOLDER="/resume/";
	public static final String IMAGES_FOLDER="/profileimg/";



    /**
	 * 
	 * @param suffix
	 * @param multipartFile
	 * @return
	 */

	public String uploadPofileImage(String suffix, MultipartFile multipartFile) {
		log.info("UploadService  : uploadPofileImage ()");
		String url = "";
		File file=null;
		try {
			 file = convertMultiPartToFile(multipartFile);
			String directory = applicationName + IMAGES_FOLDER;

			String fileName = directory + multipartFile.getOriginalFilename().replace(" ", "_");

			url = uploadFileTos3bucket(fileName, file);

			
		} catch (Exception e) {
			log.error("Something went wrong while uploading file to S3: Exception={}, Message={}",
					e.getClass().getName(), e.getMessage());
		}
		finally {
			 if (file!=null )
	               log.info("File deleted Successfully {} ",file.delete());
	            else
	               log.error("File failure of deletion ");

		}
		

		return url;
	}

	/**
	 * 
	 * @param suffix
	 * @param multipartFile
	 * @return
	 */
	public String uploadResume(String suffix, MultipartFile multipartFile) {

		String url = "";
		File file = null;
		try {
			Long filesize=((multipartFile.getSize())/1048576);
			String filesizeString=filesize.toString()+"MB";
			file = convertMultiPartToFile(multipartFile);
			if(multipartSize.compareTo(filesizeString)<0||multipartSize.compareTo(filesizeString)==0||multipartSize.compareTo(filesizeString)>0) { 
			
			file = convertMultiPartToFile(multipartFile);
			String directory = applicationName + RESUME_FOLDER;

			String fileName = directory + multipartFile.getOriginalFilename().replace(" ", "_");

			url = uploadFileTos3bucket(fileName, file);
			}else {
				System.out.println("File too Large : max size "+multipartSize);
			}

		}

		catch (Exception e) {
			log.error("Something went wrong while uploading file to S3: Exception={}, Message={}",
					e.getClass().getName(), e.getMessage());
		} finally {
			    		
			 if (file!=null )
	               log.info("File deleted Successfully {}" ,file.delete());
	            else
	               log.error("File failure of deletion " );

		}

		return url;
	}

	/**
	 * 
	 * @param file
	 * @return
	 * @throws IOException
	 */
	private File convertMultiPartToFile(MultipartFile file) throws IOException {
		
		if (file != null) {
			File convertedFile = new File(file.getOriginalFilename());
			try (
			
			FileOutputStream fos = new FileOutputStream(convertedFile);
					){
				
			
			fos.write(file.getBytes());
			
		   }
			
			
			return convertedFile;
		}
		throw new IllegalArgumentException("file or fileName cannot be null");
	}
	
	


	/**
	 * 
	 * @param suffix
	 * @return
	 */
	public String generateFileNameRandom(String suffix) {
		return CommonUtils.getUUID() + suffix;
	}

	/**
	 * 
	 * @param fileName
	 * @param file
	 * @return
	 */
	private String uploadFileTos3bucket(String fileName, File file) {
		log.info("UploadService : uploadFileTos3bucket() 1");
		String url = "";

		AmazonS3 s3client = awsS3Config.generateS3client();

		try {
			log.info("UploadService : uploadFileTos3bucket() 2");
			s3client.putObject(bucketName, fileName, file);
			log.info("UploadService : uploadFileTos3bucket() 3");
			url = s3client.getUrl(bucketName, fileName).toString();
			log.info(">>>>>>>>>uploaded at >>>>>>>>>>>>", url);
		} catch (AmazonServiceException oe) {
			log.error("Error Message:Aws " + oe.fillInStackTrace());

		} catch (SdkClientException ce) {
			log.error("Error Message: sdk " + ce.fillInStackTrace());

		} catch (Throwable e) {
			log.error("Caught Exception:" + e.fillInStackTrace());

		} finally {

			s3client.shutdown();
		}

		return url;
	}

	/**
	 * 
	 * @param fileName
	 * @return
	 */

	public byte[] downloadResume(String fileName) {
		log.info("UploadService : downloadResume()");
		String key = applicationName + RESUME_FOLDER + fileName;
		AmazonS3 s3client = awsS3Config.generateS3client();
		S3Object s3Object = s3client.getObject(bucketName, key);
		S3ObjectInputStream inputStream = s3Object.getObjectContent();
		try {
			return IOUtils.toByteArray(inputStream);
		} catch (IOException e) {
			log.error("UploadService : downloadResume() :error", e.fillInStackTrace());
		}
		return "".getBytes();
	}
	
	/**
	 * 
	 * @param fileName
	 * @return
	 */
	
	public byte[] downloadImage(String fileName) {
		log.info("UploadService : downloadImage()");
		String key = applicationName + IMAGES_FOLDER + fileName;

		AmazonS3 s3client = awsS3Config.generateS3client();
		S3Object s3Object = s3client.getObject(bucketName, key);
		S3ObjectInputStream inputStream = s3Object.getObjectContent();
		try {
			return IOUtils.toByteArray(inputStream);
			
		} catch (IOException e) {
			log.error("UploadService : downloadImage() :error", e.fillInStackTrace());
		}
		return "".getBytes();
	}
	
	
	

	/**
	 * 
	 */
	public String getPofileImageURL(String fileName) {

		String objectKey = applicationName + IMAGES_FOLDER + fileName;
		java.util.Date expiration = new java.util.Date();
		long expTimeMillis = Instant.now().toEpochMilli();
		expTimeMillis += 1000 * 60 * 60 * 30;
		expiration.setTime(expTimeMillis);

		AmazonS3 s3client = awsS3Config.generateS3client();

		GeneratePresignedUrlRequest generatePresignedUrlRequest = new GeneratePresignedUrlRequest(bucketName, objectKey)
				.withMethod(HttpMethod.GET).withExpiration(expiration);
		URL url = s3client.generatePresignedUrl(generatePresignedUrlRequest);

		return url.toString();
	}

	/**
	 * 
	 * @param fileName
	 * @return
	 */
	public String deleteResume(String fileName) {
		log.info("UploadService : deleteResume()");
		String key = applicationName + RESUME_FOLDER + fileName;
		AmazonS3 s3client = awsS3Config.generateS3client();
		s3client.deleteObject(bucketName, key);
		return fileName + " deleted.";
	}

	/**
	 * 
	 * @param fileName
	 * @return
	 */

	public String deleteImage(String fileName) {
		log.info("UploadService : deleteImage()");
		String key = applicationName + IMAGES_FOLDER + fileName;
		AmazonS3 s3client = awsS3Config.generateS3client();
		s3client.deleteObject(bucketName, key);
		return fileName + " deleted.";
	}


	public byte[] convertDocToPdf(byte[] fileBytes, String fileName) {
		log.info("UploadService : convertDocToPdf()");
		File tempDocFile = null;

		try {

			String ext = fileName.toLowerCase().endsWith(".docx") ? ".docx" : ".doc";
			tempDocFile = File.createTempFile("resume-", ext);

			try (FileOutputStream fos = new FileOutputStream(tempDocFile)) {
				fos.write(fileBytes);
			}

			byte[] docxBytes;

			if (".doc".equals(ext)) {
				// Convert .doc to .docx
				try (HWPFDocument doc = new HWPFDocument(new FileInputStream(tempDocFile))) {
					XWPFDocument xwpfDocument = new XWPFDocument();
					Range range = doc.getRange();

					for (int i = 0; i < range.numParagraphs(); i++) {
						Paragraph para = range.getParagraph(i);
						XWPFParagraph newPara = xwpfDocument.createParagraph();
						XWPFRun run = newPara.createRun();
						run.setText(para.text().replaceAll("\r", "").trim());
					}

					ByteArrayOutputStream out = new ByteArrayOutputStream();
					xwpfDocument.write(out);
					xwpfDocument.close();

					docxBytes = out.toByteArray();
				}
			} else {
				// For .docx, read directly
				docxBytes = Files.readAllBytes(tempDocFile.toPath());
			}

			WordprocessingMLPackage wordMLPackage = WordprocessingMLPackage.load(new ByteArrayInputStream(docxBytes));

			// Set WordMLPackage to HtmlSettings
			AbstractHtmlExporter.HtmlSettings htmlSettings = new AbstractHtmlExporter.HtmlSettings();
			htmlSettings.setWmlPackage(wordMLPackage);

			ByteArrayOutputStream htmlOutStream = new ByteArrayOutputStream();
			Docx4jProperties.setProperty("docx4j.Convert.Out.HTML.OutputMethodXML", true);

			Docx4J.toHTML(htmlSettings, htmlOutStream, Docx4J.FLAG_EXPORT_PREFER_XSL);
			String htmlContent = htmlOutStream.toString(StandardCharsets.UTF_8);

			// Convert HTML to PDF
			ByteArrayOutputStream pdfOut = new ByteArrayOutputStream();
			PdfRendererBuilder builder = new PdfRendererBuilder();
			builder.useFastMode();
			builder.withHtmlContent(htmlContent, null);
			builder.toStream(pdfOut);
			builder.run();

			return pdfOut.toByteArray();

		} catch (Exception e) {
			log.error("Error converting file to PDF: {}", fileName, e);
			return null;
		} finally {
			if (tempDocFile != null && tempDocFile.exists()) {
				boolean deleted = tempDocFile.delete();
				if (!deleted) {
					log.warn("Failed to delete temp file: {}", tempDocFile.getAbsolutePath());
				}
			}
		}
	}


// email scheduler logic
	public void processResumeReminderCycle() {
		log.info("UploadService : processResumeReminderCycle()");
		List<Employee> employees = employeeRepository.findAll();
		LocalDate today = LocalDate.now();

		for (Employee emp : employees) {
			LocalDate lastUpload = (emp.getUpdateDate() != null)
					? emp.getUpdateDate().toLocalDate()
					: null;

			LocalDate lastReminder = (emp.getLastResumeReminderSentDate() != null)
					? emp.getLastResumeReminderSentDate().toLocalDate()
					: null;

			long daysSinceUpload = (lastUpload != null)
					? ChronoUnit.DAYS.between(lastUpload, today)
					: Long.MAX_VALUE;

			if (daysSinceUpload >= 180) {
				long daysSinceReminder = (lastReminder != null)
						? ChronoUnit.DAYS.between(lastReminder, today)
						: Long.MAX_VALUE;

				boolean isFirstReminder = lastReminder == null || (lastUpload != null && lastReminder.isBefore(lastUpload));

				if (isFirstReminder) {
					try {
						log.info("Sending FIRST reminder. EmployeeId={} Email={}", emp.getEmployeeId(), emp.getEmail());
						emailService.sendResumeReminderEmail(emp, false); // false = first reminder
						emp.setLastResumeReminderSentDate(LocalDateTime.now());
						employeeRepository.save(emp);
					} catch (Exception ex) {
						log.error("Failed to send FIRST reminder. EmployeeId={} Email={} Error={}",
								emp.getEmployeeId(), emp.getEmail(), ex.getMessage(), ex);
					}
				} else if (daysSinceReminder >= 3) {
					try {
						log.info("Sending RE reminder. EmployeeId={} Email={}", emp.getEmployeeId(), emp.getEmail());
						emailService.sendResumeReminderEmail(emp, true); // true = re-reminder
						emp.setLastResumeReminderSentDate(LocalDateTime.now());
						employeeRepository.save(emp);
					} catch (Exception ex) {
						log.error("Failed to send RE reminder. EmployeeId={} Email={} Error={}",
								emp.getEmployeeId(), emp.getEmail(), ex.getMessage(), ex);
					}
				} else {
					log.debug("Skipping. EmployeeId={} Email={} Reminder sent {} days ago (wait 3 days)",
							emp.getEmployeeId(), emp.getEmail(), daysSinceReminder);
				}
			} else {
				log.debug("Skipping. EmployeeId={} Email={} Resume uploaded {} days ago (wait 180 days)",
						emp.getEmployeeId(), emp.getEmail(), daysSinceUpload);
			}
		}
	}

}

