package my.developed.application.electricitybillcalculator.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity (tableName = "electricity")
public class Electricity {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String month;
    private double unitsUsed;
    private double rebatePercentage;
    private double totalCharges;
    private double finalCost;

    public Electricity(String month, double unitsUsed, double rebatePercentage, double totalCharges, double finalCost) {
        this.month = month;
        this.unitsUsed = unitsUsed;
        this.rebatePercentage = rebatePercentage;
        this.totalCharges = totalCharges;
        this.finalCost = finalCost;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }

    public double getUnitsUsed() { return unitsUsed; }
    public void setUnitsUsed(double unitsUsed) { this.unitsUsed = unitsUsed; }

    public double getRebatePercentage() { return rebatePercentage; }
    public void setRebatePercentage(double rebatePercentage) { this.rebatePercentage = rebatePercentage; }

    public double getTotalCharges() { return totalCharges; }
    public void setTotalCharges(double totalCharges) { this.totalCharges = totalCharges; }

    public double getFinalCost() { return finalCost; }
    public void setFinalCost(double finalCost) { this.finalCost = finalCost; }
}