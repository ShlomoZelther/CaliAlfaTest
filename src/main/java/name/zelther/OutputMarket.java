package name.zelther;

import java.util.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

//OutputMarket represents an item from the output json
public class OutputMarket {

    @JsonProperty("market_uid")
    private String marketUid;

    @JsonProperty("market_type_id")
    private String marketTypeId;

    @JsonProperty("specifiers")
    private Hashtable<String, String> specifiers;

    @JsonProperty("selections")
    private List<OutputSelection> outputSelections;

    static List<OutputMarket> fromInputMarkets(List<InputMarket> inputMarkets) {
        List<OutputMarket> outputMarkets = new ArrayList<>();

        for (InputMarket market : inputMarkets) {
            if (market.validMarket()) {
                outputMarkets.add(new OutputMarket(market));
            }
        }
        return outputMarkets;
    }

    //constructors
    public OutputMarket(){}
    public OutputMarket(String marketUid, String marketTypeId, Hashtable<String, String> specifiers, List<OutputSelection> outputSelections) {
        this.marketUid = marketUid;
        this.marketTypeId = marketTypeId;
        this.specifiers = specifiers;
        this.outputSelections = outputSelections;
    }
    public OutputMarket(InputMarket inMarket){
        this.marketTypeId = deriveMarketTypeIdFromName(inMarket.getName()); //find market type id
        specifiers = make_specifiers(inMarket.getSelections()); //calculate the specifiers

        //calculate marketUid
        String specifiers_code = specifiers_coding();
        if(specifiers_code.isEmpty())
            marketUid = inMarket.getEvent_id() +"_" + marketTypeId;
        else
            marketUid = inMarket.getEvent_id() +"_" + marketTypeId + "_" + specifiers_coding(); //calculate marketUid
        outputSelections = make_output_selections(inMarket.getSelections()); //calculate the outputSelections
    }

    // Getters and setters
    public String getMarketUid() {return marketUid;}
    public void setMarketUid(String marketUid) {
        this.marketUid = marketUid;
    }
    public String getMarketTypeId() {return marketTypeId;}
    public void setMarketTypeId(String marketTypeId) {
        this.marketTypeId = marketTypeId;
    }

    public Hashtable<String, String> getSpecifiers() {
        return (Hashtable<String, String>) specifiers.clone();
    }


    public void setSpecifiers(Hashtable<String, String> specifiers){
        this.specifiers = specifiers;
    }
    public List<OutputSelection> getOutputSelections() {
        return Collections.unmodifiableList(outputSelections);
    }
    public void setOutputSelections(List<OutputSelection> outputSelections) {
        this.outputSelections = outputSelections;
    }

    @Override
    public String toString() {
        return "OutputMarket{" +
                "marketUid='" + marketUid + '\'' +
                ", marketTypeId=" + marketTypeId +
                ", specifiers=" + specifiers +
                ", outputSelections=" + outputSelections +
                '}';
    }

    //function to find market type id by the name in the input market
    private String deriveMarketTypeIdFromName(String name) throws IllegalArgumentException {
        if (name == null) {
            throw new IllegalArgumentException("Invalid name: null");
        }

        switch (name.trim()) {
            case "1x2":
                return "1";
            case "Total":
                return "18";
            case "1st half - total":
                return "68";
            case "Handicap":
                return "16";
            case "1st half - handicap":
                return "66";
            case "2nd half - handicap":
                return "88";
            case "Both teams to score":
                return "50";
            default:
                throw new IllegalArgumentException("Invalid name: " + name);
        }
    }

    //function to create the specifiers for the output
    private Hashtable<String, String> make_specifiers(List<InputSelection> inputSelection){
        Hashtable<String, String> specifiers = new Hashtable<>();
        int typeId = Integer.parseInt(this.marketTypeId);

        // Logic for marketTypeId 18 or 68  - potential to "total" specifier
        if (typeId == 18 || typeId == 68) {
            for (InputSelection selection : inputSelection) {
                String name = selection.getName();
                if (name.startsWith("under ") || name.startsWith("over ")) {
                    String[] parts = name.split(" ");
                    if (parts.length > 1) {
                        String numberStr = parts[1];
                        specifiers.put("total", numberStr);
                        break; // Exit the loop after the first match
                    }
                }
            }
        }

        // Logic for marketTypeId 16, 66, or 88 - build "hcp" specifier
        else if (typeId == 16 || typeId == 66 || typeId == 88) {
            for (InputSelection selection : inputSelection) {
                String name = selection.getName();
                if (name.startsWith("Team A ")) {
                    String[] parts = name.split(" ");
                    if (parts.length > 2) {
                        String numberStr = parts[2];
                        if (numberStr.startsWith("+")) {
                            numberStr = numberStr.substring(1);
                        }
                        specifiers.put("hcp", numberStr);
                        break;
                    }
                } else if (name.startsWith("Team B ")) {
                    String[] parts = name.split(" ");
                    if (parts.length > 2) {
                        String numberStr = parts[2];
                        specifiers.put("hcp", numberStr);
                        break;
                    }
                }
            }
        }
        return specifiers;
    }

    //take all the specifiers value and connect them
    private String specifiers_coding() {
        if (specifiers == null || specifiers.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        for (String s : specifiers.values()) {
            sb.append(s);
            sb.append("_");
        }
        // Remove the trailing underscore if any
        if (!sb.isEmpty()) {
            sb.setLength(sb.length() - 1);
        }

        return sb.toString();
    }

    //function to create the selections for the output
    private List<OutputSelection> make_output_selections(List<InputSelection> inputSelection){
        List<OutputSelection> output_selection = new ArrayList<>();


        for (InputSelection item : inputSelection) { //run over the input selections
            String selection_type_id = calculatetSelectionTypeId(item.getName());
            String selection_uid = this.marketUid +"_" + selection_type_id;
            double decimalOdds = item.getOdds();
            output_selection.add(new OutputSelection(selection_uid, selection_type_id, decimalOdds)); // insert to the list
        }
        return output_selection;
    }

    //find the match between given name and his SelectionTypeId
    private String calculatetSelectionTypeId(String input){
        if (input == null || input.isBlank()) {
            return "";
        }

        String normalized = input.trim().toLowerCase(); //lower case + delete unnecessary spaces
        int typeId = Integer.parseInt(this.marketTypeId);
        switch (typeId) {
            case 1: // Market Type 1
                if (normalized.startsWith("team a")) return "1";
                if (normalized.startsWith("draw")) return "2";
                if (normalized.startsWith("team b")) return "3";
                break;

            case 18: // Market Type 18
            case 68: // Market Type 68
                if (normalized.startsWith("over")) return "12";
                if (normalized.startsWith("under")) return "13";
                break;

            case 16: // Market Type 16
            case 66: // Market Type 66
            case 88: // Market Type 88
                if (normalized.startsWith("team a")) return "1714";
                if (normalized.startsWith("team b")) return "1715";
                break;

            case 50: // Market Type 50
                if (normalized.startsWith("yes")) return "10";
                if (normalized.startsWith("no")) return "11";
                break;

            default:
                return "";
        }

        return "";
    }

}