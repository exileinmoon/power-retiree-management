package com.power.archive.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.power.archive.entity.ArRetireeFamily;

import java.util.List;

/**
 * 家属信息服务。
 */
public interface ArRetireeFamilyService extends IService<ArRetireeFamily> {

    List<ArRetireeFamily> listByRetireeId(Long retireeId);

    void addFamily(ArRetireeFamily family);

    void updateFamily(ArRetireeFamily family);

    void deleteFamily(Long familyId);
}

