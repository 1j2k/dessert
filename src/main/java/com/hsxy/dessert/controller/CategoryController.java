package com.hsxy.dessert.controller;

import com.hsxy.dessert.entity.Category;
import com.hsxy.dessert.Util.Result;
import com.hsxy.dessert.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/category")
public class CategoryController {

    // 优化1：构造器注入（替代@Autowired，更符合Spring规范）
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // 优化2：显式指定泛型 Result<List<Category>>
    @GetMapping
    public Result<List<Category>> list() {
        List<Category> list = categoryService.getAll();
        return Result.success(list);
    }

    // 优化2：无返回数据时指定泛型 Result<Void>
    @PostMapping
    public Result<Void> add(@RequestBody Category category) {
        int row = categoryService.save(category);
        return row > 0 ? Result.success() : Result.error("新增失败");
    }

    // 优化2：无返回数据时指定泛型 Result<Void>
    @PutMapping
    public Result<Void> update(@RequestBody Category category) {
        int row = categoryService.edit(category);
        return row > 0 ? Result.success() : Result.error("编辑失败");
    }

    // 优化2：显式指定泛型 Result<Category>
    @GetMapping("/{id}")
    public Result<Category> get(@PathVariable Integer id) {
        Category category = categoryService.get(id);
        return category != null ? Result.success(category) : Result.error("分类不存在");
    }

    // 优化2：无返回数据时指定泛型 Result<Void>
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        int row = categoryService.remove(id);
        return row > 0 ? Result.success() : Result.error("删除失败");
    }
}