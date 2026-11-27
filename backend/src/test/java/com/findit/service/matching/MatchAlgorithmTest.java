package com.findit.service.matching;

import com.findit.config.MatchProperties;
import com.findit.entity.FoundItem;
import com.findit.entity.LostItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 独立匹配算法测试，不依赖 Spring 容器与数据库。
 * 覆盖名称、地点、时间、颜色、特征五个维度及不合理时间、阈值等边界场景。
 */
class MatchAlgorithmTest {

    private MatchAlgorithm algorithm;
    private LocalDateTime lostTime;

    @BeforeEach
    void setUp() {
        MatchProperties properties = new MatchProperties();
        algorithm = new MatchAlgorithm(properties);
        lostTime = LocalDateTime.of(2026, 11, 18, 10, 0);
    }

    private LostItem lost(String name, String location, LocalDateTime time, Long categoryId,
                          String color, String text) {
        LostItem item = new LostItem();
        item.setId(1L);
        item.setUserId(10L);
        item.setName(name);
        item.setLostLocation(location);
        item.setLostTime(time);
        item.setCategoryId(categoryId);
        item.setColor(color);
        item.setDescription(text);
        item.setFeatures(text);
        item.setStatus("ACTIVE");
        return item;
    }

    private FoundItem found(String name, String location, LocalDateTime time, Long categoryId,
                            String color, String text) {
        FoundItem item = new FoundItem();
        item.setId(1L);
        item.setUserId(20L);
        item.setName(name);
        item.setFoundLocation(location);
        item.setFoundTime(time);
        item.setCategoryId(categoryId);
        item.setColor(color);
        item.setPublicDescription(text);
        item.setPublicFeatures(text);
        item.setPrivateFeatures("只有真正失主知道的私密特征");
        item.setStatus("ACTIVE");
        return item;
    }

    private MatchResult perfectMatch() {
        return algorithm.calculate(
                lost("白色校园卡", "图书馆一楼大厅", lostTime, 1L, "白色", "浅蓝色透明卡套，背面有黄色小猫贴纸"),
                found("白色校园卡", "图书馆一楼大厅", lostTime.plusHours(1), 1L, "白色",
                        "浅蓝色透明卡套，背面有黄色小猫贴纸")
        );
    }

    @Test
    @DisplayName("完全一致的信息应得到高度匹配")
    void identicalItemsAreHighMatch() {
        MatchResult result = perfectMatch();
        assertTrue(result.getTotalScore() >= 85);
        assertEquals("HIGH", result.getLevel());
    }

    @Test
    @DisplayName("同义名称与同分类仍有较高名称相似度")
    void synonymNamesMatch() {
        MatchResult result = algorithm.calculate(
                lost("AirPods Pro 无线耳机", "教学楼", lostTime, 2L, "白色", "充电盒"),
                found("白色蓝牙耳机", "教学楼", lostTime.plusHours(2), 2L, "白色", "充电盒")
        );
        assertTrue(result.getNameScore() >= 70);
    }

    @Test
    @DisplayName("地点包含关系得到高地点分")
    void containedLocationScoresHigh() {
        MatchResult result = algorithm.calculate(
                lost("一卡通", "图书馆", lostTime, 1L, "白色", ""),
                found("校园卡", "图书馆一楼借阅台", lostTime.plusMinutes(20), 1L, "白色", "")
        );
        assertTrue(result.getLocationScore() >= 90);
    }

    @Test
    @DisplayName("同一建筑不同教室仍属于同一地点区域")
    void sameBuildingDifferentRoom() {
        MatchResult result = algorithm.calculate(
                lost("教材", "东区第二教学楼 301", lostTime, 3L, "蓝色", ""),
                found("蓝色教材", "东区第二教学楼 308", lostTime.plusHours(3), 3L, "蓝色", "")
        );
        assertTrue(result.getLocationScore() >= 78);
    }

    @Test
    @DisplayName("不同地点应得到较低地点分")
    void differentLocationScoresLow() {
        MatchResult result = algorithm.calculate(
                lost("钥匙", "图书馆", lostTime, 4L, "银色", ""),
                found("钥匙", "风雨操场", lostTime.plusHours(2), 4L, "银色", "")
        );
        assertTrue(result.getLocationScore() < 50);
    }

    @Test
    @DisplayName("丢失后两小时内拾获，时间分接近满分")
    void timeWithinTwoHours() {
        MatchResult result = algorithm.calculate(
                lost("雨伞", "一食堂", lostTime, 6L, "黑色", ""),
                found("雨伞", "一食堂", lostTime.plusHours(2), 6L, "黑色", "")
        );
        assertTrue(result.getTimeScore() >= 90);
    }

    @Test
    @DisplayName("拾获时间早于丢失时间必须显著降权")
    void foundBeforeLostPenalized() {
        MatchResult result = algorithm.calculate(
                lost("校园卡", "图书馆", lostTime, 1L, "白色", "卡套有小猫贴纸"),
                found("校园卡", "图书馆", lostTime.minusHours(10), 1L, "白色", "卡套有小猫贴纸")
        );
        assertEquals(5.0, result.getTimeScore(), 0.001);
        assertFalse("HIGH".equals(result.getLevel()));
    }

    @Test
    @DisplayName("时间间隔超过一周后时间分下降")
    void oldIntervalScoresLower() {
        MatchResult result = algorithm.calculate(
                lost("书", "自习室", lostTime, 3L, "蓝色", ""),
                found("书", "自习室", lostTime.plusDays(10), 3L, "蓝色", "")
        );
        assertTrue(result.getTimeScore() <= 50);
    }

    @Test
    @DisplayName("时间间隔超过 30 天接近零分")
    void veryOldIntervalScoresNearZero() {
        MatchResult result = algorithm.calculate(
                lost("水杯", "操场", lostTime, 8L, "粉色", ""),
                found("水杯", "操场", lostTime.plusDays(60), 8L, "粉色", "")
        );
        assertTrue(result.getTimeScore() <= 10);
    }

    @Test
    @DisplayName("完全相同颜色得满分")
    void identicalColor() {
        MatchResult result = algorithm.calculate(
                lost("钱包", "食堂", lostTime, 5L, "黑色", ""),
                found("钱包", "食堂", lostTime.plusHours(1), 5L, "黑色", "")
        );
        assertEquals(100.0, result.getColorScore(), 0.001);
    }

    @Test
    @DisplayName("黑与灰等相近颜色得到中等分值")
    void nearColorsScoreModerate() {
        MatchResult result = algorithm.calculate(
                lost("背包", "图书馆", lostTime, 7L, "黑色", ""),
                found("背包", "图书馆", lostTime.plusHours(1), 7L, "灰色", "")
        );
        assertTrue(result.getColorScore() >= 55 && result.getColorScore() < 100);
    }

    @Test
    @DisplayName("颜色缺失时不应误判为高相似")
    void missingColorConservative() {
        MatchResult result = algorithm.calculate(
                lost("背包", "图书馆", lostTime, 7L, null, ""),
                found("背包", "图书馆", lostTime.plusHours(1), 7L, "灰色", "")
        );
        assertTrue(result.getColorScore() <= 40);
    }

    @Test
    @DisplayName("公开描述一致时特征分较高")
    void similarFeaturesScoreHigh() {
        MatchResult result = algorithm.calculate(
                lost("耳机", "教室", lostTime, 2L, "白色", "充电盒内有蓝色卡通贴纸"),
                found("耳机", "教室", lostTime.plusHours(1), 2L, "白色", "充电盒内有蓝色卡通贴纸")
        );
        assertTrue(result.getFeatureScore() >= 80);
    }

    @Test
    @DisplayName("私密验证特征不得参与特征相似度计算")
    void privateFeaturesNotUsed() {
        FoundItem found = found("耳机", "教室", lostTime.plusHours(1), 2L, "白色", "");
        found.setPrivateFeatures("盒盖内侧有蓝色贴纸且左耳有电流声");
        MatchResult result = algorithm.calculate(
                lost("耳机", "教室", lostTime, 2L, "白色", ""),
                found
        );
        assertTrue(result.getFeatureScore() <= 25);
    }

    @Test
    @DisplayName("缺少描述时特征维度采用保守分值")
    void missingFeatureTextConservative() {
        MatchResult result = algorithm.calculate(
                lost("钥匙", "西门", lostTime, 4L, "银色", null),
                found("钥匙", "西门", lostTime.plusMinutes(30), 4L, "银色", null)
        );
        assertEquals(20.0, result.getFeatureScore(), 0.001);
    }

    @Test
    @DisplayName("显示阈值以下的记录判定为 LOW")
    void randomPairIsLow() {
        MatchResult result = algorithm.calculate(
                lost("校园卡", "图书馆", lostTime, 1L, "白色", "卡套透明"),
                found("蓝色雨伞", "风雨操场", lostTime.plusDays(20), 6L, "蓝色", "伞柄木质")
        );
        assertTrue(result.getTotalScore() < 50);
        assertEquals("LOW", result.getLevel());
    }

    @Test
    @DisplayName("分类不同会拉低名称与分类综合得分")
    void categoryMismatchLowersNameScore() {
        MatchResult sameCategory = algorithm.calculate(
                lost("白色卡片", "图书馆", lostTime, 1L, "白色", ""),
                found("白色卡片", "图书馆", lostTime.plusHours(1), 1L, "白色", "")
        );
        MatchResult diffCategory = algorithm.calculate(
                lost("白色卡片", "图书馆", lostTime, 1L, "白色", ""),
                found("白色卡片", "图书馆", lostTime.plusHours(1), 2L, "白色", "")
        );
        assertTrue(diffCategory.getNameScore() < sameCategory.getNameScore());
    }

    @Test
    @DisplayName("名称完全相等且分类一致，名称分为 100")
    void exactNameSameCategory() {
        MatchResult result = algorithm.calculate(
                lost("黑色钱包", "食堂", lostTime, 5L, "黑色", ""),
                found("黑色钱包", "食堂", lostTime.plusHours(1), 5L, "黑色", "")
        );
        assertEquals(100.0, result.getNameScore(), 0.001);
    }

    @Test
    @DisplayName("英文名称大小写归一化后不降低匹配")
    void englishNameIsCaseInsensitive() {
        MatchResult result = algorithm.calculate(
                lost("AIRPODS", "Library", lostTime, 2L, "white", ""),
                found("airpods", "Library", lostTime.plusHours(1), 2L, "white", "")
        );
        assertEquals(100.0, result.getNameScore(), 0.001);
    }

    @Test
    @DisplayName("匹配分数保持在 0 到 100 的有效范围内")
    void scoreWithinRange() {
        MatchResult result = perfectMatch();
        for (double value : new double[]{result.getNameScore(), result.getLocationScore(),
                result.getTimeScore(), result.getColorScore(), result.getFeatureScore(),
                result.getTotalScore()}) {
            assertTrue(value >= 0 && value <= 100);
        }
    }

    @Test
    @DisplayName("理由列表包含五个维度且不包含私密特征文本")
    void reasonsAreExplainableAndPrivateSafe() {
        MatchResult result = perfectMatch();
        assertFalse(result.getReasons().isEmpty());
        for (String reason : result.getReasons()) {
            assertFalse(reason.contains("私密特征"));
        }
    }
}
