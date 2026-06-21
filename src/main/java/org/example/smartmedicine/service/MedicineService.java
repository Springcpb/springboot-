package org.example.smartmedicine.service;

import org.example.smartmedicine.entity.Medicine;
import org.example.smartmedicine.mapper.MedicineMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
public class MedicineService {

    @Autowired
    private MedicineMapper mapper;

    public void add(Medicine m) {
        mapper.insert(m);
    }

    public List<Medicine> list() {
        return mapper.findAll();
    }

    public List<Medicine> listByCategory(String category) {
        return mapper.findByCategory(category);
    }

    public void delete(Integer id) {
        Medicine existing = mapper.findById(id);
        if (existing != null) {
            deleteImageFile(existing.getImageUrl());
        }
        mapper.delete(id);
    }

    private void deleteImageFile(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) {
            return;
        }
        if (!imageUrl.startsWith("/images/")) {
            return;
        }

        String relativePath = imageUrl.substring("/images/".length());
        Path imagePath = Paths.get(System.getProperty("user.dir"), "uploads", "images", relativePath);
        try {
            Files.deleteIfExists(imagePath);
        } catch (IOException ignored) {
            // 删除失败不影响药品记录删除
        }
    }

    public List<Medicine> searchByName(String name) {
        return mapper.findByName(name);
    }

    public List<Medicine> searchByCategoryAndName(String category, String name) {
        return mapper.findByCategoryAndName(category, name);
    }

    public Medicine findById(Integer id) {
        return mapper.findById(id);
    }

    public void update(Medicine m) {
        mapper.update(m);
    }

    public List<Medicine> findByPage(int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
//        offset表示从第几条开始查数，带入就可以发现offset会变成0,10等等即跳过0条或10条，即是分页
        return mapper.findByPage(offset, pageSize);
    }
//        这只是最基础的分页

    public List<Medicine> findByCategoryAndPage(String category, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        return mapper.findByCategoryAndPage(category, offset, pageSize);
    }
//    按照类型以分页

    public List<Medicine> findByNameAndPage(String name, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        return mapper.findByNameAndPage(name, offset, pageSize);
    }
//    按照姓名分页

    public List<Medicine> findByCategoryAndNameAndPage(String category, String name, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        return mapper.findByCategoryAndNameAndPage(category, name, offset, pageSize);
    }

    public int getTotalCount() {
        return mapper.countAll();
    }
//    统计总数的方法

    public int getTotalCountByCategory(String category) {
        return mapper.countByCategory(category);
    }

    public int getTotalCountByName(String name) {
        return mapper.countByName(name);
    }

    public int getTotalCountByCategoryAndName(String category, String name) {
        return mapper.countByCategoryAndName(category, name);
    }

    public int batchAdd(List<Medicine> medicines) {
        if (medicines == null || medicines.isEmpty()) {
            return 0;
        }
        mapper.batchInsert(medicines);
        return medicines.size();
    }
}
