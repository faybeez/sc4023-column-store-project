package main.java.com.sc4023_group_project.storage;
// column headers in csv: month,town,flat_type,block,street_name,storey_range,floor_area_sqm,flat_model,lease_commence_date,resale_price
public class ColumnStore {
    public final int[] month;
    public final int[] year;
    public final String[] town;
    public final String[] flatType;
    public final String[] block;
    public final String[] streetName;
    public final String[] storeyRange;
    public final int[] floorAreaSqm;
    public final String[] flatModel;
    public final int[] leaseCommenceDate;
    public final int[] resalePrice;

    // optimising considerations: hashmap for town, flattype, block, streetname, flatmodel - storey range stored in two ints (lower and upper)

    public ColumnStore(int[] month, int[] year, String[] town, String[] flatType, String[] block, String[] streetName, String[] storeyRange, int[] floorAreaSqm, String[] flatModel, int[] leaseCommenceDate, int[] resalePrice) {
        this.month = month;
        this.year = year;
        this.town = town;
        this.flatType = flatType;
        this.block = block;
        this.streetName = streetName;
        this.storeyRange = storeyRange;
        this.floorAreaSqm = floorAreaSqm;
        this.flatModel = flatModel;
        this.leaseCommenceDate = leaseCommenceDate;
        this.resalePrice = resalePrice;
    }
}
