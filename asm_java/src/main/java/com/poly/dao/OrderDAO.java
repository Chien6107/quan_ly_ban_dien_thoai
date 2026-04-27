package com.poly.dao;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.poly.entity.Order;

public interface OrderDAO extends JpaRepository<Order, Long> {
    
    // Tìm đơn hàng theo tài khoản
    @Query("SELECT o FROM Order o WHERE o.account.username=?1")
    List<Order> findByUsername(String username);

    // Tính tổng doanh thu theo tháng (Dùng cho Admin)
    @Query("SELECT SUM(d.price * d.quantity) FROM OrderDetail d WHERE MONTH(d.order.createDate) = ?1 AND YEAR(d.order.createDate) = ?2")
    Double getRevenueByMonthYear(int month, int year);
}