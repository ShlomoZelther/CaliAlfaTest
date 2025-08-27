package name.zelther;

import com.fasterxml.jackson.annotation.JsonProperty;

//OutputSelection represents a selection in the input
public class OutputSelection {

    @JsonProperty("selection_uid")
    private String selectionUid;

    @JsonProperty("selection_type_id")
    private String selectionTypeId;

    @JsonProperty("decimal_odds")
    private double decimalOdds;

    public OutputSelection(){}

    public OutputSelection(String selectionUid, String selectionTypeId, double decimalOdds) {
        this.selectionTypeId = selectionTypeId;
        this.decimalOdds = decimalOdds;
        this.selectionUid = selectionUid;
    }

    public String getSelectionUid(){return selectionUid;}
    public void setSelectionUid(String selectionUid) {
        this.selectionUid = selectionUid;
    }
    public String getSelectionTypeId() {
        return selectionTypeId;
    }
    public void setSelectionTypeId(String selectionTypeId) {
        this.selectionTypeId = selectionTypeId;
    }
    public double getDecimalOdds() {
        return decimalOdds;
    }
    public void setDecimalOdds(double decimalOdds) {
        this.decimalOdds = decimalOdds;
    }

    @Override
    public String toString() {
        return "OutputSelection{" +
                "selectionUid='" + selectionUid + '\'' +
                ", selectionTypeId=" + selectionTypeId +
                ", decimalOdds=" + decimalOdds +
                '}';
    }
}
