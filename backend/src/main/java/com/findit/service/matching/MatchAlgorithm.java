package com.findit.service.matching;

import com.findit.config.MatchProperties;
import com.findit.entity.FoundItem;
import com.findit.entity.LostItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 可解释的加权多特征匹配算法。
 * S = 0.30N + 0.25L + 0.20T + 0.15C + 0.10D
 * 算法只读取招领信息的公开描述与公开特征，绝不读取 privateFeatures。
 */
@Component
@RequiredArgsConstructor
public class MatchAlgorithm {

    private final MatchProperties properties;

    private static final List<String> PLACE_KEYWORDS = Arrays.asList(
            "图书馆", "食堂", "教学楼", "实验楼", "宿舍", "操场", "体育场", "体育馆",
            "活动中心", "行政楼", "报告厅", "快递站", "停车区", "校门", "西门", "东门",
            "南门", "北门", "篮球场", "网球场", "游泳馆", "校医院", "咖啡厅", "自习室"
    );

    private static final List<String> DOMAIN_TERMS = Arrays.asList(
            "校园卡", "学生证", "身份证", "银行卡", "一卡通", "耳机", "手机", "电脑", "平板",
            "充电宝", "充电器", "数据线", "键盘", "鼠标", "U盘", "钥匙", "雨伞", "雨衣",
            "钱包", "卡包", "水杯", "保温杯", "杯子", "教材", "课本", "笔记本", "书包",
            "外套", "卫衣", "围巾", "帽子", "眼镜", "手表", "手链", "球拍", "篮球", "足球",
            "哑铃", "证件", "雨具", "护照", "饭卡", "门禁卡"
    );

    /**
     * 同义词规范化：只用于文本比较，不改变数据库中的原始内容。
     */
    private static final Map<String, String> TEXT_SYNONYMS = new LinkedHashMap<>();

    static {
        TEXT_SYNONYMS.put("airpods", "耳机");
        TEXT_SYNONYMS.put("蓝牙耳机", "耳机");
        TEXT_SYNONYMS.put("无线耳机", "耳机");
        TEXT_SYNONYMS.put("一卡通", "校园卡");
        TEXT_SYNONYMS.put("饭卡", "校园卡");
        TEXT_SYNONYMS.put("门禁卡", "校园卡");
        TEXT_SYNONYMS.put("锁匙", "钥匙");
        TEXT_SYNONYMS.put("折叠伞", "雨伞");
        TEXT_SYNONYMS.put("自动伞", "雨伞");
        TEXT_SYNONYMS.put("保温杯", "水杯");
        TEXT_SYNONYMS.put("运动水杯", "水杯");
        TEXT_SYNONYMS.put("手提电脑", "电脑");
        TEXT_SYNONYMS.put("笔记本电脑", "电脑");
        TEXT_SYNONYMS.put("充电宝", "移动电源");
        TEXT_SYNONYMS.put("教材", "书");
        TEXT_SYNONYMS.put("课本", "书");
    }

    private static final Map<String, String> COLOR_GROUPS = new LinkedHashMap<>();

    static {
        putColors(COLOR_GROUPS, "黑色", "黑", "黑色", "炭黑", "曜石黑", "black");
        putColors(COLOR_GROUPS, "白色", "白", "白色", "米白", "米白色", "象牙白", "white");
        putColors(COLOR_GROUPS, "灰色", "灰", "灰色", "深灰", "深灰色", "浅灰", "浅灰色", "银灰", "银灰色", "gray", "grey");
        putColors(COLOR_GROUPS, "蓝色", "蓝", "蓝色", "深蓝", "深蓝色", "浅蓝", "浅蓝色", "天蓝", "天蓝色", "宝蓝", "宝蓝色", "牛仔蓝", "blue");
        putColors(COLOR_GROUPS, "紫色", "紫", "紫色", "浅紫", "浅紫色", "深紫", "深紫色", "香芋紫", "purple");
        putColors(COLOR_GROUPS, "粉色", "粉", "粉色", "浅粉", "浅粉色", "樱花粉", "pink");
        putColors(COLOR_GROUPS, "红色", "红", "红色", "深红", "深红色", "酒红", "酒红色", "red");
        putColors(COLOR_GROUPS, "橙色", "橙", "橙色", "橘色", "橘黄色", "orange");
        putColors(COLOR_GROUPS, "黄色", "黄", "黄色", "明黄", "明黄色", "yellow");
        putColors(COLOR_GROUPS, "绿色", "绿", "绿色", "深绿", "深绿色", "墨绿", "墨绿色", "薄荷绿", "green");
        putColors(COLOR_GROUPS, "棕色", "棕", "棕色", "咖啡色", "卡其色", "米色", "驼色", "brown");
        putColors(COLOR_GROUPS, "银色", "银", "银色", "银白", "银白色", "silver");
        putColors(COLOR_GROUPS, "金色", "金", "金色", "香槟金", "香槟金色", "gold");
        putColors(COLOR_GROUPS, "透明", "透明", "透明色", "clear", "transparent");
        putColors(COLOR_GROUPS, "多色", "多色", "彩色", "拼色", "multicolor");
    }

    private static final Map<String, Set<String>> NEAR_COLORS = new LinkedHashMap<>();

    static {
        NEAR_COLORS.put("黑色", Set.of("灰色", "蓝色", "棕色"));
        NEAR_COLORS.put("白色", Set.of("灰色", "银色", "棕色", "透明"));
        NEAR_COLORS.put("灰色", Set.of("黑色", "白色", "银色"));
        NEAR_COLORS.put("蓝色", Set.of("紫色", "黑色", "白色"));
        NEAR_COLORS.put("紫色", Set.of("蓝色", "粉色"));
        NEAR_COLORS.put("红色", Set.of("粉色", "橙色", "棕色"));
        NEAR_COLORS.put("粉色", Set.of("红色", "紫色", "白色"));
        NEAR_COLORS.put("棕色", Set.of("橙色", "黑色", "黄色"));
        NEAR_COLORS.put("银色", Set.of("白色", "灰色", "金色"));
        NEAR_COLORS.put("金色", Set.of("黄色", "银色", "棕色"));
        NEAR_COLORS.put("黄色", Set.of("金色", "橙色", "棕色"));
    }

    private static void putColors(Map<String, String> map, String canonical, String... aliases) {
        for (String alias : aliases) {
            map.put(alias, canonical);
        }
    }

    public MatchResult calculate(LostItem lost, FoundItem found) {
        List<String> reasons = new ArrayList<>();

        double nameScore = nameSimilarity(lost.getName(), found.getName(),
                lost.getCategoryId(), found.getCategoryId(), reasons);
        double locationScore = locationSimilarity(lost.getLostLocation(), found.getFoundLocation(), reasons);
        double timeScore = timeSimilarity(lost.getLostTime(), found.getFoundTime(), reasons);
        double colorScore = colorSimilarity(lost.getColor(), found.getColor(), reasons);
        double featureScore = featureSimilarity(
                joinText(lost.getDescription(), lost.getFeatures()),
                joinText(found.getPublicDescription(), found.getPublicFeatures()),
                reasons);

        double weightSum = properties.totalWeight();
        double total = (properties.getNameWeight() * nameScore
                + properties.getLocationWeight() * locationScore
                + properties.getTimeWeight() * timeScore
                + properties.getColorWeight() * colorScore
                + properties.getFeatureWeight() * featureScore) / weightSum;
        total = round(total);
        String level = levelOf(total);

        MatchResult result = new MatchResult(
                round(nameScore), round(locationScore), round(timeScore),
                round(colorScore), round(featureScore), total, level, reasons);
        return result;
    }

    private double nameSimilarity(String lostName, String foundName, Long lostCategoryId,
                                  Long foundCategoryId, List<String> reasons) {
        String a = normalizeText(lostName);
        String b = normalizeText(foundName);
        double textScore;
        if (!StringUtils.hasText(a) || !StringUtils.hasText(b)) {
            textScore = 0;
        } else if (a.equals(b)) {
            textScore = 100;
        } else if (a.contains(b) || b.contains(a)) {
            textScore = 90;
        } else {
            List<String> commonTerms = commonDomainTerms(a, b);
            if (!commonTerms.isEmpty()) {
                int longest = commonTerms.stream().mapToInt(String::length).max().orElse(0);
                textScore = Math.min(95, 76 + commonTerms.size() * 5 + Math.min(8, longest * 2));
            } else {
                textScore = charBigramSimilarity(a, b);
            }
        }
        boolean sameCategory = lostCategoryId != null && lostCategoryId.equals(foundCategoryId);
        double categoryScore = sameCategory ? 100 : (lostCategoryId != null && foundCategoryId != null ? 25 : 40);
        double score = textScore * 0.70 + categoryScore * 0.30;

        if (textScore >= 90 && sameCategory) {
            reasons.add("物品名称高度一致，且属于同一分类");
        } else if (textScore >= 75 && sameCategory) {
            reasons.add("物品名称包含相同核心关键词，分类一致");
        } else if (sameCategory && textScore >= 45) {
            reasons.add("同一分类，名称存在一定相似度");
        } else if (textScore < 40) {
            reasons.add("名称与分类相似度较低");
        } else {
            reasons.add("名称或分类存在部分相似");
        }
        return clamp(score);
    }

    private double locationSimilarity(String lostLocation, String foundLocation, List<String> reasons) {
        String a = normalizeText(lostLocation);
        String b = normalizeText(foundLocation);
        if (!StringUtils.hasText(a) || !StringUtils.hasText(b)) {
            reasons.add("地点信息不足，按保守分值计算");
            return 40;
        }
        if (a.equals(b)) {
            reasons.add("丢失地点与拾获地点完全一致");
            return 100;
        }
        if (a.contains(b) || b.contains(a)) {
            reasons.add("地点名称互相包含，很可能位于同一位置");
            return 90;
        }
        Set<String> commonPlaces = commonPlaceKeywords(a, b);
        if (!commonPlaces.isEmpty()) {
            reasons.add("地点均涉及「" + String.join("、", commonPlaces) + "」，属于同一校园区域");
            return 78 + Math.min(10, commonPlaces.size() * 4);
        }
        double similarity = charBigramSimilarity(a, b);
        if (similarity >= 60) {
            reasons.add("地点文本存在部分相似");
            return Math.min(62, similarity);
        }
        reasons.add("丢失地点与拾获地点差异较大");
        return Math.min(45, similarity * 0.7);
    }

    private double timeSimilarity(LocalDateTime lostTime, LocalDateTime foundTime, List<String> reasons) {
        if (lostTime == null || foundTime == null) {
            reasons.add("时间信息不足，按较低分值计算");
            return 20;
        }
        long minutes = Duration.between(lostTime, foundTime).toMinutes();
        if (minutes < 0) {
            reasons.add("拾获时间早于丢失时间，时间线异常，降低匹配度");
            return 5;
        }
        long hours = minutes / 60;
        if (minutes <= 60) {
            reasons.add("拾获时间与丢失时间在 1 小时内，时间线非常合理");
            return 100;
        }
        if (minutes <= 6 * 60) {
            reasons.add("拾获时间晚于丢失时间约 " + hours + " 小时，时间较为合理");
            return 96;
        }
        if (minutes <= 24 * 60) {
            reasons.add("拾获时间与丢失时间在同一天内");
            return 90;
        }
        if (minutes <= 72 * 60) {
            reasons.add("拾获时间与丢失时间相差约 " + (minutes / (24 * 60)) + " 天");
            return 80;
        }
        if (minutes <= 7 * 24 * 60) {
            reasons.add("拾获时间与丢失时间相差一周内");
            return 65;
        }
        if (minutes <= 15 * 24 * 60) {
            reasons.add("拾获时间与丢失时间相隔较久");
            return 50;
        }
        if (minutes <= 30 * 24 * 60) {
            reasons.add("拾获时间与丢失时间相隔超过两周");
            return 35;
        }
        reasons.add("拾获时间与丢失时间间隔过大，时间相关性低");
        return 10;
    }

    private double colorSimilarity(String lostColor, String foundColor, List<String> reasons) {
        String a = normalizeColor(lostColor);
        String b = normalizeColor(foundColor);
        if (!StringUtils.hasText(a) || !StringUtils.hasText(b)) {
            reasons.add("颜色信息不完整");
            return 35;
        }
        if (a.equals(b)) {
            reasons.add("颜色描述一致");
            return 100;
        }
        if (NEAR_COLORS.getOrDefault(a, Set.of()).contains(b)
                || NEAR_COLORS.getOrDefault(b, Set.of()).contains(a)) {
            reasons.add("颜色相近，可能是光线或描述差异");
            return 62;
        }
        double similarity = charBigramSimilarity(a, b);
        if (similarity >= 60) {
            reasons.add("颜色文字存在相似的修饰描述");
            return Math.min(60, similarity);
        }
        reasons.add("颜色差异较明显");
        return 25;
    }

    private double featureSimilarity(String lostText, String foundText, List<String> reasons) {
        String a = normalizeText(lostText);
        String b = normalizeText(foundText);
        if (!StringUtils.hasText(a) || !StringUtils.hasText(b)) {
            reasons.add("公开特征信息不足，特征维度按低分处理");
            return 20;
        }
        double similarity = charBigramSimilarity(a, b);
        Set<String> distinctiveA = distinctiveBigrams(a);
        Set<String> distinctiveB = distinctiveBigrams(b);
        Set<String> intersection = new HashSet<>(distinctiveA);
        intersection.retainAll(distinctiveB);
        double keywordBonus = Math.min(12, intersection.size() * 2.0);
        double score = clamp(similarity * 0.92 + keywordBonus);
        if (score >= 70) {
            reasons.add("公开描述中的特征关键词有较多重合");
        } else if (score >= 40) {
            reasons.add("公开描述存在少量相同特征词");
        } else {
            reasons.add("公开描述特征重合较少");
        }
        return score;
    }

    private Set<String> distinctiveBigrams(String text) {
        Set<String> set = new HashSet<>();
        if (text.length() < 2) {
            if (!text.isEmpty()) {
                set.add(text);
            }
            return set;
        }
        for (int i = 0; i < text.length() - 1; i++) {
            String gram = text.substring(i, i + 2);
            // 去除过于泛化的双字组合，避免无意义地抬高特征分。
            if (!gram.equals("一个") && !gram.equals("可能") && !gram.equals("物品")
                    && !gram.equals("丢失") && !gram.equals("捡到") && !gram.equals("拾到")) {
                set.add(gram);
            }
        }
        return set;
    }

    private List<String> commonDomainTerms(String a, String b) {
        List<String> result = new ArrayList<>();
        for (String term : DOMAIN_TERMS) {
            String normalized = normalizeText(term);
            if (a.contains(normalized) && b.contains(normalized)) {
                result.add(term);
            }
        }
        return result;
    }

    private Set<String> commonPlaceKeywords(String a, String b) {
        Set<String> result = new HashSet<>();
        for (String keyword : PLACE_KEYWORDS) {
            String normalized = normalizeText(keyword);
            if (a.contains(normalized) && b.contains(normalized)) {
                result.add(keyword);
            }
        }
        return result;
    }

    private String joinText(String first, String second) {
        return (first == null ? "" : first) + " " + (second == null ? "" : second);
    }

    public String normalizeText(String text) {
        if (text == null) {
            return "";
        }
        String value = text.toLowerCase(Locale.ROOT);
        for (Map.Entry<String, String> entry : TEXT_SYNONYMS.entrySet()) {
            value = value.replace(entry.getKey(), entry.getValue());
        }
        return value.replaceAll("[^0-9a-z\\u4e00-\\u9fff]", "");
    }

    public String normalizeColor(String color) {
        if (color == null) {
            return "";
        }
        String value = normalizeText(color);
        return COLOR_GROUPS.getOrDefault(value, value);
    }

    public double charBigramSimilarity(String a, String b) {
        if (a == null || b == null || a.isEmpty() || b.isEmpty()) {
            return 0;
        }
        if (a.equals(b)) {
            return 100;
        }
        Set<String> gramsA = bigrams(a);
        Set<String> gramsB = bigrams(b);
        if (gramsA.isEmpty() || gramsB.isEmpty()) {
            return 0;
        }
        Set<String> intersection = new HashSet<>(gramsA);
        intersection.retainAll(gramsB);
        return (2.0 * intersection.size() / (gramsA.size() + gramsB.size())) * 100;
    }

    private Set<String> bigrams(String value) {
        Set<String> grams = new HashSet<>();
        if (value.length() == 1) {
            grams.add(value);
            return grams;
        }
        for (int i = 0; i < value.length() - 1; i++) {
            grams.add(value.substring(i, i + 2));
        }
        return grams;
    }

    private String levelOf(double total) {
        if (total >= properties.getHighThreshold()) {
            return "HIGH";
        }
        if (total >= properties.getMediumThreshold()) {
            return "MEDIUM";
        }
        if (total >= properties.getPossibleThreshold()) {
            return "POSSIBLE";
        }
        return "LOW";
    }

    private double clamp(double value) {
        return Math.max(0, Math.min(100, value));
    }

    private double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
