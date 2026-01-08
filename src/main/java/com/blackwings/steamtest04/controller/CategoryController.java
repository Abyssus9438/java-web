package com.blackwings.steamtest04.controller;

import com.blackwings.steamtest04.entity.Category;
import com.blackwings.steamtest04.entity.Product;
import com.blackwings.steamtest04.entity.Game;
import com.blackwings.steamtest04.service.CategoryService;
import com.blackwings.steamtest04.service.ProductService;
import com.blackwings.steamtest04.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class CategoryController {
    @Autowired
    CategoryService categoryService;
    @Autowired
    ProductService productService;
    @Autowired
    GameService gameService;

    @GetMapping("/get_all_category")
    @ResponseBody
    public List<Category> getAllCategory() {
        return categoryService.findAllCategory();
    }

    @GetMapping("/category/{category_id}")
    public String categoryDetailPage(@PathVariable("category_id") Integer categoryId, Model model) {
        try {
            // 获取分类信息
            Category category = categoryService.findCategoryById(categoryId);
            if (category == null) {
                return "redirect:/"; // 分类不存在，跳回首页
            }

            // 获取该分类下的所有product
            List<Product> products = productService.selectProductByCategoryId(categoryId);

            model.addAttribute("category", category);
            model.addAttribute("products", products);

            return "category";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/";
        }
    }

    @GetMapping("/api/category/{categoryId}")
    @ResponseBody
    public Map<String, Object> apiCategoryDetailPage(@PathVariable("categoryId") Integer categoryId) {
        Map<String, Object> result = new HashMap<>();
        try {
            Category category = categoryService.findCategoryById(categoryId);
            if (category != null) {
                result.put("success", true);
                result.put("category", category);
            } else {
                result.put("success", false);
                result.put("message", "分类不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "服务器错误");
        }
        return result;
    }

    @GetMapping("/api/category/{categoryId}/subcategories")
    @ResponseBody
    public Map<String, Object> getSubcategories(@PathVariable("categoryId") Integer categoryId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Product> products = productService.selectProductByCategoryId(categoryId);
            result.put("success", true);
            result.put("subcategories", products);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取小类失败");
        }
        return result;
    }

    @GetMapping("/api/category/{categoryId}/games")
    @ResponseBody
    public Map<String, Object> getCategoryGames(@PathVariable("categoryId") Integer categoryId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Game> games = gameService.selectGamesByCategoryId(categoryId);
            result.put("success", true);
            result.put("games", games);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取游戏列表失败");
        }
        return result;
    }

    @GetMapping("/api/subcategory/{subcategoryId}/games")
    @ResponseBody
    public Map<String, Object> getSubcategoryGames(@PathVariable("subcategoryId") Integer subcategoryId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Game> games = gameService.selectGamesByProductId(subcategoryId);
            result.put("success", true);
            result.put("games", games);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取游戏列表失败");
        }
        return result;
    }
}