package com.bokrae.api.posts;

import com.bokrae.api.posts.dto.GeneratePostRequest;
import com.bokrae.api.posts.dto.GeneratePostResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/posts")
public class PostController {

    private final PostGenerateService service;

    public PostController(PostGenerateService service) {
        this.service = service;
    }

    @PostMapping("/generate")
    public GeneratePostResponse generate(@Valid @RequestBody GeneratePostRequest req) {
        return service.generate(req);
    }
}
