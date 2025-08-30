package com.vz.dcm.discount.controller;

import com.vz.dcm.discount.constants.ResponseData;
import com.vz.dcm.discount.exception.DiscountException;
import com.vz.dcm.discount.service.DiscountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;


@RestController
@RequestMapping("/api/v1/discounts")
public class DiscountController {
    private final DiscountService discountService;

    public DiscountController(DiscountService discountService) {
        this.discountService = discountService;
    }

    @GetMapping("/detail")
    public ResponseEntity<Object> getDiscountDetail(@RequestParam(value = "brand", defaultValue = "tw") String brand, @RequestParam(value = "planDetails") String planDetails, @RequestParam("arFlag") boolean arFlag) {
        try {
            LinkedHashMap<String, Object> response = new LinkedHashMap<>();
            response.put("Response", ResponseData.SUCCESS.toMap());
            response.put("orderItemDetails", discountService.getDiscountForPlans(planDetails, arFlag));
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (DiscountException ex) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("Response", ResponseData.ERROR.toMap());
            errorResponse.put("error", "Invalid Plan Details Provided");
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        } catch (Exception ex) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("Response", ResponseData.INVALID_REQUEST.toMap());
            errorResponse.put("error", ex.getMessage());
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


}

//http://localhost:9087/api/v1/discounts/detail?planDetails=branded-65:branded-65:branded-55:branded-55:branded-40:byop-30:byop-65:fwa-60:fwa-60:branded-40&arFlag=true
//http://localhost:9087/swagger-ui/index.html