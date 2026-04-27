package com.poly.dao;
import com.poly.entity.Voucher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VoucherDAO extends JpaRepository<Voucher, String> {
}