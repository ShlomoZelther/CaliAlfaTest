package name.zelther;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();

        // read the input json
        List<InputMarket> markets = mapper.readValue(
                new File("market_input_example.json"),
                new TypeReference<List<InputMarket>>() {}
        );

        List<OutputMarket> outputMarkets = new ArrayList<>();

        for (int i = 0; i < markets.size(); i++) {
            InputMarket market = markets.get(i);

            if (market.validMarket()) {
                outputMarkets.add(new OutputMarket(market));
            } else {
                System.out.println("item number: " + (i + 1) + "is invalid");
            }
        }

        // write new json
        mapper.writerWithDefaultPrettyPrinter()
                .writeValue(new File("outputMarkets.json"), outputMarkets);

        System.out.println("json named outputMarkets.json created");
    }
}
