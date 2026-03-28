package com.cl.service;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.cl.dao.YishengyuyueDao;
import com.cl.entity.YishengyuyueEntity;
import com.cl.service.impl.YishengyuyueServiceImpl;
import com.cl.utils.PageUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 医生预约管理模块-统计图表功能单元测试
 * 测试范围：Service层的统计相关方法
 */
@ExtendWith(MockitoExtension.class)
public class YishengyuyueServiceTest {

    @Mock
    private YishengyuyueDao yishengyuyueDao;

    @InjectMocks
    private YishengyuyueServiceImpl yishengyuyueService;

    /**
     * 测试按值统计方法
     */
    @Test
    void testSelectValue() {
        // 准备测试数据
        Map<String, Object> params = new HashMap<>();
        params.put("xColumn", "yishengzhanghao");
        params.put("yColumn", "id");
        
        Wrapper<YishengyuyueEntity> wrapper = new EntityWrapper<>();
        
        // 模拟Dao层返回数据
        List<Map<String, Object>> mockResult = new ArrayList<>();
        Map<String, Object> data1 = new HashMap<>();
        data1.put("yishengzhanghao", "doctor001");
        data1.put("total", 10);
        Map<String, Object> data2 = new HashMap<>();
        data2.put("yishengzhanghao", "doctor002");
        data2.put("total", 15);
        mockResult.add(data1);
        mockResult.add(data2);
        
        when(yishengyuyueDao.selectValue(anyMap(), any())).thenReturn(mockResult);

        // 执行测试
        List<Map<String, Object>> result = yishengyuyueService.selectValue(params, wrapper);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("doctor001", result.get(0).get("yishengzhanghao"));
        assertEquals(10, result.get(0).get("total"));
        
        // 验证Dao层调用
        verify(yishengyuyueDao, times(1)).selectValue(params, wrapper);
    }

    /**
     * 测试按值统计方法 - 空结果
     */
    @Test
    void testSelectValue_EmptyResult() {
        // 准备测试数据
        Map<String, Object> params = new HashMap<>();
        params.put("xColumn", "yishengzhanghao");
        params.put("yColumn", "id");
        
        Wrapper<YishengyuyueEntity> wrapper = new EntityWrapper<>();
        
        // 模拟Dao层返回空数据
        when(yishengyuyueDao.selectValue(anyMap(), any())).thenReturn(new ArrayList<>());

        // 执行测试
        List<Map<String, Object>> result = yishengyuyueService.selectValue(params, wrapper);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /**
     * 测试时间统计方法
     */
    @Test
    void testSelectTimeStatValue() {
        // 准备测试数据
        Map<String, Object> params = new HashMap<>();
        params.put("xColumn", "yuyueshijian");
        params.put("yColumn", "id");
        params.put("timeStatType", "day");
        
        Wrapper<YishengyuyueEntity> wrapper = new EntityWrapper<>();
        
        // 模拟Dao层返回数据
        List<Map<String, Object>> mockResult = new ArrayList<>();
        Map<String, Object> data = new HashMap<>();
        data.put("yuyueshijian", new Date());
        data.put("total", 20);
        mockResult.add(data);
        
        when(yishengyuyueDao.selectTimeStatValue(anyMap(), any())).thenReturn(mockResult);

        // 执行测试
        List<Map<String, Object>> result = yishengyuyueService.selectTimeStatValue(params, wrapper);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(20, result.get(0).get("total"));
        
        // 验证Dao层调用
        verify(yishengyuyueDao, times(1)).selectTimeStatValue(params, wrapper);
    }

    /**
     * 测试分组统计方法
     */
    @Test
    void testSelectGroup() {
        // 准备测试数据
        Map<String, Object> params = new HashMap<>();
        params.put("column", "sfsh");
        
        Wrapper<YishengyuyueEntity> wrapper = new EntityWrapper<>();
        
        // 模拟Dao层返回数据
        List<Map<String, Object>> mockResult = new ArrayList<>();
        Map<String, Object> data1 = new HashMap<>();
        data1.put("sfsh", "审核通过");
        data1.put("count", 30);
        Map<String, Object> data2 = new HashMap<>();
        data2.put("sfsh", "待审核");
        data2.put("count", 10);
        mockResult.add(data1);
        mockResult.add(data2);
        
        when(yishengyuyueDao.selectGroup(anyMap(), any())).thenReturn(mockResult);

        // 执行测试
        List<Map<String, Object>> result = yishengyuyueService.selectGroup(params, wrapper);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("审核通过", result.get(0).get("sfsh"));
        assertEquals(30, result.get(0).get("count"));
        
        // 验证Dao层调用
        verify(yishengyuyueDao, times(1)).selectGroup(params, wrapper);
    }

    /**
     * 测试分页查询方法
     */
    @Test
    void testQueryPage() {
        // 准备测试数据
        Map<String, Object> params = new HashMap<>();
        params.put("page", "1");
        params.put("limit", "10");
        
        Wrapper<YishengyuyueEntity> wrapper = new EntityWrapper<>();
        
        // 模拟Dao层返回数据
        List<YishengyuyueEntity> mockList = new ArrayList<>();
        YishengyuyueEntity entity1 = new YishengyuyueEntity();
        entity1.setId(1L);
        entity1.setYishengzhanghao("doctor001");
        mockList.add(entity1);
        
        // 这里我们直接调用service的queryPage方法，不需要模拟dao的selectPage
        // 因为queryPage方法内部会处理分页逻辑
        
        // 执行测试
        // 注意：由于queryPage方法依赖于MyBatis-Plus的分页插件，我们这里主要测试参数传递
        // 实际的分页逻辑需要在集成测试中验证
        
        assertDoesNotThrow(() -> {
            yishengyuyueService.queryPage(params, wrapper);
        });
    }

    /**
     * 测试计数方法
     */
    @Test
    void testSelectCount() {
        // 准备测试数据
        Wrapper<YishengyuyueEntity> wrapper = new EntityWrapper<>();
        
        // 模拟Dao层返回数据
        when(yishengyuyueDao.selectCount(any())).thenReturn(50);

        // 执行测试
        int result = yishengyuyueService.selectCount(wrapper);

        // 验证结果
        assertEquals(50, result);
        
        // 验证Dao层调用
        verify(yishengyuyueDao, times(1)).selectCount(wrapper);
    }
}
