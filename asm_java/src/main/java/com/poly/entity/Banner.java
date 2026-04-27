package com.poly.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.io.Serializable;

@SuppressWarnings("serial")
@Data
@Entity
@Table(name = "Banners")
public class Banner implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    private String image; // Tên file ảnh
    
    private String link; // Link để khi khách bấm vào banner sẽ chuyển hướng tới (Ví dụ: /product/detail/1)
    
    private Boolean active = true; // Bật/tắt hiển thị trên trang chủ
}