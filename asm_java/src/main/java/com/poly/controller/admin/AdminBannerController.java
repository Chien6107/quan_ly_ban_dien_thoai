package com.poly.controller.admin;

import com.poly.dao.BannerDAO;
import com.poly.entity.Banner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Controller
@RequestMapping("/admin/banners")
public class AdminBannerController {

    @Autowired
    BannerDAO bannerDAO;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("banners", bannerDAO.findAll());
        model.addAttribute("banner", new Banner());
        return "admin/banner/list";
    }
    @PostMapping("/save")
    public String save(Banner banner, 
                      @RequestParam("photo_file") MultipartFile file,
                      @RequestParam(value = "image_url", required = false) String imageUrl) {
        try {
            if (imageUrl != null && !imageUrl.isBlank()) {
                banner.setImage(imageUrl);
            } else if (!file.isEmpty()) {
                // 1. Tạo tên file duy nhất
                String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
                
                // 2. Đường dẫn lưu file vật lý (ngoài project)
                String dir = System.getProperty("user.dir") + "/uploads/banners/";
                File uploadDir = new File(dir);
                if (!uploadDir.exists()) uploadDir.mkdirs();
                
                // 3. Chép file vào thư mục vật lý
                Path path = Paths.get(dir + fileName);
                Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
                
                // 4. Lưu đường dẫn ảo vào database
                banner.setImage("/uploads/banners/" + fileName);
            } else if (banner.getId() != null) {
                Banner old = bannerDAO.findById(banner.getId()).orElse(null);
                if(old != null) banner.setImage(old.getImage());
            }
            bannerDAO.save(banner);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "redirect:/admin/banners";
    }
    @GetMapping("/edit/{id}")
    public String edit(Model model, @PathVariable("id") Integer id) {
        model.addAttribute("banners", bannerDAO.findAll());
        model.addAttribute("banner", bannerDAO.findById(id).orElse(new Banner()));
        return "admin/banner/list";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable("id") Integer id) {
        bannerDAO.deleteById(id);
        return "redirect:/admin/banners";
    }
}