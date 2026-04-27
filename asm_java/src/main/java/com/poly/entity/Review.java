package com.poly.entity;

import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Date;

@SuppressWarnings("serial")
@Getter
@Setter
@Entity
@Table(name = "Reviews")
public class Review implements Serializable {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Integer rating; 
    
    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String comment;
    
    @Temporal(TemporalType.TIMESTAMP) // Sửa thành TIMESTAMP để lưu cả giờ phút
    private Date createDate = new Date();
    
    // THÊM MỚI: Trạng thái duyệt (Mặc định false: Chờ duyệt)
    @Column(name = "is_approved")
    private Boolean isApproved = false;
    
    @ManyToOne
    @JoinColumn(name = "Username")
    private Account account; 
    
    @ManyToOne
    @JoinColumn(name = "ProductId")
    private Product product; 
}