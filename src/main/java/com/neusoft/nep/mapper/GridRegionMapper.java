package com.neusoft.nep.mapper;

import com.neusoft.nep.entity.GridRegion;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface GridRegionMapper {
    int insert(GridRegion gridRegion);
    GridRegion selectById(Integer id);
    List<GridRegion> selectAll();
    long countAll();
    List<GridRegion> selectByProvince(String province);
    GridRegion selectByProvinceAndCity(@Param("province") String province, @Param("city") String city);
    List<GridRegion> selectByCondition(@Param("province") String province, @Param("isActive") Integer isActive);
    List<GridRegion> selectByProvinceInAndIsActive(@Param("provinces") List<String> provinces, @Param("isActive") Integer isActive);
    GridRegion selectOneByProvinceLimit1(String province);
    int updateById(GridRegion gridRegion);
    int deleteById(Integer id);
}
