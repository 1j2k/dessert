package com.hsxy.dessert.mapper;

import com.hsxy.dessert.entity.Dessert;
import com.hsxy.dessert.entity.DessertDetail;
import com.hsxy.dessert.entity.SearchCondition;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface DessertMapper {

    // 搜索（分页由PageHelper控制）
    @Select("<script>" +
            "SELECT d.id, d.name, d.photoUrl, d.price, d.descp, d.release_date AS releaseDate, " +
            "       d.cat_id AS catId, c.name AS categoryName " +
            "FROM dessert d LEFT JOIN category c ON d.cat_id = c.id " +
            "<where>" +
            // 1. 修复catId筛选逻辑（0=不予限制）
            "  <if test='catId != null and catId > 0'>AND d.cat_id = #{catId}</if>" +
            // 2. 修复XML中转义问题：将 \"\" 改为 ''，trim() 处理空字符
            "  <if test='name != null and name.trim() != \"\"'>AND d.name LIKE CONCAT('%', #{name}, '%')</if>" +
            "  <if test='descp != null and descp.trim() != \"\"'>AND d.descp LIKE CONCAT('%', #{descp}, '%')</if>" +
            // 3. 拆分价格筛选（支持单端筛选，避免BETWEEN必须传两个值）
            "  <if test='price1 != null'>AND d.price &gt;= #{price1}</if>" +
            "  <if test='price2 != null'>AND d.price &lt;= #{price2}</if>" +
            "</where>" +
            "ORDER BY d.release_date DESC" +
            "</script>")
    List<DessertDetail> search(SearchCondition condition);

    // 新增（仅基础字段，图片后续更新）
    @Insert("INSERT INTO dessert(name, price, descp, release_date, cat_id) " +
            "VALUES(#{name}, #{price}, #{descp}, #{releaseDate}, #{catId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int save(Dessert dessert);

    // 查询单条
    @Select("SELECT id, name, photoUrl, price, descp, release_date AS releaseDate, cat_id AS catId " +
            "FROM dessert WHERE id = #{id}")
    Dessert get(Integer id);

    // 编辑（动态更新photoUrl）
    @Update("<script>" +
            "UPDATE dessert SET " +
            "name = #{name}, " +
            "<if test='photoUrl != null and photoUrl != \"\"'>photoUrl = #{photoUrl},</if>" +
            "price = #{price}, " +
            "descp = #{descp}, " +
            "release_date = #{releaseDate}, " +
            "cat_id = #{catId} " +
            "WHERE id = #{id}" +
            "</script>")
    int edit(Dessert dessert);

    // 查询全部（修复字段别名，与实体类一致）
    @Select("SELECT d.id, d.name, d.photoUrl, d.price, d.descp, d.release_date AS releaseDate, " +
            "       d.cat_id AS catId, c.name AS categoryName " +
            "FROM dessert d LEFT JOIN category c ON d.cat_id = c.id " +
            "ORDER BY d.release_date DESC")
    List<DessertDetail> getAll();

    // 删除
    @Delete("DELETE FROM dessert WHERE id = #{id}")
    int remove(Integer id);

    // 更新图片路径
    @Update("UPDATE dessert SET photoUrl = #{photoUrl} WHERE id = #{id}")
    void updatePhotoUrl(@Param("id") Integer id, @Param("photoUrl") String photoUrl);

    // 新品推荐（修复字段别名，与实体类一致）
    // 替换DessertMapper中的getReleaseNew方法：
    @Select("SELECT d.id, d.name, d.photoUrl, d.price, d.descp, d.release_date AS releaseDate, " +
            "       d.cat_id AS catId, c.name AS categoryName " +
            "FROM dessert d LEFT JOIN category c ON d.cat_id = c.id " +
            "ORDER BY d.release_date DESC " +
            "LIMIT #{row}")
    List<DessertDetail> getReleaseNew(@Param("row") Integer row);
}