package com.poly.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Date;

@SuppressWarnings("serial")
@Data
@Entity
@Table(name = "SupportMessages")
public class SupportMessage implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Lưu username của người gửi (Khách hoặc 'ADMIN')
    private String sender; 
    
    // Lưu username của người nhận (Khách hoặc 'ADMIN')
    private String receiver; 
    
    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String content;
    
    @Temporal(TemporalType.TIMESTAMP)
    private Date sendTime = new Date();
}