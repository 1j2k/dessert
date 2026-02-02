package com.hsxy.dessert.controller;

import com.hsxy.dessert.entity.Dessert;
import com.hsxy.dessert.entity.DessertDetail;
import com.hsxy.dessert.entity.PageBean;
import com.hsxy.dessert.Util.Result;
import com.hsxy.dessert.entity.SearchCondition;
import com.hsxy.dessert.service.DessertService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 甜点控制器（新增跨域、权限注解，解决401问题 + ID补零格式化图片名称）
 */
@RestController
@RequestMapping("/api/dessert")
@CrossOrigin(origins = "http://localhost:8081", allowCredentials = "true") // 允许前端跨域请求
public class DessertController {

    // 手动创建日志对象（替代Lombok的@Slf4j）
    private static final Logger log = LoggerFactory.getLogger(DessertController.class);

    @Autowired
    private DessertService dessertService;

    // 统一图片存储路径（全项目唯一，指向前端public/photo）
    private static final String BASE_PHOTO_PATH = "E:/dessert/dessert-vue/public/photo/";
    private static final String PHOTO_URL_PREFIX = "/photo/";
    // 日期格式化器（线程不安全，局部使用）
    private static final String DATE_FORMAT = "yyyy-MM-dd";

    // ========== 新增：ID补零格式化工具方法 ==========
    /**
     * 甜点ID补零格式化（三位数，不足补0：49→049，5→005，123→123）
     * @param id 甜点ID
     * @return 补零后的字符串ID
     */
    private String formatDessertId(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("甜点ID不能为空");
        }
        // %03d 表示：三位数，不足补0（如需四位数则改为%04d）
        return String.format("%03d", id);
    }

    // 分页查询（保留原有逻辑）
    @GetMapping
    @PreAuthorize("hasRole('admin')") // 权限注解：仅admin可访问
    public Result<PageBean<DessertDetail>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            SearchCondition condition) {
        PageBean<DessertDetail> pageBean = dessertService.page(pageNum, pageSize, condition);
        log.info("甜点列表接口返回 - 总条数：{}，列表数据：{}", pageBean.getTotal(), pageBean.getList());
        return Result.success(pageBean);
    }

    // 日期转换工具方法（String -> Date）
    private Date parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT);
            sdf.setLenient(false); // 严格校验日期格式
            return sdf.parse(dateStr);
        } catch (Exception e) {
            log.error("日期转换失败，输入格式：{}，错误信息：{}", dateStr, e.getMessage());
            throw new IllegalArgumentException("日期格式错误，必须为" + DATE_FORMAT + "格式");
        }
    }

    // 新增甜点：基于甜点ID生成唯一图片名 + 日期转换（修改图片名称生成逻辑）
    @PostMapping
    @PreAuthorize("hasRole('admin')") // 权限注解：仅admin可新增
    public Result<String> save(
            @RequestParam("name") String name,
            @RequestParam("price") Double price,
            @RequestParam("descp") String descp,
            @RequestParam("releaseDate") String releaseDate,
            @RequestParam("catId") Integer catId,
            @RequestParam(value = "photo", required = false) MultipartFile photo) {

        // 参数前置校验
        if (name == null || name.trim().isEmpty()) {
            return Result.error("甜点名称不能为空");
        }
        if (price == null || price < 0) {
            return Result.error("价格必须大于等于0");
        }
        if (catId == null) {
            return Result.error("分类ID不能为空");
        }

        // 构建Dessert对象（处理日期转换）
        Dessert dessert = new Dessert();
        dessert.setName(name.trim());
        dessert.setPrice(price);
        dessert.setDescp(descp == null ? "" : descp.trim());
        try {
            dessert.setReleaseDate(parseDate(releaseDate)); // 转换为Date类型
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
        dessert.setCatId(catId);

        int rows = dessertService.save(dessert);
        if (rows <= 0) {
            return Result.error("新增甜点失败");
        }

        Integer dessertId = dessert.getId(); // save后获取自增ID
        if (dessertId == null) {
            return Result.error("新增甜点成功，但图片上传失败（未获取到甜点ID）");
        }
        log.info("新增甜点ID：{}，开始处理图片上传", dessertId);

        // 处理图片上传
        if (photo != null && !photo.isEmpty()) {
            try {
                // 处理文件后缀（兼容无后缀的情况）
                String originalFilename = photo.getOriginalFilename();
                String suffix = ".jpg"; // 默认后缀
                if (originalFilename != null && originalFilename.contains(".")) {
                    suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
                }

                // ========== 修改：ID补零格式化生成图片名 ==========
                String newFileName = formatDessertId(dessertId) + suffix; // 49→049.jpg
                File dir = new File(BASE_PHOTO_PATH);
                if (!dir.exists()) {
                    boolean mkdirSuccess = dir.mkdirs();
                    log.info("创建图片目录{}：{}", BASE_PHOTO_PATH, mkdirSuccess);
                }

                // 保存图片
                File dest = new File(BASE_PHOTO_PATH + newFileName);
                photo.transferTo(dest);
                log.info("图片保存成功，路径：{}", dest.getAbsolutePath());

                // 更新数据库图片路径
                String photoUrl = PHOTO_URL_PREFIX + newFileName;
                dessertService.updatePhotoUrl(dessertId, photoUrl);
                log.info("更新甜点{}的图片路径：{}", dessertId, photoUrl);
            } catch (IOException e) {
                log.error("图片上传失败", e);
                return Result.error("甜点新增成功，但图片上传失败：" + e.getMessage());
            }
        }

        return Result.success("新增甜点成功");
    }

    // 编辑甜点：适配前端FormData提交 + 日期转换 + 权限注解（修改图片名称生成逻辑）
    @PutMapping
    @PreAuthorize("hasRole('admin')") // 权限注解：仅admin可编辑
    public Result<String> edit(
            @RequestParam("id") Integer id,
            @RequestParam("name") String name,
            @RequestParam("price") Double price,
            @RequestParam("descp") String descp,
            @RequestParam("releaseDate") String releaseDate,
            @RequestParam("catId") Integer catId,
            @RequestParam(value = "photo", required = false) MultipartFile photo) {

        // 参数前置校验
        if (id == null) {
            return Result.error("甜点ID不能为空");
        }
        if (name == null || name.trim().isEmpty()) {
            return Result.error("甜点名称不能为空");
        }
        if (price == null || price < 0) {
            return Result.error("价格必须大于等于0");
        }
        if (catId == null) {
            return Result.error("分类ID不能为空");
        }

        log.info("编辑甜点ID：{}，开始处理请求", id);

        // 构建Dessert对象（处理日期转换）
        Dessert dessert = new Dessert();
        dessert.setId(id);
        dessert.setName(name.trim());
        dessert.setPrice(price);
        dessert.setDescp(descp == null ? "" : descp.trim());
        try {
            dessert.setReleaseDate(parseDate(releaseDate)); // 转换为Date类型
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
        dessert.setCatId(catId);

        // 处理图片更新
        try {
            if (photo != null && !photo.isEmpty()) {
                log.info("编辑甜点{}：开始处理新图片", id);
                // 1. 删除旧图片
                Dessert oldDessert = dessertService.get(id);
                if (oldDessert != null && oldDessert.getPhotoUrl() != null && !oldDessert.getPhotoUrl().isEmpty()) {
                    String oldPhotoName = oldDessert.getPhotoUrl().replace(PHOTO_URL_PREFIX, "");
                    File oldPhotoFile = new File(BASE_PHOTO_PATH + oldPhotoName);
                    if (oldPhotoFile.exists()) {
                        boolean deleteSuccess = oldPhotoFile.delete();
                        log.info("删除旧图片{}：{}", oldPhotoFile.getAbsolutePath(), deleteSuccess);
                    } else {
                        log.warn("旧图片{}不存在，无需删除", oldPhotoFile.getAbsolutePath());
                    }
                }

                // 2. 保存新图片
                String originalFilename = photo.getOriginalFilename();
                String suffix = ".jpg";
                if (originalFilename != null && originalFilename.contains(".")) {
                    suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
                }
                // ========== 修改：ID补零格式化生成图片名 ==========
                String newFileName = formatDessertId(id) + suffix; // 5→005.png
                File dest = new File(BASE_PHOTO_PATH + newFileName);
                photo.transferTo(dest);
                log.info("编辑：新图片保存路径{}", dest.getAbsolutePath());

                // 3. 更新图片路径
                String photoUrl = PHOTO_URL_PREFIX + newFileName;
                dessert.setPhotoUrl(photoUrl);
            }
        } catch (IOException e) {
            log.error("编辑图片上传失败", e);
            return Result.error("图片上传失败：" + e.getMessage());
        }

        // 执行更新
        int rows = dessertService.edit(dessert);
        if (rows > 0) {
            log.info("编辑甜点{}成功，影响行数：{}", id, rows);
            return Result.success("更新成功");
        } else {
            log.warn("编辑甜点{}失败，影响行数：{}", id, rows);
            return Result.error("更新失败：未找到该甜点或数据无变化");
        }
    }

    // 单个删除：统一路径删除图片 + 权限注解（无需修改，删除逻辑兼容补零后的文件名）
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('admin')") // 权限注解：仅admin可删除
    public Result<String> delete(@PathVariable Integer id) {
        if (id == null) {
            return Result.error("甜点ID不能为空");
        }
        // 先删除图片，再删除数据
        Dessert dessert = dessertService.get(id);
        if (dessert != null && dessert.getPhotoUrl() != null && !dessert.getPhotoUrl().isEmpty()) {
            String photoName = dessert.getPhotoUrl().replace(PHOTO_URL_PREFIX, "");
            File photoFile = new File(BASE_PHOTO_PATH + photoName);
            if (photoFile.exists()) {
                boolean deleteSuccess = photoFile.delete();
                log.info("删除甜点{}的图片{}：{}", id, photoFile.getAbsolutePath(), deleteSuccess);
            }
        }

        dessertService.delete(List.of(id));
        log.info("删除甜点{}成功", id);
        return Result.success("删除成功");
    }

    // 单个查询：权限注解
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('admin')") // 权限注解：仅admin可查询单个甜点
    public Result<Dessert> get(@PathVariable Integer id) {
        if (id == null) {
            return Result.error("甜点ID不能为空");
        }
        Dessert dessert = dessertService.get(id);
        return dessert == null ? Result.error("甜点不存在") : Result.success(dessert);
    }

    // 新品推荐查询：权限注解
    @GetMapping("/releaseNew")
    @PreAuthorize("hasRole('admin')") // 权限注解：仅admin可查询新品
    public Result<List<DessertDetail>> releaseNew(@RequestParam(defaultValue = "8") Integer row) {
        List<DessertDetail> list = dessertService.getReleaseNew(row);
        return Result.success(list);
    }
}