package com.hsxy.dessert.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hsxy.dessert.entity.*;
import com.hsxy.dessert.mapper.DessertMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DessertService {

    @Autowired
    private DessertMapper dessertMapper;

    // 分页查询
    public PageBean<DessertDetail> page(Integer page, Integer pageSize, SearchCondition condition) {
        if (page == null || page < 1) page = 1;
        if (pageSize == null || pageSize < 1) pageSize = 10;

        PageHelper.startPage(page, pageSize);
        List<DessertDetail> list = dessertMapper.search(condition);
        PageInfo<DessertDetail> pageInfo = new PageInfo<>(list);

        return new PageBean<>(
                pageInfo.getTotal(),
                pageInfo.getPageNum(),
                pageInfo.getPageSize(),
                pageInfo.getList()
        );
    }

    public int save(Dessert dessert) {
        return dessertMapper.save(dessert);
    }

    public Dessert get(Integer id) {
        return dessertMapper.get(id);
    }

    public int edit(Dessert dessert) {
        return dessertMapper.edit(dessert);
    }

    public List<DessertDetail> getReleaseNew(Integer row) {
        return dessertMapper.getReleaseNew(row);
    }

    public void delete(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) return;
        for (Integer id : ids) {
            dessertMapper.remove(id);
        }
    }

    // 新增：更新图片路径
    public void updatePhotoUrl(Integer id, String photoUrl) {
        dessertMapper.updatePhotoUrl(id, photoUrl);
    }
}