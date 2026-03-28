package com.cl.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpSession;

import com.cl.entity.YishengyuyueEntity;
import com.cl.service.YishengyuyueService;
import com.cl.utils.R;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class YishengyuyueControllerTest {

    @Mock
    private YishengyuyueService yishengyuyueService;

    @InjectMocks
    private YishengyuyueController yishengyuyueController;

    private MockHttpServletRequest request;
    private MockHttpSession session;

    @BeforeEach
    public void setUp() {
        request = new MockHttpServletRequest();
        session = new MockHttpSession();
        request.setSession(session);
    }

    @Test
    public void testValueStat() {
        session.setAttribute("tableName", "users");

        List<Map<String, Object>> mockResult = new ArrayList<>();
        Map<String, Object> row1 = new HashMap<>();
        row1.put("yishengzhanghao", "doctor001");
        row1.put("total", 5);
        Map<String, Object> row2 = new HashMap<>();
        row2.put("yishengzhanghao", "doctor002");
        row2.put("total", 3);
        mockResult.add(row1);
        mockResult.add(row2);

        when(yishengyuyueService.selectValue(anyMap(), any())).thenReturn(mockResult);

        R result = yishengyuyueController.value("id", "yishengzhanghao", request);

        assertNotNull(result);
        assertEquals(0, result.get("code"));
        assertNotNull(result.get("data"));
        assertTrue(result.get("data") instanceof List);

        List<?> dataList = (List<?>) result.get("data");
        assertEquals(2, dataList.size());

        verify(yishengyuyueService, times(1)).selectValue(anyMap(), any());
    }

    @Test
    public void testValueStatWithDoctorRole() {
        session.setAttribute("tableName", "yisheng");
        session.setAttribute("username", "doctor001");

        List<Map<String, Object>> mockResult = new ArrayList<>();
        Map<String, Object> row1 = new HashMap<>();
        row1.put("yishengzhanghao", "doctor001");
        row1.put("total", 5);
        mockResult.add(row1);

        when(yishengyuyueService.selectValue(anyMap(), any())).thenReturn(mockResult);

        R result = yishengyuyueController.value("id", "yishengzhanghao", request);

        assertNotNull(result);
        assertEquals(0, result.get("code"));
        verify(yishengyuyueService, times(1)).selectValue(anyMap(), any());
    }

    @Test
    public void testValueStatWithYonghuRole() {
        session.setAttribute("tableName", "yonghu");
        session.setAttribute("username", "user001");

        List<Map<String, Object>> mockResult = new ArrayList<>();
        Map<String, Object> row1 = new HashMap<>();
        row1.put("zhanghao", "user001");
        row1.put("total", 3);
        mockResult.add(row1);

        when(yishengyuyueService.selectValue(anyMap(), any())).thenReturn(mockResult);

        R result = yishengyuyueController.value("id", "yishengzhanghao", request);

        assertNotNull(result);
        assertEquals(0, result.get("code"));
        verify(yishengyuyueService, times(1)).selectValue(anyMap(), any());
    }

    @Test
    public void testValueStatWithDescOrder() {
        session.setAttribute("tableName", "users");
        request.setParameter("order", "desc");

        List<Map<String, Object>> mockResult = new ArrayList<>();
        Map<String, Object> row1 = new HashMap<>();
        row1.put("yishengzhanghao", "doctor001");
        row1.put("total", 5);
        Map<String, Object> row2 = new HashMap<>();
        row2.put("yishengzhanghao", "doctor002");
        row2.put("total", 3);
        mockResult.add(row1);
        mockResult.add(row2);

        when(yishengyuyueService.selectValue(anyMap(), any())).thenReturn(mockResult);

        R result = yishengyuyueController.value("id", "yishengzhanghao", request);

        assertNotNull(result);
        assertEquals(0, result.get("code"));
        List<?> dataList = (List<?>) result.get("data");
        assertEquals(2, dataList.size());
    }

    @Test
    public void testValueStatWithNullTotal() {
        session.setAttribute("tableName", "users");

        List<Map<String, Object>> mockResult = new ArrayList<>();
        Map<String, Object> row1 = new HashMap<>();
        row1.put("yishengzhanghao", "doctor001");
        row1.put("total", null);
        Map<String, Object> row2 = new HashMap<>();
        row2.put("yishengzhanghao", "doctor002");
        row2.put("total", 3);
        mockResult.add(row1);
        mockResult.add(row2);

        when(yishengyuyueService.selectValue(anyMap(), any())).thenReturn(mockResult);

        R result = yishengyuyueController.value("id", "yishengzhanghao", request);

        assertNotNull(result);
        assertEquals(0, result.get("code"));
        List<?> dataList = (List<?>) result.get("data");
        assertEquals(2, dataList.size());
    }

    @Test
    public void testValueMulStat() {
        session.setAttribute("tableName", "users");

        List<Map<String, Object>> mockResult1 = new ArrayList<>();
        Map<String, Object> row1 = new HashMap<>();
        row1.put("yishengzhanghao", "doctor001");
        row1.put("total", 5);
        mockResult1.add(row1);

        List<Map<String, Object>> mockResult2 = new ArrayList<>();
        Map<String, Object> row2 = new HashMap<>();
        row2.put("zhanghao", "user001");
        row2.put("total", 3);
        mockResult2.add(row2);

        when(yishengyuyueService.selectValue(anyMap(), any()))
                .thenReturn(mockResult1)
                .thenReturn(mockResult2);

        R result = yishengyuyueController.valueMul("yishengzhanghao", "id,zhanghao", request);

        assertNotNull(result);
        assertEquals(0, result.get("code"));
        assertNotNull(result.get("data"));
        assertTrue(result.get("data") instanceof List);

        List<?> dataList = (List<?>) result.get("data");
        assertEquals(2, dataList.size());

        verify(yishengyuyueService, times(2)).selectValue(anyMap(), any());
    }

    @Test
    public void testValueMulStatWithDoctorRole() {
        session.setAttribute("tableName", "yisheng");
        session.setAttribute("username", "doctor001");

        List<Map<String, Object>> mockResult = new ArrayList<>();
        Map<String, Object> row1 = new HashMap<>();
        row1.put("yishengzhanghao", "doctor001");
        row1.put("total", 5);
        mockResult.add(row1);

        when(yishengyuyueService.selectValue(anyMap(), any())).thenReturn(mockResult);

        R result = yishengyuyueController.valueMul("yishengzhanghao", "id", request);

        assertNotNull(result);
        assertEquals(0, result.get("code"));
        verify(yishengyuyueService, times(1)).selectValue(anyMap(), any());
    }

    @Test
    public void testValueDayStat() {
        session.setAttribute("tableName", "users");

        List<Map<String, Object>> mockResult = new ArrayList<>();
        Map<String, Object> row1 = new HashMap<>();
        row1.put("yuyueshijian", "2025-03-01");
        row1.put("total", 5);
        Map<String, Object> row2 = new HashMap<>();
        row2.put("yuyueshijian", "2025-03-02");
        row2.put("total", 3);
        mockResult.add(row1);
        mockResult.add(row2);

        when(yishengyuyueService.selectTimeStatValue(anyMap(), any())).thenReturn(mockResult);

        R result = yishengyuyueController.valueDay("id", "yuyueshijian", "day", request);

        assertNotNull(result);
        assertEquals(0, result.get("code"));
        assertNotNull(result.get("data"));
        assertTrue(result.get("data") instanceof List);

        List<?> dataList = (List<?>) result.get("data");
        assertEquals(2, dataList.size());

        verify(yishengyuyueService, times(1)).selectTimeStatValue(anyMap(), any());
    }

    @Test
    public void testValueDayStatWithDate() {
        session.setAttribute("tableName", "users");

        List<Map<String, Object>> mockResult = new ArrayList<>();
        Map<String, Object> row1 = new HashMap<>();
        row1.put("yuyueshijian", new Date());
        row1.put("total", 5);
        mockResult.add(row1);

        when(yishengyuyueService.selectTimeStatValue(anyMap(), any())).thenReturn(mockResult);

        R result = yishengyuyueController.valueDay("id", "yuyueshijian", "day", request);

        assertNotNull(result);
        assertEquals(0, result.get("code"));
        List<?> dataList = (List<?>) result.get("data");
        assertEquals(1, dataList.size());
    }

    @Test
    public void testValueMulDayStat() {
        session.setAttribute("tableName", "users");

        List<Map<String, Object>> mockResult1 = new ArrayList<>();
        Map<String, Object> row1 = new HashMap<>();
        row1.put("yuyueshijian", "2025-03-01");
        row1.put("total", 5);
        mockResult1.add(row1);

        List<Map<String, Object>> mockResult2 = new ArrayList<>();
        Map<String, Object> row2 = new HashMap<>();
        row2.put("addtime", "2025-03-01");
        row2.put("total", 3);
        mockResult2.add(row2);

        when(yishengyuyueService.selectTimeStatValue(anyMap(), any()))
                .thenReturn(mockResult1)
                .thenReturn(mockResult2);

        R result = yishengyuyueController.valueMulDay("yuyueshijian", "day", "id,addtime", request);

        assertNotNull(result);
        assertEquals(0, result.get("code"));
        assertNotNull(result.get("data"));
        assertTrue(result.get("data") instanceof List);

        List<?> dataList = (List<?>) result.get("data");
        assertEquals(2, dataList.size());

        verify(yishengyuyueService, times(2)).selectTimeStatValue(anyMap(), any());
    }

    @Test
    public void testGroupStat() {
        session.setAttribute("tableName", "users");

        List<Map<String, Object>> mockResult = new ArrayList<>();
        Map<String, Object> row1 = new HashMap<>();
        row1.put("sfsh", "是");
        row1.put("count", 10);
        Map<String, Object> row2 = new HashMap<>();
        row2.put("sfsh", "否");
        row2.put("count", 5);
        mockResult.add(row1);
        mockResult.add(row2);

        when(yishengyuyueService.selectGroup(anyMap(), any())).thenReturn(mockResult);

        R result = yishengyuyueController.group("sfsh", request);

        assertNotNull(result);
        assertEquals(0, result.get("code"));
        assertNotNull(result.get("data"));
        assertTrue(result.get("data") instanceof List);

        List<?> dataList = (List<?>) result.get("data");
        assertEquals(2, dataList.size());

        verify(yishengyuyueService, times(1)).selectGroup(anyMap(), any());
    }

    @Test
    public void testGroupStatWithDoctorRole() {
        session.setAttribute("tableName", "yisheng");
        session.setAttribute("username", "doctor001");

        List<Map<String, Object>> mockResult = new ArrayList<>();
        Map<String, Object> row1 = new HashMap<>();
        row1.put("sfsh", "是");
        row1.put("count", 5);
        mockResult.add(row1);

        when(yishengyuyueService.selectGroup(anyMap(), any())).thenReturn(mockResult);

        R result = yishengyuyueController.group("sfsh", request);

        assertNotNull(result);
        assertEquals(0, result.get("code"));
        verify(yishengyuyueService, times(1)).selectGroup(anyMap(), any());
    }

    @Test
    public void testCount() {
        session.setAttribute("tableName", "users");

        when(yishengyuyueService.selectCount(any())).thenReturn(10);

        R result = yishengyuyueController.count(new HashMap<>(), new YishengyuyueEntity(), request);

        assertNotNull(result);
        assertEquals(0, result.get("code"));
        assertNotNull(result.get("data"));
        assertEquals(10, result.get("data"));

        verify(yishengyuyueService, times(1)).selectCount(any());
    }

    @Test
    public void testCountWithDoctorRole() {
        session.setAttribute("tableName", "yisheng");
        session.setAttribute("username", "doctor001");

        when(yishengyuyueService.selectCount(any())).thenReturn(5);

        YishengyuyueEntity entity = new YishengyuyueEntity();
        R result = yishengyuyueController.count(new HashMap<>(), entity, request);

        assertNotNull(result);
        assertEquals(0, result.get("code"));
        assertEquals(5, result.get("data"));
        assertEquals("doctor001", entity.getYishengzhanghao());

        verify(yishengyuyueService, times(1)).selectCount(any());
    }

    @Test
    public void testCountWithYonghuRole() {
        session.setAttribute("tableName", "yonghu");
        session.setAttribute("username", "user001");

        when(yishengyuyueService.selectCount(any())).thenReturn(3);

        YishengyuyueEntity entity = new YishengyuyueEntity();
        R result = yishengyuyueController.count(new HashMap<>(), entity, request);

        assertNotNull(result);
        assertEquals(0, result.get("code"));
        assertEquals(3, result.get("data"));
        assertEquals("user001", entity.getZhanghao());

        verify(yishengyuyueService, times(1)).selectCount(any());
    }
}
