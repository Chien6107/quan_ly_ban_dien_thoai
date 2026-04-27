package com.poly.entity;

import java.io.Serializable;
import java.util.Date;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@SuppressWarnings("serial")
@Getter
@Setter
@Entity
@Table(name = "Favorites", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"Username", "ProductId"})
})
public class Favorite implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "\"Username\"") // Thêm ngoặc kép để ép tên chính xác
    private Account account;

    @ManyToOne
    @JoinColumn(name = "\"ProductId\"") // Thêm ngoặc kép
    private Product product;

    @Temporal(TemporalType.DATE)
    @Column(name = "\"LikeDate\"") // Thêm ngoặc kép
    private Date likeDate = new Date();
}