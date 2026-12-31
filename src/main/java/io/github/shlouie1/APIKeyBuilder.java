package io.github.shlouie1;

import io.github.cdimascio.dotenv.Dotenv;


public class APIKeyBuilder {
    private String API_KEY;

    //getters and setters for API key
    //API key is parsed from environment file

    private void setAPI_KEY() {
        Dotenv dotenv = Dotenv.configure()
                .filename("ini.env")
                .load();
        String api = dotenv.get("MASSIVE_STOCK_API_KEY");
        this.API_KEY = api;
    }

    public String getAPI_KEY() {
        return API_KEY;
    }

    APIKeyBuilder() {
        setAPI_KEY();
    }

}
