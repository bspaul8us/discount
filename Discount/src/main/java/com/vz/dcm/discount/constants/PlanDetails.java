package com.vz.dcm.discount.constants;

public enum PlanDetails {
    TW_PLAN_30("30",
            new int[]{30, 30, 30, 30, 30, 30, 30, 30, 30, 30},
            new int[]{30, 30, 30, 30, 30, 30, 30, 30, 30, 30},
            new int[]{0, 0, 0, 0, 0, 0, 0, 0, 0, 0}),

    TW_PLAN_40("40",
            new int[]{40, 40, 40, 40, 40, 40, 40, 40, 40, 40},
            new int[]{40, 40, 20, 0, 15, 15, 15, 15, 15, 15},
            new int[]{0, 0, 20, 40, 25, 25, 25, 25, 25, 25}),

    TW_PLAN_55("55",
            new int[]{55, 55, 55, 55, 55, 55, 55, 55, 55,55},
            new int[]{55, 30, 25, 0, 15, 15, 15, 15, 15, 15},
            new int[]{0, 25, 30, 55, 40, 40, 40, 40, 40, 40}),

    TW_PLAN_65("65",
            new int[]{65, 65, 65, 65, 65, 65, 65, 65, 65, 65},
            new int[]{65, 30, 25, 0, 15, 15, 15, 15, 15, 15},
            new int[]{0, 35, 40, 65, 50, 50, 50, 50, 50, 50});

    private  final String planName;
    private final int[] basePrices;
    private final int[] discounts;
    private final int[] addAlinePrice;

    PlanDetails(String planName, int[] basePrices, int[] addAlinePrice, int[] discounts) {
        this.planName = planName;
        this.basePrices = basePrices;
        this.addAlinePrice = addAlinePrice;
        this.discounts = discounts;

    }
    public static PlanDetails getPlanDetailsByType(String planType) {
        switch (planType) {
            case "30":
                return TW_PLAN_30;
            case "40":
                return TW_PLAN_40;
            case "55":
                return TW_PLAN_55;
            case "65":
                return TW_PLAN_65;
            default:
                throw new IllegalArgumentException("Unknown plan type: " + planType);
        }
    }


    public  String getPlanName() {
        return planName;
    }

    public int[] getBasePrices() {
        return basePrices;
    }

    public int[] getDiscounts() {
        return discounts;
    }

    public int[] getaddAlinePrice() {
        return addAlinePrice;
    }

}

