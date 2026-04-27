package com.vlu.kidclothing.controller.user;

import com.vlu.kidclothing.entity.Product;
import com.vlu.kidclothing.entity.Review;
import com.vlu.kidclothing.entity.User;
import com.vlu.kidclothing.repository.UserRepository;
import com.vlu.kidclothing.service.ProductService;
import com.vlu.kidclothing.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.security.Principal;
import java.time.LocalDateTime;

@Controller
public class ReviewController {
    @Autowired private ReviewService reviewService;
    @Autowired private ProductService productService;
    @Autowired private UserRepository userRepository;

    @PostMapping("/review/add")
    public String addReview(@RequestParam("productId") Integer productId,
                            @RequestParam("rating") int rating,
                            @RequestParam("comment") String comment,
                            Principal principal) {
        if (principal == null) return "redirect:/login";

        String username = principal.getName();
        if (principal instanceof org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken) {
            org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken oauthToken = 
                (org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken) principal;
            String email = oauthToken.getPrincipal().getAttribute("email");
            if (email != null) username = email;
        }

        User user = userRepository.findByUsername(username).orElse(null);
        Product product = productService.getProductById(productId);

        if (user != null && product != null && !comment.trim().isEmpty()) {
            Review review = new Review();
            review.setProduct(product);
            review.setUser(user);
            review.setRating(rating);
            review.setComment(comment.trim());
            review.setCreatedAt(LocalDateTime.now());
            reviewService.saveReview(review);
        }
        return "redirect:/product/" + productId;
    }
}