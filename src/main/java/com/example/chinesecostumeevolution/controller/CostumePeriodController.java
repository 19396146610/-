package com.example.chinesecostumeevolution.controller;

import com.example.chinesecostumeevolution.entity.CostumePeriod;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * 中国服饰时期控制器，提供获取不同时期中国服饰列表和详情的API接口
 */

@RestController
@RequestMapping("/api/costume-periods")
public class CostumePeriodController {

    private static final List<CostumePeriod> costumePeriods = new ArrayList<>();

    static {
        // 初始化历史时期数据
        costumePeriods.add(new CostumePeriod(1L, "原始社会时期", "原始社会时期的服饰主要是用兽皮、树叶等自然材料制作，简单实用。"));
        costumePeriods.add(new CostumePeriod(2L, "夏商周时期", "夏商周时期的服饰开始形成制度，有了等级之分，上衣下裳是基本形式。"));
        costumePeriods.add(new CostumePeriod(3L, "春秋战国时期", "春秋战国时期，服饰风格多样，出现了深衣等新款式。"));
        costumePeriods.add(new CostumePeriod(4L, "秦汉时期", "秦汉时期的服饰更加规范化，深衣成为主流，丝绸之路的开通带来了异域风格。"));
        costumePeriods.add(new CostumePeriod(5L, "魏晋南北朝时期", "魏晋南北朝时期，服饰风格融合了胡汉文化，更加开放多样。"));
        costumePeriods.add(new CostumePeriod(6L, "隋唐时期", "隋唐时期，服饰华丽多彩，胡服流行，女子服饰开放大胆。"));
        costumePeriods.add(new CostumePeriod(7L, "宋元时期", "宋元时期，服饰风格趋于简约，理学影响下女子服饰更加保守。"));
        costumePeriods.add(new CostumePeriod(8L, "明清时期", "明清时期，服饰制度严格，满族服饰影响深远，出现了旗袍等经典款式。"));
        costumePeriods.add(new CostumePeriod(9L, "民国时期", "民国时期，西方服饰传入，中山装、旗袍成为主流。"));
        costumePeriods.add(new CostumePeriod(10L, "现代时期", "现代时期，服饰风格多样化，融合了传统与时尚元素。"));
    }

    @GetMapping
    public List<CostumePeriod> getAllCostumePeriods() {
        return costumePeriods;
    }

    @GetMapping("/{id}")
    public CostumePeriod getCostumePeriodById(@PathVariable Long id) {
        return costumePeriods.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
}
