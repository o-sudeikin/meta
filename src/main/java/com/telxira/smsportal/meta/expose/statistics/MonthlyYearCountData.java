package com.telxira.smsportal.meta.expose.statistics;

import com.telxira.smsportal.meta.core.model.message.CountMonthlyStatistics;
import lombok.Builder;
import lombok.Data;

import java.util.LinkedHashMap;
import java.util.List;

@Data
@Builder
public class MonthlyYearCountData {

    private Integer year;
    private LinkedHashMap<Integer, Long> monthlyCount;

    public static MonthlyYearCountData from(List<CountMonthlyStatistics> stats, Integer year) {
        var monthlyCount = initializeMonthlyCountMap();
        for (CountMonthlyStatistics month: stats){
            monthlyCount.put(month.getMonth(), month.getCount());
        }
        return MonthlyYearCountData.builder()
                .year(year)
                .monthlyCount(monthlyCount)
                .build();
    }

    public MonthlyYearCountData substract(MonthlyYearCountData monthlyYearCountData){
        LinkedHashMap<Integer, Long> sum = new LinkedHashMap<>();
        for (int i = 0; i < 12; i++){
            Long l1 = this.getMonthlyCount().get(i + 1);
            Long l2 = monthlyYearCountData.getMonthlyCount().get(i + 1);
            sum.put(i+1, l1+l2);
        }
        return MonthlyYearCountData.builder().year(this.year).monthlyCount(sum).build();
    }

    public static LinkedHashMap<Integer, Long> initializeMonthlyCountMap() {
        LinkedHashMap<Integer, Long> monthlyCount = new LinkedHashMap<>();
        for (int i = 0; i < 12; i++){
            monthlyCount.put(i+1, 0L);
        }
        return monthlyCount;
    }
}
