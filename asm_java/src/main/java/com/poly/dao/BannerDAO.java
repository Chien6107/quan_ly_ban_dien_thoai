package com.poly.dao;

import com.poly.entity.Banner;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BannerDAO extends JpaRepository<Banner, Integer> {
    // Hàm này giúp lấy ra những banner đang được đánh dấu là "Hiển thị" (active = true)
    List<Banner> findByActiveTrue();
}