package edu.uok.controller;

import edu.uok.dto.CvInfoResponse;
import edu.uok.service.CvService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/students/me/cv")
@PreAuthorize("hasRole('STUDENT')")
@RequiredArgsConstructor
public class CvController {

    private final CvService cvService;

    /** Upload or replace the CV. Send form-data with a file field named "file". */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CvInfoResponse> upload(@AuthenticationPrincipal UserDetails principal,
                                                 @RequestParam("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cvService.upload(principal.getUsername(), file));
    }

    @GetMapping("/info")
    public CvInfoResponse info(@AuthenticationPrincipal UserDetails principal) {
        return cvService.getInfo(principal.getUsername());
    }

    @GetMapping
    public ResponseEntity<Resource> download(@AuthenticationPrincipal UserDetails principal) {
        CvService.CvDownload cv = cvService.download(principal.getUsername());
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(cv.size())
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline().filename(cv.fileName()).build().toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(cv.resource());
    }

    @DeleteMapping
    public ResponseEntity<Void> delete(@AuthenticationPrincipal UserDetails principal) {
        cvService.delete(principal.getUsername());
        return ResponseEntity.noContent().build();
    }
}
