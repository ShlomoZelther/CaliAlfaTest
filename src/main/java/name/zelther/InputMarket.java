package name.zelther;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Collections;
import java.util.List;
import java.util.*;

//InputMarket represents an item from the input json
public class InputMarket{

    static List<InputMarket> listFromString(String json) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.readerFor(
                    new TypeReference<List<InputMarket>>() {}
            ).readValue(json);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @JsonProperty("name")
    private String name;

    @JsonProperty("event_id")
    private String event_id;

    @JsonProperty("selections")
    private List<InputSelection> selections;

    //Constructors
    public InputMarket(){}
    public InputMarket(String name, String event_id, List<InputSelection> selections) {
        this.name = name;
        this.event_id = event_id;
        this.selections = selections;
    }

    // get & set functions
    public String getName(){
        return name;
    }
    public void setName(String name){
        this.name = name;
    }

    public String getEvent_id(){
        return event_id;
    }
    public void setEvent_id(String event_id){
        this.event_id = event_id;
    }

    public List<InputSelection> getSelections(){
        return Collections.unmodifiableList(this.selections);
    }
    public void setSelections(List<InputSelection> selections) {
        this.selections = selections;
    }


    @Override
    public String toString() {
        return "org.example.InputMarket{" +
                "name='" + name + '\'' +
                ", event_id='" + event_id + '\'' +
                ", selections=" + selections +
                '}';
    }

    //check if name is valid
    public boolean validName(){
        if (name == null)
            return false;

        // the only valid names
        String[] validStrings = {
                "1x2",
                "Total",
                "1st half - total",
                "Handicap",
                "1st half - handicap",
                "2nd half - handicap",
                "Both teams to score"
        };

        for (String validString : validStrings) {
            if (name.equals(validString)) {
                return true;
            }
        }
        return false;
    }

    //check if InputMarket represent valid input
    public boolean validMarket(){
        //I am assuming that if selections is empty the market isn't valid
        if(selections.isEmpty() | validName() == false | event_id == null | event_id.isEmpty())
            return false;
        for(InputSelection item : selections){ //loop over selections. if at least one isn't valid return false
            if(!item.validSelection())
                return false;
        }
        return true; // pass all the checks
    }

}


