package io.github.shlouie1;

import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import java.lang.String;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

public class OutputHandler {
        public String status;

        public String errorMessage;
        public final String errorStatus = "ERROR";
        public final String okayStatus = "OK";

        public void setErrorMessage(String errorMessage) {
                this.errorMessage = errorMessage;
        }
        public String getErrorMessage() {
                return errorMessage;
        }

        public String getStatus() {
                return status;
        }
        public void setStatus(String status) {
                this.status = status;
        }
        protected Map results;

        public static void main(String[] args) {
                OutputHandler out = new OutputHandler();
                OutputHandler.SummaryParser sum = out.new SummaryParser();
                OutputHandler.OverviewParser over = out.new OverviewParser();
                OutputHandler.Reader read = out.new Reader();
                over.parser();
                String foo = read.overviewReader("market_cap");
                System.out.println(foo);
        }

        interface Parser {
                public void parser();
        }

        class OverviewParser implements Parser {

                protected final String RESULTS_KEY = "results";
                protected JSONObject jp;
                protected Object placeHolder;

                //parses JSON file to Map object 'results' using JSONParser 'jp'
                //Used JSONMap as opposed to JSONParser because lookup time for reader() should be faster
                @Override
                public void parser() {

                        try {
                                placeHolder = new JSONParser().parse(new FileReader("overviewOutput.json"));
                                jp = (JSONObject) placeHolder;
                        } catch (ParseException e) {
                                e.printStackTrace();
                        } catch (IOException e) {
                                e.printStackTrace();
                        }

                        setStatus((String) jp.get("status"));

                        //if our request fails throw exception
                        if (getStatus().equals(errorStatus)) {
                                setErrorMessage((String) jp.get(errorStatus));
                                throw new ErrorStatusException(getErrorMessage());
                        }

                        //stores results of overview request in map object of 'results'
                        results = (Map) jp.get(RESULTS_KEY);
                }


        }

        class SummaryParser implements Parser {

                protected JSONObject jp;
                protected Object placeHolder;

                //parses JSON file to Map object 'results' using JSONParser 'jp'
                //Used JSONMap as opposed to JSONParser because lookup time for reader() should be faster
                @Override
                public void parser() {

                        try {
                                placeHolder = new JSONParser().parse(new FileReader("overviewOutput.json"));
                                jp = (JSONObject) placeHolder;
                        } catch (ParseException e) {
                                e.printStackTrace();
                        } catch (IOException e) {
                                e.printStackTrace();
                        }

                        setStatus((String) jp.get("status"));

                        //checks for status (can be "OK" or "ERROR"
                        if (getStatus().equals(errorStatus)) {
                                setErrorMessage((String) jp.get(errorStatus));
                                throw new ErrorStatusException(getErrorMessage());
                        }

                        //stores results of summary request in map object of 'results'
                        results = jp;
                }

        }

        protected class Reader {

                /*
                the definitiion of parentReader used to be in both summaryReader and overviewReader
                however this parentReader method now exists and those methods just call parentReader
                could revert back to the composition > inheritance, but for now stick with this way
                */

                public String parentReader(String key) {
                        String testKey = key;
                        try {
                                key = toString(results.get(key));

                                if (key == null) {
                                        throw new InvalidKeyException("There is no key by that name!");
                                }
                                else if (!overviewFields.isValidKey(testKey) && key != null) {
                                        throw new InvalidKeyException("We do not care about that key right now!");
                                }
                                else {
                                        return key;
                                }

                        } catch (NullPointerException e) {
                                throw new ParserUncalledException("Parser not called yet!");
                        }
                }

                //finds type to avoid ClassCastException
                public static <T> String toString(T value) {
                        try {
                                String test = (String) value;
                                if (test instanceof String) {
                                        return test;
                                }
                        } catch (ClassCastException e) {
                                try {
                                        Double test = (double) value;
                                        if (test instanceof Double) {
                                                return String.valueOf(test);
                                        }
                                } catch (Exception ex) {
                                        Long test = (long) value;
                                        if (test instanceof Long) {
                                                return String.valueOf(test);
                                        }
                                }
                        }
                        return null;
                }



                public String overviewReader(String key) {
                        return parentReader(key);
                }

                //designates important fields for overview request
                //overviewReader must use one of these fields or InvalidKeyException is thrown
                public enum overviewFields {
                        ticker,
                        name,
                        locale,
                        market_cap,
                        description,
                        homepage_url,
                        share_class_shares_outstanding,
                        weighted_shares_outstanding;


                        static String[] fields = new String[overviewFields.values().length];

                        public static void setup() {
                                int counter = 0;
                                for (overviewFields field : overviewFields.values()) {
                                        fields[counter] = field.toString();
                                        counter++;
                                }
                        }

                        public static boolean isValidKey(String key) {
                                setup();
                                for (String field : fields) {
                                        if (field.equals(key)) {
                                                return true;
                                        }
                                }
                                return false;
                        }

                }

// ******************************************************************************************************************//
                                         //separates summary and overview//

                public String summaryReader(String key) {
                        return parentReader(key);
                }

                //designates important fields (every field) for summary request
                //overviewReader must use one of these fields or InvalidKeyException is thrown
                public enum summaryFields {
                        status,
                        from,
                        symbol,
                        open,
                        high,
                        low,
                        close,
                        volume,
                        afterHours,
                        preMarket;

                        public static String toString(summaryFields field) {
                                return field.toString();
                        }

                        static String[] fields = new String[summaryFields.values().length];

                        public static void setup() {
                                int counter = 0;
                                for (summaryFields field : summaryFields.values()) {
                                        fields[counter] = field.toString();
                                        counter++;
                                }
                        }

                        public static boolean isValidKey(String key) {
                                setup();
                                for (String field : fields) {
                                        if (field.equals(key)) {
                                                return true;
                                        }
                                }
                                return false;
                        }
                }
        }

}
