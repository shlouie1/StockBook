package io.github.shlouie1;



import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import java.lang.String;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

public class OutputParser {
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

        interface Parser {
                public String reader(Enum<?> e);
                public void parser();
        }

        class OverviewParser implements Parser {

                public enum keyNames {
                        ticker,
                        name,
                        locale,
                        market_cap,
                        description,
                        homepage_url,
                        share_class_shares_outstanding,
                        weighted_shares_outstanding;

                        public static String getKey(keyNames keys) {
                                return keys.toString();
                        }
                }


                protected final String RESULTS = "results";
                protected JSONObject jp;
                protected Map results;


                //reads the results of a key that's passed in
                //parser() must be called first
                @Override
                public String reader(Enum e) {
                        String tryKey = keyNames.getKey();
                        try {
                                return (String) results.get(tryKey);
                        } catch (IllegalArgumentException e) {
                                System.out.println("Tried key of \"" + tryKey + "\" : It is invalid");
                                return null;
                        } catch (NullPointerException e) {
                                System.out.println("Parser not called yet!");
                                return null;
                        }
                }

                //parses JSON file to Map object 'results' using JSONParser 'jp'
                //Used JSONMap as opposed to JSONParser because lookup time for reader() should be faster
                @Override
                public void parser() {

                        try {
                                Object obj = new JSONParser().parse(new FileReader("overviewOutput.json"));
                                jp = (JSONObject) obj;

                                //if our request fails throw exception
                                setStatus((String) jp.get("status"));

                                if (getStatus().equals(errorStatus)) {
                                        setErrorMessage((String) jp.get(errorStatus));
                                        throw new ErrorStatusException(getErrorMessage());
                                }

                                //stores results of overview request
                                results = (Map) jp.get(RESULTS);

                        } catch (ParseException e) {
                                e.printStackTrace();
                        } catch (IOException e) {
                                e.printStackTrace();
                        }
                }


        }

        class SummaryParser implements Parser {
                protected JSONObject jp;
                protected Map results;




                //reads the results of a key that's passed in
                //parser() must be called first
                @Override
                public String reader(String key) {

                        try {
                                return (String) results.get(tryKey);
                        } catch (IllegalArgumentException e) {
                                System.out.println("Tried key of \"" + tryKey + "\" : It is invalid");
                                return null;
                        } catch (NullPointerException e) {
                                System.out.println("Parser not called yet!");
                                return null;
                        }
                }

                //parses JSON file to Map object 'results' using JSONParser 'jp'
                //Used JSONMap as opposed to JSONParser because lookup time for reader() should be faster
                @Override
                public void parser() {

                        try {
                                Object obj = new JSONParser().parse(new FileReader("summaryOutput.json"));
                                jp = (JSONObject) obj;

                                //if our request fails throw exception
                                setStatus((String) jp.get("status"));

                                if (getStatus().equals(errorStatus)) {
                                        setErrorMessage((String) jp.get(errorStatus));
                                        throw new ErrorStatusException(getErrorMessage());
                                }

                                //stores results of summary request in map
                                results = jp;

                        } catch (ParseException e) {
                                e.printStackTrace();
                        } catch (IOException e) {
                                e.printStackTrace();
                        }
                }

        }

        public static void main(String[] args)  {
                OutputParser out = new OutputParser();
                OutputParser.SummaryParser sum = out.new SummaryParser();
                try {
                        sum.parser();
                } catch (Exception e) {
                        e.printStackTrace();
                }
        }

}
