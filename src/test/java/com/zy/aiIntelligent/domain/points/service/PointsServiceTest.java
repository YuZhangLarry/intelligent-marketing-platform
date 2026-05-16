package com.zy.aiIntelligent.domain.points.service;

import com.zy.aiIntelligent.domain.points.enums.PointsSource;
import com.zy.aiIntelligent.domain.points.services.PointsService;
import com.zy.aiIntelligent.domain.points.vo.RechargePackageVO;
import com.zy.aiIntelligent.domain.points.vo.RechargeRequest;
import com.zy.aiIntelligent.domain.points.vo.RechargeResponse;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 积分服务测试
 *
 * @author AI Assistant
 * @since 2026-03-20
 */
@Slf4j
@SpringBootTest
class PointsServiceTest {

    @Autowired
    private PointsService pointsService;

    @Test
    void testGetRechargePackages() {
        List<RechargePackageVO> packages = pointsService.getRechargePackages();

        assertNotNull(packages);
        assertEquals(4, packages.size());

        // 验证套餐1
        RechargePackageVO pkg1 = packages.get(0);
        assertEquals(1, pkg1.getId());
        assertEquals("体验礼包", pkg1.getTitle());
        assertEquals(60, pkg1.getPoints());
        assertEquals(6, pkg1.getPrice());

        // 验证套餐3（推荐套餐）
        RechargePackageVO pkg3 = packages.get(2);
        assertEquals(3, pkg3.getId());
        assertEquals("尊享套餐", pkg3.getTitle());
        assertEquals(800, pkg3.getPoints());
        assertEquals(100, pkg3.getBonus());
        assertEquals(68, pkg3.getPrice());
        assertTrue(pkg3.getRecommended());

        log.info("充值套餐列表: {}", packages);
    }

    @Test
    void testGetRechargePackage() {
        // 测试获取存在的套餐
        RechargePackageVO pkg = pointsService.getRechargePackage(3);
        assertNotNull(pkg);
        assertEquals("尊享套餐", pkg.getTitle());

        // 测试获取不存在的套餐
        RechargePackageVO notFound = pointsService.getRechargePackage(999);
        assertNull(notFound);
    }

    @Test
    void testRecharge() {
        Long testUserId = 1L;
        Integer packageId = 1;
        String paymentMethod = "wechat";

        RechargeResponse response = pointsService.recharge(testUserId, packageId, paymentMethod);

        assertNotNull(response);
        assertNotNull(response.getOrderNo());
        assertEquals(60, response.getBasePoints());
        assertEquals(0, response.getBonusPoints());
        assertEquals(60, response.getTotalPoints());
        assertEquals("体验礼包", response.getPackageName());
        assertEquals(paymentMethod, response.getPaymentMethod());
        assertNotNull(response.getBalance());

        log.info("充值结果: {}", response);
    }

    @Test
    void testRechargeWithBonus() {
        Long testUserId = 1L;
        Integer packageId = 3; // 尊享套餐，有赠送积分
        String paymentMethod = "alipay";

        RechargeResponse response = pointsService.recharge(testUserId, packageId, paymentMethod);

        assertNotNull(response);
        assertEquals(800, response.getBasePoints());
        assertEquals(100, response.getBonusPoints());
        assertEquals(900, response.getTotalPoints());
        assertEquals("尊享套餐", response.getPackageName());

        log.info("充值结果（含赠送）: {}", response);
    }

    @Test
    void testRechargeWithInvalidPackage() {
        Long testUserId = 1L;
        Integer packageId = 999;
        String paymentMethod = "wechat";

        assertThrows(IllegalArgumentException.class, () -> {
            pointsService.recharge(testUserId, packageId, paymentMethod);
        });
    }
}
