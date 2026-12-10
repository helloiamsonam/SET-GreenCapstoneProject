package com.setgreen.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.setgreen.model.District;
import com.setgreen.model.ResponseBody;
import com.setgreen.services.implementation.DistrictHandler;

import lombok.RequiredArgsConstructor;
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/location/district/")
public class DistrictController {
	private final ControllerAssistant hlp;
	private final DistrictHandler dh;
	
    @PostMapping("add")
    public ResponseBody<District> addDistrict(@RequestBody District d, Authentication auth){ //@RequestHeader("Authorization") String a){
    	return hlp.getRoleByBest(auth).addDistrict(d);
    }
    
    @PostMapping("remove")
    public ResponseBody<District> removeDistrict(@RequestBody District d, Authentication auth){
    	return hlp.getRoleByBest(auth).removeDistrict(d);
    }
    
    @PostMapping("get")
    public ResponseBody<Iterable<District>> getDistricts(){
    	return dh.getAll();
    }
}
