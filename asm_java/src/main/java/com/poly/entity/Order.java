package com.poly.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

@Data
@Entity
@Table(name = "Orders")
public class Order implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    
    String address;

    // Thông tin khách vãng lai
    String fullname;
    String phone;
    
    // Trạng thái đơn hàng
    String status;

    // Lưu mã giảm giá
    @Column(name = "voucher_code")
    String voucherCode;

    // Mặc định giảm giá là 0 để tránh lỗi tính toán
    @Column(name = "discount_amount")
    Double discountAmount = 0.0;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "Createdate")
    Date createDate = new Date();

    @ManyToOne
    @JoinColumn(name = "Username")
    Account account;

    @JsonIgnore
    @OneToMany(mappedBy = "order", fetch = FetchType.EAGER)
    List<OrderDetail> orderDetails;
}