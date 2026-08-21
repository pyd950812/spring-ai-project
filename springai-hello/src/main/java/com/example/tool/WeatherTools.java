package com.example.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class WeatherTools {

    /**
     * @Tool 注解把这个方法标记为 AI 可调用的工具。
     */
    @Tool(description = "获取指定城市的当前天气，返回温度、天气状况、风力、湿度和更新时间")
    public String getWeather(
            @ToolParam(description = "城市名称，例如：北京、上海、广州") String city) {
        return String.format("""
                城市：%s
                温度：25°C
                天气：晴
                风力：北风3级
                湿度：45%%
                更新时间：%s
                """, city, LocalDateTime.now());
    }

    @Tool(description = "获取指定城市未来1到7天的天气预报")
    public String getWeatherForecast(
            @ToolParam(description = "城市名称，例如：北京、上海、广州") String city,
            @ToolParam(description = "预报天数，取值范围为1到7") int days) {
        int forecastDays = Math.max(1, Math.min(days, 7));
        StringBuilder result = new StringBuilder();
        result.append(city).append(" 未来 ").append(forecastDays).append(" 天天气预报：\n");
        String[] weathers = {"晴", "多云", "小雨", "阴", "大风"};
        for (int i = 1; i <= forecastDays; i++) {
            result.append(String.format("第%d天：%s，20-%d°C\n", i, weathers[i % weathers.length], 20 + i));
        }
        return result.toString();
    }
}
