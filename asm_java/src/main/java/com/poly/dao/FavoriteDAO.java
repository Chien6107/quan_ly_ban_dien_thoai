package com.poly.dao;

import com.poly.entity.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface FavoriteDAO extends JpaRepository<Favorite, Long> {
    
    // Kiểm tra xem user đã thả tim sản phẩm này chưa
    @Query("SELECT f FROM Favorite f WHERE f.account.username = ?1 AND f.product.id = ?2")
    Favorite findByUsernameAndProductId(String username, Integer productId);

    // Lấy danh sách sản phẩm yêu thích của 1 tài khoản
    @Query("SELECT f FROM Favorite f WHERE f.account.username = ?1 ORDER BY f.likeDate DESC")
    List<Favorite> findByAccountUsername(String username);
}