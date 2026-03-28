package com.cl.controller;

import com.cl.entity.YishengyuyueEntity;
import com.cl.service.YishengyuyueService;
import com.cl.utils.R;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 医生预约管理模块-统计图表功能单元测试
 * 测试范围：按值统计、时间统计、分组统计等核心功能
 */
@ExtendWith(MockitoExtension.class)
public class YishengyuyueControllerTest {

    @Mock
    private YishengyuyueService yishengyuyueService;

    @InjectMocks
    private YishengyuyueController yishengyuyueController;

    private MockHttpServletRequest request;

    @BeforeEach
    void setUp() {
        request = new MockHttpServletRequest();
    }

    /**
     * 测试按值统计接口 - 正常场景
     * 验证按指定列进行统计的功能是否正常
     */
    @Test
    void testValueStatistic_NormalCase() {
        // 准备测试数据
        String xColumnName = "yishengzhanghao";
        String yColumnName = "id";
        
        // 模拟session数据（管理员角色）
        request.getSession().setAttribute("tableName", "admin");
        
        // 模拟Service层返回数据
        List<Map<String, Object>> mockResult = new ArrayList<>();
        Map<String, Object> data1 = new HashMap<>();
        data1.put("yishengzhanghao", "doctor001");
        data1.put("total", 10);
        Map<String, Object> data2 = new HashMap<>();
        data2.put("yishengzhanghao", "doctor002");
        data2.put("total", 15);
        mockResult.add(data1);
        mockResult.add(data2);
        
        when(yishengyuyueService.selectValue(anyMap(), any())).thenReturn(mockResult);

        // 执行测试
        R result = yishengyuyueController.value(yColumnName, xColumnName, request);

        // 验证结果
        assertNotNull(result);
        assertEquals(0, result.get("code"));
        List<Map<String, Object>> data = (List<Map<String, Object>>) result.get("data");
        assertNotNull(data);
        assertEquals(2, data.size());
        
        // 验证Service层调用
        verify(yishengyuyueService, times(1)).selectValue(anyMap(), any());
    }

    /**
     * 测试按值统计接口 - 医生角色过滤
     * 验证医生角色只能查看自己的预约统计
     */
    @Test
    void testValueStatistic_DoctorRole() {
        // 准备测试数据
        String xColumnName = "yuyueshijian";
        String yColumnName = "id";
        String doctorAccount = "doctor001";
        
        // 模拟session数据（医生角色）
        request.getSession().setAttribute("tableName", "yisheng");
        request.getSession().setAttribute("username", doctorAccount);
        
        // 模拟Service层返回数据
        List<Map<String, Object>> mockResult = new ArrayList<>();
        Map<String, Object> data = new HashMap<>();
        data.put("yuyueshijian", new Date());
        data.put("total", 5);
        mockResult.add(data);
        
        when(yishengyuyueService.selectValue(anyMap(), any())).thenReturn(mockResult);

        // 执行测试
        R result = yishengyuyueController.value(yColumnName, xColumnName, request);

        // 验证结果
        assertNotNull(result);
        assertEquals(0, result.get("code"));
        
        // 验证Service层调用（应包含医生账号过滤条件）
        verify(yishengyuyueService, times(1)).selectValue(anyMap(), 
            argThat(wrapper -> wrapper.getSqlSegment().contains(doctorAccount)));
    }

    /**
     * 测试按值统计接口 - 用户角色过滤
     * 验证用户角色只能查看自己的预约统计
     */
    @Test
    void testValueStatistic_UserRole() {
        // 准备测试数据
        String xColumnName = "yishengzhanghao";
        String yColumnName = "id";
        String userAccount = "user001";
        
        // 模拟session数据（用户角色）
        request.getSession().setAttribute("tableName", "yonghu");
        request.getSession().setAttribute("username", userAccount);
        
        // 模拟Service层返回数据
        List<Map<String, Object>> mockResult = new ArrayList<>();
        Map<String, Object> data = new HashMap<>();
        data.put("yishengzhanghao", "doctor001");
        data.put("total", 3);
        mockResult.add(data);
        
        when(yishengyuyueService.selectValue(anyMap(), any())).thenReturn(mockResult);

        // 执行测试
        R result = yishengyuyueController.value(yColumnName, xColumnName, request);

        // 验证结果
        assertNotNull(result);
        assertEquals(0, result.get("code"));
    }

    /**
     * 测试按值统计接口 - 带排序参数
     * 验证排序功能是否正常工作
     */
    @Test
    void testValueStatistic_WithOrderParameter() {
        // 准备测试数据
        String xColumnName = "yishengzhanghao";
        String yColumnName = "id";
        
        // 模拟session数据
        request.getSession().setAttribute("tableName", "admin");
        request.addParameter("order", "desc");
        
        // 模拟Service层返回数据
        List<Map<String, Object>> mockResult = new ArrayList<>();
        Map<String, Object> data1 = new HashMap<>();
        data1.put("yishengzhanghao", "doctor001");
        data1.put("total", 10);
        Map<String, Object> data2 = new HashMap<>();
        data2.put("yishengzhanghao", "doctor002");
        data2.put("total", 15);
        mockResult.add(data1);
        mockResult.add(data2);
        
        when(yishengyuyueService.selectValue(anyMap(), any())).thenReturn(mockResult);

        // 执行测试
        R result = yishengyuyueController.value(yColumnName, xColumnName, request);

        // 验证结果（应按total降序排列）
        List<Map<String, Object>> data = (List<Map<String, Object>>) result.get("data");
        assertEquals(15, data.get(0).get("total"));
        assertEquals(10, data.get(1).get("total"));
    }

    /**
     * 测试按值统计接口 - 空结果处理
     * 验证空结果时的处理是否正确
     */
    @Test
    void testValueStatistic_EmptyResult() {
        // 准备测试数据
        String xColumnName = "yishengzhanghao";
        String yColumnName = "id";
        
        // 模拟session数据
        request.getSession().setAttribute("tableName", "admin");
        
        // 模拟Service层返回空数据
        when(yishengyuyueService.selectValue(anyMap(), any())).thenReturn(new ArrayList<>());

        // 执行测试
        R result = yishengyuyueController.value(yColumnName, xColumnName, request);

        // 验证结果
        assertNotNull(result);
        assertEquals(0, result.get("code"));
        List<Map<String, Object>> data = (List<Map<String, Object>>) result.get("data");
        assertTrue(data.isEmpty());
    }

    /**
     * 测试按值统计（多Y列）接口
     * 验证多列统计功能是否正常
     */
    @Test
    void testValueMulStatistic() {
        // 准备测试数据
        String xColumnName = "yuyueshijian";
        String yColumnNameMul = "id,zhanghao";
        
        // 模拟session数据
        request.getSession().setAttribute("tableName", "admin");
        
        // 模拟Service层返回数据
        List<Map<String, Object>> mockResult1 = new ArrayList<>();
        Map<String, Object> data1 = new HashMap<>();
        data1.put("yuyueshijian", new Date());
        data1.put("total", 5);
        mockResult1.add(data1);
        
        List<Map<String, Object>> mockResult2 = new ArrayList<>();
        Map<String, Object> data2 = new HashMap<>();
        data2.put("yuyueshijian", new Date());
        data2.put("total", 3);
        mockResult2.add(data2);
        
        when(yishengyuyueService.selectValue(anyMap(), any()))
            .thenReturn(mockResult1)
            .thenReturn(mockResult2);

        // 执行测试
        R result = yishengyuyueController.valueMul(xColumnName, yColumnNameMul, request);

        // 验证结果
        assertNotNull(result);
        assertEquals(0, result.get("code"));
        List<List<Map<String, Object>>> data = (List<List<Map<String, Object>>>) result.get("data");
        assertEquals(2, data.size());
    }

    /**
     * 测试时间统计接口
     * 验证按时间维度的统计功能
     */
    @Test
    void testTimeStatistic() {
        // 准备测试数据
        String xColumnName = "yuyueshijian";
        String yColumnName = "id";
        String timeStatType = "day";
        
        // 模拟session数据
        request.getSession().setAttribute("tableName", "admin");
        
        // 模拟Service层返回数据
        List<Map<String, Object>> mockResult = new ArrayList<>();
        Map<String, Object> data = new HashMap<>();
        data.put("yuyueshijian", new Date());
        data.put("total", 20);
        mockResult.add(data);
        
        when(yishengyuyueService.selectTimeStatValue(anyMap(), any())).thenReturn(mockResult);

        // 执行测试
        R result = yishengyuyueController.valueDay(yColumnName, xColumnName, timeStatType, request);

        // 验证结果
        assertNotNull(result);
        assertEquals(0, result.get("code"));
        verify(yishengyuyueService, times(1)).selectTimeStatValue(anyMap(), any());
    }

    /**
     * 测试分组统计接口
     * 验证分组统计功能
     */
    @Test
    void testGroupStatistic() {
        // 准备测试数据
        String columnName = "sfsh";
        
        // 模拟session数据
        request.getSession().setAttribute("tableName", "admin");
        
        // 模拟Service层返回数据
        List<Map<String, Object>> mockResult = new ArrayList<>();
        Map<String, Object> data1 = new HashMap<>();
        data1.put("sfsh", "审核通过");
        data1.put("count", 30);
        Map<String, Object> data2 = new HashMap<>();
        data2.put("sfsh", "待审核");
        data2.put("count", 10);
        mockResult.add(data1);
        mockResult.add(data2);
        
        when(yishengyuyueService.selectGroup(anyMap(), any())).thenReturn(mockResult);

        // 执行测试
        R result = yishengyuyueController.group(columnName, request);

        // 验证结果
        assertNotNull(result);
        assertEquals(0, result.get("code"));
        List<Map<String, Object>> data = (List<Map<String, Object>>) result.get("data");
        assertEquals(2, data.size());
        verify(yishengyuyueService, times(1)).selectGroup(anyMap(), any());
    }

    /**
     * 测试总数量统计接口
     * 验证总数统计功能
     */
    @Test
    void testCountStatistic() {
        // 准备测试数据
        Map<String, Object> params = new HashMap<>();
        YishengyuyueEntity yishengyuyue = new YishengyuyueEntity();
        
        // 模拟session数据
        request.getSession().setAttribute("tableName", "admin");
        
        // 模拟Service层返回数据
        when(yishengyuyueService.selectCount(any())).thenReturn(50);

        // 执行测试
        R result = yishengyuyueController.count(params, yishengyuyue, request);

        // 验证结果
        assertNotNull(result);
        assertEquals(0, result.get("code"));
        assertEquals(50, result.get("data"));
        verify(yishengyuyueService, times(1)).selectCount(any());
    }
}
