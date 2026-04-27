package com.vlu.kidclothing.controller.user;

import com.vlu.kidclothing.entity.Category;
import com.vlu.kidclothing.entity.Product;
import com.vlu.kidclothing.service.CategoryService;
import com.vlu.kidclothing.service.ProductService;
import com.vlu.kidclothing.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.data.domain.Page;

import java.util.List;
import com.vlu.kidclothing.entity.Review;

@Controller
public class HomeController {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ProductService productService;

    @Autowired
    private ReviewService reviewService;

    // Hàm này chạy ngầm: Tự động tải danh sách Danh Mục vào mọi trang HTML
    // để hiển thị thanh Menu ngang (Trang chủ, Bé Trai, Bé Gái...)
    @ModelAttribute("menuCategories")
    public List<Category> getMenuCategories() {
        return categoryService.getAllCategories();
    }

    // 1. TRANG CHỦ (index.html)
    @GetMapping("/")
    public String home(@RequestParam(value = "page", defaultValue = "1") int page, Model model) {
        // Lấy 4 sản phẩm mới nhất và 4 sản phẩm bán chạy nhất cho 2 hàng đầu tiên
        model.addAttribute("latestProducts", productService.getLatestProducts(4));
        model.addAttribute("bestSellerProducts", productService.getLatestProducts(4));

        int pageSize = 20; // Hiển thị 10 hàng (40 sản phẩm) trên 1 trang
        Page<Product> pageInfo = productService.getPaginatedAllProducts(page, pageSize, "newest");
        
        model.addAttribute("newProducts", pageInfo.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", pageInfo.getTotalPages());
        model.addAttribute("totalItems", pageInfo.getTotalElements());
        model.addAttribute("pageSize", pageSize);
        // Đường dẫn gốc dùng cho các nút phân trang
        model.addAttribute("baseUrl", "/");
        
        return "user/index";
    }

    // 2. TRANG DANH MỤC SẢN PHẨM (shop.html) - Đã fix lỗi gạch chân menu
    @GetMapping("/category/{id}")
    public String categoryProducts(@PathVariable("id") Integer id, 
                                   @RequestParam(value = "sort", required = false, defaultValue = "newest") String sort, 
                                   @RequestParam(value = "page", defaultValue = "1") int page,
                                   Model model) {
        Category category = categoryService.getById(id);

        if (category != null) {
            model.addAttribute("pageTitle", category.getName());

            // --- DÒNG QUAN TRỌNG NHẤT ---
            // Truyền đối tượng category hiện tại ra giao diện HTML
            // HTML sẽ lấy ID này so sánh với ID của Menu để vẽ gạch chân màu hồng
            model.addAttribute("category", category);
        }

        int pageSize = 40; // Hiển thị 10 hàng (40 sản phẩm) trên 1 trang
        Page<Product> pageInfo = productService.getPaginatedProductsByCategory(id, page, pageSize, sort);

        model.addAttribute("products", pageInfo.getContent());
        model.addAttribute("sort", sort);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", pageInfo.getTotalPages());
        model.addAttribute("totalItems", pageInfo.getTotalElements());
        model.addAttribute("pageSize", pageSize);
        model.addAttribute("baseUrl", "/category/" + id);

        return "user/shop";
    }

    // 3. TRANG TÌM KIẾM
    @GetMapping("/search")
    public String searchProducts(@RequestParam(value = "keyword", required = false) String keyword, 
                                 @RequestParam(value = "sort", required = false, defaultValue = "newest") String sort, 
                                 @RequestParam(value = "page", defaultValue = "1") int page,
                                 Model model) {
        int pageSize = 40; // Hiển thị 10 hàng (40 sản phẩm) trên 1 trang
        Page<Product> pageInfo;

        if (keyword != null && !keyword.trim().isEmpty()) {
            pageInfo = productService.getPaginatedSearchProducts(keyword, page, pageSize, sort);
            model.addAttribute("pageTitle", "Kết quả tìm kiếm cho: '" + keyword + "'");
            model.addAttribute("keyword", keyword);
        } else {
            pageInfo = productService.getPaginatedAllProducts(page, pageSize, sort);
            model.addAttribute("pageTitle", "Tất cả sản phẩm");
        }

        model.addAttribute("products", pageInfo.getContent());
        model.addAttribute("sort", sort);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", pageInfo.getTotalPages());
        model.addAttribute("totalItems", pageInfo.getTotalElements());
        model.addAttribute("pageSize", pageSize);
        model.addAttribute("baseUrl", "/search");

        // Dùng chung giao diện shop.html để hiển thị kết quả tìm kiếm cho đồng bộ
        return "user/shop";
    }

    // 4. TRANG CHI TIẾT SẢN PHẨM (FIX LỖI 404 KHI BẤM VÀO SẢN PHẨM Ở ĐÂY)
    @GetMapping("/product/{id}")
    public String productDetail(@PathVariable("id") Integer id, Model model) {
        Product product = productService.getProductById(id);

        // Nếu nhập ID tầm bậy không có thật, đẩy về trang chủ
        if (product == null) {
            return "redirect:/";
        }

        // Lấy 4 sản phẩm liên quan (cùng danh mục, trừ sản phẩm hiện tại)
        List<Product> relatedProducts = productService.getRelatedProducts(product.getCategory().getId(), id, 4);

        // Tính toán điểm đánh giá trung bình
        List<Review> reviews = reviewService.getReviewsByProduct(id);
        double averageRating = 0.0;
        if (!reviews.isEmpty()) {
            double sum = reviews.stream().mapToDouble(Review::getRating).sum();
            averageRating = sum / reviews.size();
        }

        // Gửi dữ liệu sản phẩm ra HTML
        model.addAttribute("product", product);
        model.addAttribute("relatedProducts", relatedProducts);
        model.addAttribute("reviews", reviews);
        model.addAttribute("averageRating", averageRating);
        model.addAttribute("totalReviews", reviews.size());
        
        return "user/detail";
    }
}