package com.lx.cross.module.business.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lx.cross.module.business.entity.BizPerformance;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface BizPerformanceMapper extends BaseMapper<BizPerformance> {

    /** 总业绩概览 */
    @Select("SELECT COALESCE(SUM(amount),0) as total, COUNT(*) as cnt, "
          + "COALESCE(SUM(CASE WHEN performance_date >= DATE_FORMAT(NOW(),'%Y-%m-01') THEN amount ELSE 0 END),0) as monthTotal "
          + "FROM biz_performance WHERE status=1")
    Map<String, Object> selectOverview();

    /** 按维度趋势: day/week/month/year */
    @Select("<script>"
          + "SELECT ${groupExpr} as label, COALESCE(SUM(amount),0) as value "
          + "FROM biz_performance WHERE status=1 AND performance_date &gt;= #{startDate} AND performance_date &lt;= #{endDate} "
          + "GROUP BY label ORDER BY label"
          + "</script>")
    List<Map<String, Object>> selectTrend(@Param("groupExpr") String groupExpr,
                                          @Param("startDate") String startDate,
                                          @Param("endDate") String endDate);

    /** 按维度分布: category/source */
    @Select("<script>"
          + "SELECT #{dimName} as name, ${dim} as label, COALESCE(SUM(amount),0) as value, COUNT(*) as cnt "
          + "FROM biz_performance WHERE status=1 "
          + "<if test='startDate != null'>AND performance_date &gt;= #{startDate}</if> "
          + "<if test='endDate != null'>AND performance_date &lt;= #{endDate}</if> "
          + "GROUP BY label ORDER BY value DESC LIMIT 20"
          + "</script>")
    List<Map<String, Object>> selectDistribution(@Param("dimName") String dimName,
                                                  @Param("dim") String dim,
                                                  @Param("startDate") String startDate,
                                                  @Param("endDate") String endDate);
}
