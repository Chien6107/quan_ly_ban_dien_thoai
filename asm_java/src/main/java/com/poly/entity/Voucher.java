package com.poly.entity;

import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.*;
import java.io.Serializable;

@SuppressWarnings("serial")
@Getter
@Setter
@Entity
@Table(name = "Vouchers")
public class Voucher implements Serializable {
    
    @Id
    @Column(length = 50)
    private String code; 
    
    private Double discountAmount; 
    
    @Column(columnDefinition = "NVARCHAR(255)")
    private String description; 
    
    @Column(length = 50)
    private String iconClass; 
    
    @Column(length = 50)
    private String colorClass; 
}