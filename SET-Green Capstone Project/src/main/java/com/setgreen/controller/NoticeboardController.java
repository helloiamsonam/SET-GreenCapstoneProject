package com.setgreen.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.setgreen.model.ResponseBody;
import com.setgreen.model.noticeboard.Notice;
import com.setgreen.services.implementation.NoticeboardHandler;
import com.setgreen.util.DataObject;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/notice/")
public class NoticeboardController {
	
	private final ControllerAssistant hlp;
	private final NoticeboardHandler nh;
	
	@PostMapping("add")//Requires all data
	public ResponseBody<Notice> addNotice(@RequestBody Notice n, Authentication auth){
		return hlp.getRoleByBest(auth).addNotice(auth, n);
	}
	@PostMapping("delete")//Only requires ID
	public ResponseBody<Notice> deleteNotice(@RequestBody Notice n, Authentication auth){
		return hlp.getRoleByBest(auth).deleteNotice(auth, n);
	}
	@PostMapping("get")//Requires nothing
	public ResponseBody<List<Notice>> getNotice(@RequestBody(required=false) DataObject<Integer> numberOfDays){
		int days = numberOfDays == null || numberOfDays.getData() == null ? 0 : numberOfDays.getData();
		return nh.getNotices(Math.max(0, Math.min(days, 31)));
	}
}
