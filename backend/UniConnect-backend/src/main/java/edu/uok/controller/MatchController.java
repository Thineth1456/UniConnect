package edu.uok.controller;

import edu.uok.dto.*;
import edu.uok.service.MatchService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/match")
public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    /** Match % and breakdown for one student and one vacancy. */
    @PostMapping("/calculate")
    public MatchResultDto calculate(@RequestBody MatchRequestDto request) {
        return matchService.calculate(request.student(), request.vacancy());
    }

    /** Top N students for a vacancy (used for alumni referrals). */
    @PostMapping("/recommend")
    public List<RecommendedStudentDto> recommend(@RequestBody RecommendRequestDto request,
                                                 @RequestParam(defaultValue = "10") int limit) {
        return matchService.recommend(request.vacancy(), request.students(), limit);
    }
}