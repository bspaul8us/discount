package com.vz.dcm.discount.service;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vz.dcm.discount.constants.ResponseData;
import com.vz.dcm.discount.dto.DiscountParams;
import com.vz.dcm.discount.constants.PlanData;
import com.vz.dcm.discount.constants.PlanDetails;
import com.vz.dcm.discount.exception.DiscountException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.IntStream;

@Service
public class DiscountService {
    private static final Logger log = LoggerFactory.getLogger(DiscountServicebackUp.class);

    private static int[] discountPrice(PlanDetails plan, Map.Entry<String, String> entry, int groupPlan, boolean arFlag, LinkedHashMap<String, Integer> counterMap) {
        int[] discount = new int[2];
        String lineVal = String.valueOf(groupPlan);
        int discountValue = plan.getDiscounts()[groupPlan];
        int mldDiscount = PlanData.TW_PLAN_MLD_4Line.getAmountVal();
        int arDiscount = PlanData.TW_PLAN_AR.getAmountVal();

        String planValue = entry.getValue().toUpperCase();
        int countPlan = counterMap.getOrDefault("countPlan" + planValue, 0);

        boolean unlPlusCase = (countPlan == 4 && (planValue.equals("40") || planValue.equals("55") || planValue.equals("65")));

        if (unlPlusCase) {
            if (lineVal.equals("0")) {
                discountValue += mldDiscount;
            } else if (lineVal.equals("3")) {
                discountValue -= mldDiscount;
            }
        }

        if ((countPlan == 1) && (planValue.equals("55") || planValue.equals("65")) && lineVal.equals("0") && arFlag) {
            discount[0] = discountValue;
            discount[1] = arDiscount;
        } else {
            discount[0] = discountValue;
        }

        log.info(entry.getKey() + " Discount is " + discount[0]);
        return discount;
    }


    private static int[] amountPrice(PlanDetails plan, Map.Entry<String, String> entry, int groupPlan, boolean arFlag, LinkedHashMap<String, Integer> counterMap) {
        int[] amount = new int[2];
        String lineVal = String.valueOf(groupPlan);
        int addAlinePrice = plan.getaddAlinePrice()[groupPlan];
        int mldDiscount = PlanData.TW_PLAN_MLD_4Line.getAmountVal();
        int arDiscount = PlanData.TW_PLAN_AR.getAmountVal();

        String planValue = entry.getValue().toUpperCase();
        int countPlan = counterMap.getOrDefault("countPlan" + planValue, 0);

        boolean unlPlusCase = (countPlan == 4 && (planValue.equals("40") || planValue.equals("55") || planValue.equals("65")));

        if (unlPlusCase) {
            if (lineVal.equals("0")) {
                amount[0] = addAlinePrice - mldDiscount;
            } else if (lineVal.equals("3")) {
                amount[0] = addAlinePrice + mldDiscount;
            } else {
                amount[0] = addAlinePrice;
            }
        } else if ((countPlan == 1) && (planValue.equals("55") || planValue.equals("65")) && lineVal.equals("0") && arFlag) {
            amount[0] = addAlinePrice - arDiscount;
        } else {
            amount[0] = addAlinePrice;
        }

        log.info(entry.getKey() + " Amount Charged is " + amount[0]);
        return amount;
    }


    public Map<String, Object> getDiscountForPlans(String planDetails, boolean arFlag) {
        List<String> planList = new LinkedList<>();
        List<String> planDetailList;
        try {
            planDetailList = Arrays.asList(planDetails.split(":"));
            planDetailList.forEach(p -> {
                String planValue = null;
                if (p.contains("branded-")) {
                    planValue = p.replace("branded-", "");
                } else if (p.contains("byop-")) {
                    planValue = p.replace("byop-", "");
                } else if (p.contains("fwa-")) {
                    planValue = p.replace("fwa-", "");
                    if (planValue.equalsIgnoreCase(String.valueOf(PlanData.TW_PLAN_MLD_FWA_Base))) {
                        planValue = String.valueOf(PlanData.TW_PLAN_MLD_FWA_Base);
                    }
                } 
                planList.add(planValue);
            });
            IDiscountService iDiscountService = () -> {
                try {
                    LinkedHashMap<String, Object> responseEntityMap = calculateTotalDiscount(planDetailList, planList, arFlag);

                    LinkedHashMap<String, Object> linesInformation = (LinkedHashMap<String, Object>) responseEntityMap.get("Lines Information");
                    ObjectMapper objectMapper = new ObjectMapper();
                    LinkedHashMap<String, Object> responseMap = objectMapper.convertValue(linesInformation, LinkedHashMap.class);

                    for (Map.Entry<String, Object> entry : responseMap.entrySet()) {
                        LinkedHashMap<String, Object> lineDetails = (LinkedHashMap<String, Object>) entry.getValue();
                        String lineAmount = (String) lineDetails.get("lineAmount");

                        if (lineAmount.equals(String.valueOf(PlanData.TW_PLAN_MLD_FWA_Base.getAmountVal()))) {
                            lineDetails.remove("mldDiscount");
                        } else {
                            lineDetails.remove("fwaDiscount");
                        }
                    }
                    responseEntityMap.put("Lines Information", responseMap);
                    return responseEntityMap;
                } catch (Exception e) {
                    throw new DiscountException("Error calculating total discount.");
                }
            };
            return iDiscountService.discountServiceResponse();
        }  catch (Exception e){
            log.error("Error processing discount for plans: " + e.getMessage());
            throw new DiscountException("Failed to process discount for plans."+ e.getMessage());
        }
    }


    public LinkedHashMap<String, Object> calculateTotalDiscount(List<String> planList, List<String> allPlans, boolean arFlag) {
            LinkedHashMap<String, Object> responseMessageContent = new LinkedHashMap<>();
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
            int arDiscount = 0;
            int totalFwaDiscount = 0;
            int fwaAmountCharge = 0;
            int totalArfwaDiscount = 0;
            PlanDetails selectedPlan;
            IntStream.range(0, allPlans.size()).forEach(i -> {
                planMap.put("Line" + (i + 1) + ":" + planList.get(i), allPlans.get(i));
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
                        getLineDetailsWithAR(entry, group30discountVal, group30AmountVal, arDiscount, responseMessageContent);
                        planCostAmount = planCostAmount + selectedPlan.getBasePrices()[groupPlan30];
                        ++groupPlan30;
                        break;
                    case "40":
                        selectedPlan = PlanDetails.TW_PLAN_40;
                        group40discount = group40discount + discountPrice(selectedPlan, entry, groupPlan40, arFlag, counterMap)[0];
                        int group40discountVal = discountPrice(selectedPlan, entry, groupPlan40, arFlag, counterMap)[0];
                        int group40AmountVal = amountPrice(selectedPlan, entry, groupPlan40, arFlag, counterMap)[0];
                        totalAmountCharge = totalAmountCharge + amountPrice(selectedPlan, entry, groupPlan40, arFlag, counterMap)[0];
                        getLineDetailsWithAR(entry, group40discountVal, group40AmountVal, arDiscount, responseMessageContent);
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
                    case "60":
                        if (arFlag && fwaARdiscount == 0) {
                            fwaARdiscount = PlanData.TW_PLAN_FWA_AR_DISCOUNT.getAmountVal();
                        } else {
                            fwaARdiscount = 0;
                        }
                        if (allPlans.contains("55") || allPlans.contains("65")) {
                            groupFwadiscount = PlanData.TW_PLAN_MLD_FWA_UNL_PLUS_DISCOUNT.getAmountVal();
                        } else {
                            groupFwadiscount = PlanData.TW_PLAN_MLD_FWA_UNL_DISCOUNT.getAmountVal();
                        }
                        totalFwaDiscount = totalFwaDiscount + groupFwadiscount;
                        planCostAmount = planCostAmount + PlanData.TW_PLAN_MLD_FWA_Base.getAmountVal();
                        log.info(entry.getKey() + " Fwa Discount is " + groupFwadiscount);
                        fwaAmountCharge = PlanData.TW_PLAN_MLD_FWA_Base.getAmountVal() - groupFwadiscount - fwaARdiscount;
                        log.info(entry.getKey() + " Fwa Amount Charged is " + fwaAmountCharge);
                        getLineDetailsWithAR(entry, groupFwadiscount, fwaAmountCharge, fwaARdiscount, responseMessageContent);
                        totalFwaAmountCharge = totalFwaAmountCharge + fwaAmountCharge;
                        totalArfwaDiscount = totalArfwaDiscount + fwaARdiscount;
                        break;
                    default:
                        log.info("Invalid plan provided");
                    }
                }
            totalDiscountPrice = group30discount + group40discount + group55discount + group65discount;
            int totalARDiscount = group55ArdiscountVal + group65ArdiscountVal + totalArfwaDiscount;
            completeResponseMessageContent.put("Lines Information", responseMessageContent);
            completeResponseMessageContent.put("Total discount from Group30", group30discount);
            completeResponseMessageContent.put("Total discount from Group40", group40discount);
            completeResponseMessageContent.put("Total discount from Group55", group55discount);
            completeResponseMessageContent.put("Total discount from Group65", group65discount);
            completeResponseMessageContent.put("Total Fwa Discount", totalFwaDiscount);
            completeResponseMessageContent.put("Total Multiline Discount", totalDiscountPrice);
            completeResponseMessageContent.put("Total AR Discount", totalARDiscount);
            completeResponseMessageContent.put("Total Cost", planCostAmount);
            completeResponseMessageContent.put("Total Discount", (totalDiscountPrice + totalFwaDiscount + totalARDiscount));
            completeResponseMessageContent.put("Total Amount Charged", (totalAmountCharge + totalFwaAmountCharge));
            return completeResponseMessageContent;
    }

    private void getLineDetailsWithAR(Map.Entry<String, String> entry, int groupdiscount, int totalAmountCharge, int arDiscount, Map<String, Object> responseMessageContent) {
        DiscountParams discountParams = new DiscountParams();
        if (!entry.getValue().equalsIgnoreCase("60")) {
            discountParams.setLineAmount(entry.getValue());
            discountParams.setMldDiscount(groupdiscount);
        } else {
            discountParams.setLineAmount(String.valueOf(PlanData.TW_PLAN_MLD_FWA_Base.getAmountVal()));
            discountParams.setFwaDiscount(groupdiscount);
        }
        discountParams.setArDiscount(arDiscount);
        discountParams.setAmountCharged(totalAmountCharge);
        responseMessageContent.put(entry.getKey(), discountParams);
    }

    private LinkedHashMap<String, Integer> getCountOfPlans(LinkedHashMap<String, String> planMap) {
        LinkedHashMap<String, Integer> counterPlanMap = new LinkedHashMap<>();
        Map<String, Integer> counts = new HashMap<>();
        counts.put("30", 0);
        counts.put("40", 0);
        counts.put("55", 0);
        counts.put("65", 0);

        for (String plan : planMap.values()) {
            if (counts.containsKey(plan)) {
                counts.put(plan, counts.get(plan) + 1);
            } else {
                log.info("No plan provided");
            }
        }

        counterPlanMap.put("countPlan30", counts.get("30"));
        counterPlanMap.put("countPlan40", counts.get("40"));
        counterPlanMap.put("countPlan55", counts.get("55"));
        counterPlanMap.put("countPlan65", counts.get("65"));

        return counterPlanMap;
    }

    public String getDiscountDetailStandAlone(String planDetails, boolean arFlag) throws JsonProcessingException {

        ObjectMapper objectMapper = new ObjectMapper();
        String jsonString =null;
        try {
            LinkedHashMap<String, Object> response = new LinkedHashMap<>();
            response.put("Response", ResponseData.SUCCESS.toMap());
            response.put("orderItemDetails", getDiscountForPlans(planDetails, arFlag));
            jsonString = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(response);
            return jsonString;
        } catch (DiscountException ex) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("Response", ResponseData.ERROR.toMap());
            errorResponse.put("error", "Invalid Plan Details Provided");
            jsonString= objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(errorResponse);
            return jsonString;
        } catch (Exception ex) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("Response", ResponseData.INVALID_REQUEST.toMap());
            errorResponse.put("error", ex.getMessage());
            jsonString= objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(errorResponse);
            return jsonString;
        }
    }
}
