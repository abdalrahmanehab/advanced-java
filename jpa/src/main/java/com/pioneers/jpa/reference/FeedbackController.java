package com.pioneers.jpa.reference;

import java.io.IOException;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackStorage storage;

    @GetMapping("/")
    public String form() {
        return "forward:/feedback.html";
    }

    @GetMapping("/exists")
    public String duplicate() {
        return "forward:/exists.html";
    }

    @GetMapping(path = "/feedback/{filename}", produces = "text/plain;charset=UTF-8")
    @ResponseBody
    public Resource read(@PathVariable("filename") String filename) {
        return storage.read(filename);
    }

    @PostMapping(path = "/create", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public RedirectView create(
            @RequestParam("title") String title,
            @RequestParam("text") String text
    ) throws IOException {
        final String destination = storage.save(title, text) ? "/" : "/exists";
        final RedirectView redirect = new RedirectView(destination, true);
        redirect.setStatusCode(HttpStatus.FOUND);
        return redirect;
    }
}
