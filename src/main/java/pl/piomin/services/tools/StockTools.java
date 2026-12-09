package pl.piomin.services.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestClient;
import pl.piomin.services.functions.stock.StockResponse;
import pl.piomin.services.functions.stock.api.DailyStockData;
import pl.piomin.services.functions.stock.api.DailyShareQuote;
import pl.piomin.services.functions.stock.api.StockData;

import java.util.List;

public class StockTools {

    private static final Logger LOG = LoggerFactory.getLogger(StockTools.class);

    private final RestClient restClient;
    @Value("${STOCK_API_KEY:none}")
    String apiKey;

    public StockTools(RestClient restClient) {
        this.restClient = restClient;
    }

    @Tool(description = "Latest stock prices")
    public StockResponse getLatestStockPrices(@ToolParam(description = "Name of company") String company) {
        LOG.info("Get stock prices for: {}", company);
        StockData data = restClient.get()
                .uri("https://api.twelvedata.com/time_series?symbol={0}&interval=1min&outputsize=1&apikey={1}",
                        company, apiKey)
                .retrieve()
                .body(StockData.class);
        DailyStockData latestData = data.getValues().get(0);
        LOG.info("Get stock prices ({}) -> {}", company, latestData.getClose());
        return new StockResponse(Float.parseFloat(latestData.getClose()));
    }

    @Tool(description = "Historical daily stock prices")
    public List<DailyShareQuote> getHistoricalStockPrices(@ToolParam(description = "Search period in days") int days,
                                                          @ToolParam(description = "Name of company") String company) {
        LOG.info("Get historical stock prices: {} for {} days", company, days);
        StockData data = restClient.get()
                .uri("https://api.twelvedata.com/time_series?symbol={0}&interval=1day&outputsize={1}&apikey={2}",
                        company, days, apiKey)
                .retrieve()
                .body(StockData.class);
        return data.getValues().stream()
                .map(d -> new DailyShareQuote(company, Float.parseFloat(d.getClose()), d.getDatetime()))
                .toList();
    }
}
