package com.vz.dcm.discount.service;


import com.vz.dcm.discount.constants.PlanData;
import com.vz.dcm.discount.constants.PlanDetails;
import com.vz.dcm.discount.dto.DiscountParams;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.IntStream;

@Service
public class DiscountServicebackUp {
    private static final Logger log = LoggerFactory.getLogger(DiscountServicebackUp.class);

    private static int[] discountPrice(PlanDetails plan, Map.Entry<String, String> entry, int groupPlan, boolean arFlag, LinkedHashMap<String, Integer> counterMap) {
        int[] discount = new int[2];
        String lineVal = String.valueOf(groupPlan);
        if (counterMap.get("countPlan40") == 4 && (entry.getValue().equalsIgnoreCase("40"))) {
            if (lineVal.equalsIgnoreCase("0")) {
                discount[0] = plan.getDiscounts()[groupPlan] + PlanData.TW_PLAN_MLD_4Line.getAmountVal();
            } else if (lineVal.equalsIgnoreCase("3")) {
                discount[0] = plan.getDiscounts()[groupPlan] - PlanData.TW_PLAN_MLD_4Line.getAmountVal();
            } else {
                discount[0] = plan.getDiscounts()[groupPlan];
            }
        } else if (counterMap.get("countPlan55") == 4 && (entry.getValue().equalsIgnoreCase("55"))) {
            if (lineVal.equalsIgnoreCase("0")) {
                discount[0] = plan.getDiscounts()[groupPlan] + PlanData.TW_PLAN_MLD_4Line.getAmountVal();
            } else if (lineVal.equalsIgnoreCase("3")) {
                discount[0] = plan.getDiscounts()[groupPlan] - PlanData.TW_PLAN_MLD_4Line.getAmountVal();
            } else {
                discount[0] = plan.getDiscounts()[groupPlan];
            }
        } else if (counterMap.get("countPlan65") == 4 && (entry.getValue().equalsIgnoreCase("65"))) {
            if (lineVal.equalsIgnoreCase("0")) {
                discount[0] = plan.getDiscounts()[groupPlan] + PlanData.TW_PLAN_MLD_4Line.getAmountVal();
            } else if (lineVal.equalsIgnoreCase("3")) {
                discount[0] = plan.getDiscounts()[groupPlan] - PlanData.TW_PLAN_MLD_4Line.getAmountVal();
            } else {
                discount[0] = plan.getDiscounts()[groupPlan];
            }
        } else if (counterMap.get("countPlan55") == 1 && (entry.getValue().equalsIgnoreCase("55"))) {
            if (lineVal.equalsIgnoreCase("0") && arFlag) {
                discount[0] = plan.getDiscounts()[groupPlan];
                discount[1] = PlanData.TW_PLAN_AR.getAmountVal();
            } else {
                discount[0] = plan.getDiscounts()[groupPlan];
            }
        } else if (counterMap.get("countPlan65") == 1 && (entry.getValue().equalsIgnoreCase("65"))) {
            if (lineVal.equalsIgnoreCase("0") && arFlag) {
                discount[0] = plan.getDiscounts()[groupPlan];
                discount[1] = PlanData.TW_PLAN_AR.getAmountVal();
            } else {
                discount[0] = plan.getDiscounts()[groupPlan];
            }
        } else {
            discount[0] = plan.getDiscounts()[groupPlan];
        }
        log.info(entry.getKey() + " Discount is " + discount[0]);
        return discount;
    }

    private static int[] amountPrice(PlanDetails plan, Map.Entry<String, String> entry, int groupPlan, boolean arFlag, LinkedHashMap<String, Integer> counterMap) {
        int[] amount = new int[2];
        String lineVal = String.valueOf(groupPlan);
        if (counterMap.get("countPlan40") == 4 && (entry.getValue().equalsIgnoreCase("40"))) {
            if (lineVal.equalsIgnoreCase("0")) {
                amount[0] = plan.getaddAlinePrice()[groupPlan] - PlanData.TW_PLAN_MLD_4Line.getAmountVal();
            } else if (lineVal.equalsIgnoreCase("3")) {
                amount[0] = plan.getaddAlinePrice()[groupPlan] + PlanData.TW_PLAN_MLD_4Line.getAmountVal();
            } else {
                amount[0] = plan.getaddAlinePrice()[groupPlan];
            }
        } else if (counterMap.get("countPlan55") == 4 && (entry.getValue().equalsIgnoreCase("55"))) {
            if (lineVal.equalsIgnoreCase("0")) {
                amount[0] = plan.getaddAlinePrice()[groupPlan] - PlanData.TW_PLAN_MLD_4Line.getAmountVal();
            } else if (lineVal.equalsIgnoreCase("3")) {
                amount[0] = plan.getaddAlinePrice()[groupPlan] + PlanData.TW_PLAN_MLD_4Line.getAmountVal();
            } else {
                amount[0] = plan.getaddAlinePrice()[groupPlan];
            }
        } else if (counterMap.get("countPlan65") == 4 && (entry.getValue().equalsIgnoreCase("65"))) {
            if (lineVal.equalsIgnoreCase("0")) {
                amount[0] = plan.getaddAlinePrice()[groupPlan] - PlanData.TW_PLAN_MLD_4Line.getAmountVal();
            } else if (lineVal.equalsIgnoreCase("3")) {
                amount[0] = plan.getaddAlinePrice()[groupPlan] + PlanData.TW_PLAN_MLD_4Line.getAmountVal();
            } else {
                amount[0] = plan.getaddAlinePrice()[groupPlan];
            }
        } else if (counterMap.get("countPlan55") == 1 && (entry.getValue().equalsIgnoreCase("55"))) {
            if (lineVal.equalsIgnoreCase("0") && arFlag) {
                amount[0] = plan.getaddAlinePrice()[groupPlan] - PlanData.TW_PLAN_AR.getAmountVal();
            } else {
                amount[0] = plan.getaddAlinePrice()[groupPlan];
            }
        } else if (counterMap.get("countPlan65") == 1 && (entry.getValue().equalsIgnoreCase("65"))) {
            if (lineVal.equalsIgnoreCase("0") && arFlag) {
                amount[0] = plan.getaddAlinePrice()[groupPlan] - PlanData.TW_PLAN_AR.getAmountVal();
            } else {
                amount[0] = plan.getaddAlinePrice()[groupPlan];
            }
        } else {
            amount[0] = plan.getaddAlinePrice()[groupPlan];
        }
        log.info(entry.getKey() + " Amount Charged is " + amount[0]);
        return amount;

    }

    public ResponseEntity<Map<String, Object>> getDiscountForPlans(String planDetails, boolean arFlag) {
        List<String> planList = new LinkedList<>();

        List<String> planDetailList;
        planDetailList = Arrays.asList(planDetails.split(":"));
        planDetailList.forEach(p -> {
            String planValue;
            if (p.contains("branded")) {
                planValue = p.replaceAll("branded-", "");
            } else if (p.contains("byop")) {
                planValue = p.replaceAll("byop-", "");
            } else {
                planValue = p;
            }
            planList.add(planValue);
        });
     /*   IDiscountService iDiscountService = () -> {
            LinkedHashMap<String, Object> responseEntityMap = calculateTotalDiscount(planList, arFlag);
            ResponseEntity responseEntity = new ResponseEntity<>(responseEntityMap, HttpStatus.OK);
            return responseEntity;
        };
        return iDiscountService.discountServiceResponse();*/
        return null;
    }

    public LinkedHashMap<String, Object> calculateTotalDiscount(List<String> allPlans, boolean arFlag) {
        LinkedHashMap<String, DiscountParams> responseMessageContent = new LinkedHashMap<>();
        LinkedHashMap<String, Object> completeResponseMessageContent = new LinkedHashMap<>();
        LinkedHashMap<String, String> planMap = new LinkedHashMap<>();
        LinkedHashMap<String, Integer> counterMap = new LinkedHashMap<>();
        int totalDiscountPrice;
        int totalAmountCharge = 0;
        int totalFwaAmountCharge = 0;
        int groupPlan30 = 0;
        int groupPlan40 = 0;
        int groupPlan55 = 0;
        int groupPlan65 = 0;
        int group30discount = 0;
        int group40discount = 0;
        int group55discount = 0;
        int group65discount = 0;
        int groupFwadiscount = 0;
        int group55ArdiscountVal = 0;
        int group65ArdiscountVal = 0;
        int fwaARdiscount = 0;
        int planCostAmount = 0;
        PlanDetails selectedPlan;
        IntStream.range(0, allPlans.size()).forEach(i ->
        {
            planMap.put("Line" + (i + 1), allPlans.get(i));
        });
        counterMap = getCountOfPlans(planMap);

        for (Map.Entry<String, String> entry : planMap.entrySet()) {
            switch (entry.getValue()) {
                case "30":
                    selectedPlan = PlanDetails.TW_PLAN_30;
                    group30discount = group30discount + discountPrice(selectedPlan, entry, groupPlan30, arFlag, counterMap)[0];
                    int group30discountVal = discountPrice(selectedPlan, entry, groupPlan30, arFlag, counterMap)[0];
                    int group30AmountVal = amountPrice(selectedPlan, entry, groupPlan30, arFlag, counterMap)[0];
                    totalAmountCharge = totalAmountCharge + amountPrice(selectedPlan, entry, groupPlan30, arFlag, counterMap)[0];
                    getLineDetails(entry, group30discountVal, group30AmountVal, responseMessageContent);
                    planCostAmount = planCostAmount + selectedPlan.getBasePrices()[groupPlan30];
                    ++groupPlan30;
                    break;
                case "40":
                    selectedPlan = PlanDetails.TW_PLAN_40;
                    group40discount = group40discount + discountPrice(selectedPlan, entry, groupPlan40, arFlag, counterMap)[0];
                    int group40discountVal = discountPrice(selectedPlan, entry, groupPlan40, arFlag, counterMap)[0];
                    int group40AmountVal = amountPrice(selectedPlan, entry, groupPlan40, arFlag, counterMap)[0];
                    totalAmountCharge = totalAmountCharge + amountPrice(selectedPlan, entry, groupPlan40, arFlag, counterMap)[0];
                    getLineDetails(entry, group40discountVal, group40AmountVal, responseMessageContent);
                    planCostAmount = planCostAmount + selectedPlan.getBasePrices()[groupPlan40];
                    ++groupPlan40;
                    break;
                case "55":
                    selectedPlan = PlanDetails.TW_PLAN_55;
                    group55discount = group55discount + discountPrice(selectedPlan, entry, groupPlan55, arFlag, counterMap)[0];
                    int group55discountVal = discountPrice(selectedPlan, entry, groupPlan55, arFlag, counterMap)[0];
                    group55ArdiscountVal = discountPrice(selectedPlan, entry, groupPlan55, arFlag, counterMap)[1];
                    int group55AmountVal = amountPrice(selectedPlan, entry, groupPlan55, arFlag, counterMap)[0];
                    totalAmountCharge = totalAmountCharge + amountPrice(selectedPlan, entry, groupPlan55, arFlag, counterMap)[0];
                    getLineDetailsWithAR(entry, group55discountVal, group55AmountVal, group55ArdiscountVal, responseMessageContent);
                    planCostAmount = planCostAmount + selectedPlan.getBasePrices()[groupPlan55];
                    ++groupPlan55;
                    break;
                case "65":
                    selectedPlan = PlanDetails.TW_PLAN_65;
                    group65discount = group65discount + discountPrice(selectedPlan, entry, groupPlan65, arFlag, counterMap)[0];
                    int group65discountVal = discountPrice(selectedPlan, entry, groupPlan65, arFlag, counterMap)[0];
                    group65ArdiscountVal = discountPrice(selectedPlan, entry, groupPlan65, arFlag, counterMap)[1];
                    int group65AmountVal = amountPrice(selectedPlan, entry, groupPlan65, arFlag, counterMap)[0];
                    totalAmountCharge = totalAmountCharge + amountPrice(selectedPlan, entry, groupPlan65, arFlag, counterMap)[0];
                    getLineDetailsWithAR(entry, group65discountVal, group65AmountVal, group65ArdiscountVal, responseMessageContent);
                    planCostAmount = planCostAmount + selectedPlan.getBasePrices()[groupPlan65];
                    ++groupPlan65;
                    break;
                case "fwa":
                    if (arFlag) {
                        fwaARdiscount = 10;
                    }
                    if (allPlans.contains("55") || allPlans.contains("65")) {
                        groupFwadiscount = 15;
                    } else {
                        groupFwadiscount = 10;
                    }
                    planCostAmount=planCostAmount+60;
                    log.info(entry.getKey() + " Fwa Discount is " + groupFwadiscount);
                    totalFwaAmountCharge = 60 - groupFwadiscount - fwaARdiscount;
                    log.info(entry.getKey() + " Fwa Amount Charged is " + totalFwaAmountCharge);
                    getLineDetailsWithAR(entry, groupFwadiscount, totalFwaAmountCharge, fwaARdiscount, responseMessageContent);
                    break;
                default:
                    log.info("No plan provided");
            }
        }
        totalDiscountPrice = group30discount + group40discount + group55discount + group65discount;
        int totalARDiscount = group55ArdiscountVal + group65ArdiscountVal + fwaARdiscount;
        completeResponseMessageContent.put("Lines Information", responseMessageContent);
        completeResponseMessageContent.put("Total discount from Group30", group30discount);
        completeResponseMessageContent.put("Total discount from Group40", group40discount);
        completeResponseMessageContent.put("Total discount from Group55", group55discount);
        completeResponseMessageContent.put("Total discount from Group65", group65discount);
        completeResponseMessageContent.put("Total Fwa Discount", groupFwadiscount);
        completeResponseMessageContent.put("Total Multiline Discount", totalDiscountPrice);
        completeResponseMessageContent.put("Total AR Discount", totalARDiscount);
        completeResponseMessageContent.put("Total Cost", planCostAmount);
        completeResponseMessageContent.put("Total Discount", (totalDiscountPrice + groupFwadiscount + totalARDiscount));
        completeResponseMessageContent.put("Total Amount Charged", (totalAmountCharge + totalFwaAmountCharge));
        return completeResponseMessageContent;
    }

    private void getLineDetailsWithAR(Map.Entry<String, String> entry, int groupdiscount, int totalAmountCharge, int arDiscount, Map<String, DiscountParams> responseMessageContent) {
        DiscountParams discountParams = new DiscountParams();
        if (!entry.getValue().equalsIgnoreCase("fwa")) {
            discountParams.setLineAmount(entry.getValue());
        } else {
            discountParams.setLineAmount("60");
        }
        discountParams.setMldDiscount(groupdiscount);
        discountParams.setArDiscount(arDiscount);
        discountParams.setAmountCharged(totalAmountCharge);
        responseMessageContent.put(entry.getKey(), discountParams);
    }

    private LinkedHashMap<String, Integer> getCountOfPlans(LinkedHashMap<String, String> planMap) {
        LinkedHashMap<String, Integer> counterPlanMap = new LinkedHashMap<>();
        int countPlan30 = 0;
        int countPlan40 = 0;
        int countPlan55 = 0;
        int countPlan65 = 0;
        for (Map.Entry<String, String> entry : planMap.entrySet()) {
            switch (entry.getValue()) {
                case "30":
                    countPlan30++;
                    break;
                case "40":
                    countPlan40++;
                    break;
                case "55":
                    countPlan55++;
                    break;
                case "65":
                    countPlan65++;
                    break;
                default:
                    log.info("No plan provided");
            }
        }
        counterPlanMap.put("countPlan30", countPlan30);
        counterPlanMap.put("countPlan40", countPlan40);
        counterPlanMap.put("countPlan55", countPlan55);
        counterPlanMap.put("countPlan65", countPlan65);
        return counterPlanMap;
    }

    public void getLineDetails(Map.Entry<String, String> entry, int groupdiscount, int totalAmountCharge, Map<String, DiscountParams> responseMessageContent) {
        DiscountParams discountParams = new DiscountParams();
        if (!entry.getValue().equalsIgnoreCase("fwa")) {
            discountParams.setLineAmount(entry.getValue());
        } else {
            discountParams.setLineAmount("60");
        }
        discountParams.setMldDiscount(groupdiscount);
        discountParams.setAmountCharged(totalAmountCharge);
        responseMessageContent.put(entry.getKey(), discountParams);
    }
}
