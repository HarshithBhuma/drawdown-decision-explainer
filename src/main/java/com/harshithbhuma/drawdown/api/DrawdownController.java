package com.harshithbhuma.drawdown.api;

import com.harshithbhuma.drawdown.domain.Decision;
import com.harshithbhuma.drawdown.domain.DrawdownRequest;
import com.harshithbhuma.drawdown.service.DecisionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/drawdowns")
public class DrawdownController {

    private final DecisionService decisions;

    public DrawdownController(DecisionService decisions) {
        this.decisions = decisions;
    }

    @PostMapping("/evaluate")
    public Decision evaluate(@Valid @RequestBody DrawdownRequest request) {
        return decisions.evaluate(request);
    }
}
