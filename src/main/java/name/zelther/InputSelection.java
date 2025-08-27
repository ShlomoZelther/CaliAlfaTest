package name.zelther;

import com.fasterxml.jackson.annotation.JsonProperty;

//InputSelection represents a selection in the input
public class InputSelection {

    @JsonProperty("name")
    private String name;

    @JsonProperty("odds")
    private double odds;

    //Constructors
    public InputSelection() {}
    public InputSelection(String name, double odds) {
        this.name = name;
        this.odds = odds;
    }

    //get & set
    public String getName() { return name; }
    public void setName(String name) {
        this.name = name;
    }

    public double getOdds() { return odds;}
    public void setOdds(double odds) {
        this.odds = odds;
    }

    @Override
    public String toString() {
        return "org.example.InputSelection{" +
                "name='" + name + '\'' +
                ", odds=" + odds +
                '}';
    }

    //check if the name is valid
    public boolean isValidName() {

        if (this.name == null || this.name.trim().isEmpty()) {
            return false;
        }

        this.name = this.name.trim();

        // if start with over or under
        if (name.startsWith("over ") || name.startsWith("under ")) {
            String prefix = name.startsWith("over ") ? "over " : "under ";
            String remainder = name.substring(prefix.length()).trim();
            if (remainder.isEmpty()) { //if name is under/over without number is illegal name.
                return false;
            }

            // have to ending with positive number
            try {
                double number = Double.parseDouble(remainder);
                return number > 0;
            } catch (NumberFormatException e) {
                return false;
            }
        }

        // if start with 'Team A' or 'Team B'
        if (name.startsWith("Team A") || name.startsWith("Team B")) {
            String prefix = name.startsWith("Team A") ? "Team A" : "Team B";

            // 'Team A' or 'Team B' are valid names
            if (name.equals(prefix)) {
                return true;
            }

            // else - need at least on space
            if (!name.substring(prefix.length()).startsWith(" ")) {
                return false;
            }
            String remainder = name.substring(prefix.length()).trim();

            // if after the space there is not anything - good
            if (remainder.isEmpty()) {
                return true;
            }

            // check that after the space there is only number (positive or negative)
            try {
                Double.parseDouble(remainder);
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }

        //if start with 'yes' 'no' or 'draw' - it has to be all the string
        if(name.equals("Yes") || name.equals("No") || name.equals("draw")) {
            return true;
        }

        // other starts
        return false;
    }


    //check if the values of the selection is valid
    //return false if odds is not positive number or the name is illegal
    public boolean validSelection(){
        return (this.odds > 0 & isValidName());
    }
}