package com.oit.skillportal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.oit.skillportal.entity.Notification;
import com.oit.skillportal.entity.User;



@Repository
public interface NotificationRepository  extends JpaRepository<Notification,Long>{
	
	

}

