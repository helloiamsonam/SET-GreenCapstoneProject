package com.setgreen.services.implementation;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import com.setgreen.model.District;
import com.setgreen.model.ResponseBody;
import com.setgreen.model.School;
import com.setgreen.model.Teams;
import com.setgreen.repositories.SchoolRepo;
import com.setgreen.repositories.TeamsRepo;
import com.setgreen.services.TeamsService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TeamsServiceImpl implements TeamsService{

	private final TeamsRepo tr;
	private final SchoolRepo sr;
	@Override
	public ResponseBody<Teams> saveTeam(Teams tm) {
		try {
			//tm.setSchool(sr.findById(tm.getSchool().getId()).get());
						tr.save(tm);
			return new ResponseBody<Teams>(HttpStatus.ACCEPTED.value(), "Team saved!", tm);
		}
		catch(Exception e) {
			return new ResponseBody<Teams>(HttpStatus.CONFLICT.value(), "Could not create team", tm);
		}
	}

	@Override
	public ResponseBody<Iterable<Teams>> getTeams() {
		return new ResponseBody<Iterable<Teams>>(HttpStatus.ACCEPTED.value(), "Teams found", tr.findAll());
	}

	@Override
	public ResponseBody<Teams> getTeamsByName(String tm) {
		return new ResponseBody<Teams>(HttpStatus.ACCEPTED.value(), "Teams found", tr.findByTmName(tm));
	}

	public ResponseBody<Teams> deleteTeam(Teams t) {
		try {
			tr.deleteById(t.getId());
			return new ResponseBody<Teams>(HttpStatus.ACCEPTED.value(), "Team deleted", t);
		}
		catch(Exception e) {
			return new ResponseBody<Teams>(HttpStatus.BAD_REQUEST.value(), "Team could not be deleted", t);
		}
	}

	@Override
	public ResponseBody<Iterable<Teams>> getTeamsByDistrict(District d) {
		return new ResponseBody<Iterable<Teams>>(HttpStatus.ACCEPTED.value(), "Teams found", tr.findBySchool_District_Id(d.getId()));
	}

	@Override
	public ResponseBody<Teams> getTeamsById(Teams t) {
		return new ResponseBody<Teams>(HttpStatus.ACCEPTED.value(), "Teams found", tr.findById(t.getId()).orElseThrow());
	}

	@Override
	public ResponseBody<Iterable<Teams>> getTeamsBySchool(School s) {
		return new ResponseBody<Iterable<Teams>>(HttpStatus.ACCEPTED.value(), "Teams found", tr.findBySchool_Id(s.getId()));
	}
}
