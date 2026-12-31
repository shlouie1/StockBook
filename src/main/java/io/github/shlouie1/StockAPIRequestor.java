package io.github.shlouie1;

import java.io.File;
import java.lang.ProcessBuilder;

//This class has constructors for (ticker) and (ticker + date) of a specific stock
//                                  |-> Overview     |-> Overview & Summary
//HTTP GET request using API key from APIKeyBuild is added to {type}Output.json

public class StockAPIRequestor {

    private APIKeyBuilder builder = new APIKeyBuilder();
    private String key;
    private String ticker;
    private String date;

    // public getters and setters for initilization and subclass
    public void setTicker(String ticker){this.ticker = ticker;}
    public String getTicker() {
        return ticker;
    }

    public void setDate(String date) {
        this.date = date;
    }
    public String getDate() {
        return date;
    }


    private void setKey(String key) {
        this.key = key;
    }
    protected String getKey() { return key; }

    StockAPIRequestor(String ticker) {
        setKey(builder.getAPI_KEY());
        setTicker(ticker);
    }

    StockAPIRequestor(String ticker, String date) {
        setKey(builder.getAPI_KEY());
        setTicker(ticker);
        setDate(date);
    }

    public static void main(String[] args) {
        StockAPIRequestor requestor = new StockAPIRequestor("AAPL", "2026-05-04");
        StockAPIRequestor.Command command = requestor.new Command();
    }

    class Command {
        private final String COMMAND = "curl";
        private final String FLAG = "-X";
        private final String TYPE = "GET";
        private final String TICKER = getTicker();
        private final String DATE = getDate();
        private final String KEY = getKey();

        public String tickerOverviewCommandBuilder() {
            //Documentation found at https://massive.com/docs/rest/stocks/tickers/ticker-overview

            String queryURL =  "https://api.massive.com/v3/reference/tickers/";
            if (date == null) {
                queryURL  += ticker + "?apiKey=" + key;
            }
            else {
                queryURL  += ticker + "?date=" + date + "&apiKey=" + key;
            }
            return queryURL;

        }

        public void tickerOverviewRequestor() {
            //curl process to request ticker overview
            try {
                String queryURL = tickerOverviewCommandBuilder();

                ProcessBuilder processBuilder = new ProcessBuilder(COMMAND, FLAG, TYPE, queryURL);

                File outputFile = new File("overviewOutput.json");
                processBuilder.redirectOutput(outputFile);

                File errorFile = new File("APIError.log");
                processBuilder.redirectError(errorFile);

                Process process = processBuilder.start();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        public String dailyTickerSummaryCommandBuilder() {
            String queryURL = "https://api.massive.com/v1/open-close/";

            //Documentation found at https://massive.com/docs/rest/stocks/aggregates/daily-ticker-summary

            queryURL = queryURL + ticker + "/" + date + "?adjusted=true&apiKey=" + KEY;
            return queryURL;

        }

        public void dailyTickerSummaryRequestor() {
            //curl process to request ticker summary
            try {
                String queryURL = dailyTickerSummaryCommandBuilder();

                ProcessBuilder processBuilder = new ProcessBuilder(COMMAND, FLAG, TYPE, queryURL);

                File outputFile = new File("summaryOutput.json");
                processBuilder.redirectOutput(outputFile);

                File errorFile = new File("APIError.log");
                processBuilder.redirectError(errorFile);

                Process process = processBuilder.start();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
