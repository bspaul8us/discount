package com.vz.dcm.discount.constants;

public enum PlanData {
    TW_PLAN_AR(5),
    TW_PLAN_MLD_4Line(15),
    TW_PLAN_MLD_FWA_Base(60),
    TW_PLAN_MLD_FWA_UNL_DISCOUNT(10),
    TW_PLAN_MLD_FWA_UNL_PLUS_DISCOUNT(15),
    TW_PLAN_FWA_AR_DISCOUNT(10);

    private final int amountVal;

    PlanData(int discountVal) {
        this.amountVal = discountVal;

    }

    public int getAmountVal() {
        return amountVal;
    }


}

