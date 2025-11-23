package com.oit.skillportal.entity;

import com.oit.skillportal.constants.EntityModificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table
public class AuditTrail {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(nullable = false)
    private Long auditTrailId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "modified_by", referencedColumnName = "id")
    private Employee employee;

    @Column(nullable = false)
    private String apiCalled;

    @Column(nullable = false)
    private String modifiedEntityName;

    @Column(columnDefinition = "TEXT")
    private String entityBeforeModification;

    @Column(columnDefinition = "TEXT")
    private String entityAfterModification;

    @Enumerated(EnumType.STRING)
    private EntityModificationType modificationType;

    private String remark;

    @CreationTimestamp
    @Column(updatable = false)
    private Date createdOn;

    private String transactionId;

}
