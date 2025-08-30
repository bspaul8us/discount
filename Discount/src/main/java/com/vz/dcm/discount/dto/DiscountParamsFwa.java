package com.vz.dcm.discount.dto;

public class DiscountParamsFwa {
    String lineAmount;
    int fwaDiscount;
    int arDiscount;
    int amountCharged;

    public int getArDiscount() {
        return arDiscount;
    }

    public void setArDiscount(int arDiscount) {
        this.arDiscount = arDiscount;
    }


    public String getLineAmount() {
        return lineAmount;
    }

    public void setLineAmount(String lineAmount) {
        this.lineAmount = lineAmount;
    }

    public int getMldDiscount() {
        return fwaDiscount;
    }

    public void setFwaDiscount(int mldDiscount) {
        this.fwaDiscount = mldDiscount;
    }

    public int getAmountCharged() {
        return amountCharged;
    }

    public void setAmountCharged(int amountCharged) {
        this.amountCharged = amountCharged;
    }

}
