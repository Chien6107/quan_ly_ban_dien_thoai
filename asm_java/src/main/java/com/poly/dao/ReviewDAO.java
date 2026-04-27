package com.poly.dao;
import com.poly.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ReviewDAO extends JpaRepository<Review, Long> {
    
    // Lấy 3 đánh giá tốt nhất (5 sao) VÀ ĐÃ DUYỆT để hiển thị nổi bật ở trang chủ
    @Query(value = "SELECT TOP 3 * FROM Reviews WHERE rating = 5 AND is_approved = 1 ORDER BY createDate DESC", nativeQuery = true)
    List<Review> findTopReviews();
    
    // Lấy các bình luận ĐÃ ĐƯỢC DUYỆT của 1 sản phẩm cụ thể
    @Query("SELECT r FROM Review r WHERE r.product.id = ?1 AND r.isApproved = true ORDER BY r.createDate DESC")
    List<Review> findApprovedByProductId(Integer productId);
    
    // Lấy tất cả bình luận cho Admin xem, mới nhất xếp trước
    List<Review> findAllByOrderByCreateDateDesc();
}