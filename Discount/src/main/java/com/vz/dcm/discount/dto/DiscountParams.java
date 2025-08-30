package com.vz.dcm.discount.dto;

public class DiscountParams {
    String lineAmount;
    int mldDiscount;
    int arDiscount;
    int fwaDiscount;
    int amountCharged;

    public int getFwaDiscount() {
        return fwaDiscount;
    }

    public void setFwaDiscount(int fwaDiscount) {
        this.fwaDiscount = fwaDiscount;
    }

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
        return mldDiscount;
    }

    public void setMldDiscount(int mldDiscount) {
        this.mldDiscount = mldDiscount;
    }

    public int getAmountCharged() {
        return amountCharged;
    }

    public void setAmountCharged(int amountCharged) {
        this.amountCharged = amountCharged;
    }


}
