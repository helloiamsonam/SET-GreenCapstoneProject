package com.setgreen.services;

import com.setgreen.model.ResponseBody;
import com.setgreen.model.Teams;
import com.setgreen.model.scheduling.BadDay;
import com.setgreen.model.scheduling.EventDay;
import com.setgreen.model.scheduling.IdealDay;

public interface DayHandler {

	/** @throws java.util.NoSuchElementException when there is no such day */
	BadDay findBadDay(Long id);

	/** @throws java.util.NoSuchElementException when there is no such day */
	IdealDay findIdealDay(Long id);

	ResponseBody<IdealDay> saveIdealDay(IdealDay d);

	ResponseBody<Iterable<IdealDay>> findIdealDays(Teams t);
	
	ResponseBody<Iterable<IdealDay>> findIdealDays();
	
	ResponseBody<IdealDay> deleteIdealDay(IdealDay d);
	
	ResponseBody<BadDay> deleteBadDay(BadDay d);

	ResponseBody<BadDay> saveBadDay(BadDay d);

	ResponseBody<Iterable<BadDay>> findBadDays(Teams t);
	
	ResponseBody<Iterable<BadDay>> findBadDays();
	
	ResponseBody<Iterable<EventDay>> findEventDays();
	
	ResponseBody<EventDay> saveEventDay(EventDay d);
	
	ResponseBody<EventDay> deleteEventDay(EventDay d);
}
