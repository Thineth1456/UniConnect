package edu.uok.service;

import com.mongodb.client.gridfs.model.GridFSFile;
import edu.uok.dto.CvInfoResponse;
import edu.uok.exception.ApiException;
import edu.uok.model.Student;
import edu.uok.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.core.io.Resource;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsCriteria;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

/**
 * Each student has at most one CV (a PDF). Files are stored in MongoDB GridFS, so every team member
 * sees the same files when the team shares one database. The CV is private: only the owner can
 * download it here. Other modules must check the student's consent before using loadByStudentId().
 */
@Service
@RequiredArgsConstructor
public class CvService {

    public static final String CV_URL = "/api/students/me/cv";
    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private static final byte[] PDF_MAGIC = "%PDF-".getBytes(StandardCharsets.US_ASCII);

    private final GridFsTemplate gridFsTemplate;
    private final UserRepository userRepository;
    private final ProfileService profileService;

    /** A CV file ready to be sent to the client. */
    public record CvDownload(String fileName, long size, Resource resource) {
    }

    // ---------- student actions ----------
    public CvInfoResponse upload(String email, MultipartFile file) {
        Student student = profileService.getStudent(email);

        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please choose a PDF file");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new ApiException(HttpStatus.PAYLOAD_TOO_LARGE, "The CV must be 5 MB or smaller");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not read the uploaded file");
        }
        // do not trust the file extension or content type, check the real file header
        if (!looksLikePdf(bytes)) {
            throw new ApiException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Only PDF files are accepted");
        }

        Document metadata = new Document("studentId", student.getId())
                .append("originalFileName", safeFileName(file.getOriginalFilename()))
                .append("uploadedAt", new Date());

        // save the new file first, then remove the old one, so the student is never left without a CV
        ObjectId newId = gridFsTemplate.store(new ByteArrayInputStream(bytes),
                "cv-" + student.getId() + ".pdf", "application/pdf", metadata);
        gridFsTemplate.delete(new Query(
                GridFsCriteria.whereMetaData("studentId").is(student.getId()).and("_id").ne(newId)));

        student.setCvUrl(CV_URL);
        userRepository.save(student);

        return toInfo(findFile(student.getId()));
    }

    public CvInfoResponse getInfo(String email) {
        Student student = profileService.getStudent(email);
        GridFSFile file = findFile(student.getId());
        if (file == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "You have not uploaded a CV yet");
        }
        return toInfo(file);
    }

    public CvDownload download(String email) {
        Student student = profileService.getStudent(email);
        return loadByStudentId(student.getId());
    }

    public void delete(String email) {
        Student student = profileService.getStudent(email);
        gridFsTemplate.delete(new Query(GridFsCriteria.whereMetaData("studentId").is(student.getId())));
        student.setCvUrl(null);
        userRepository.save(student);
    }

    // ---------- for other modules (applications, referrals) ----------
    /** No permission check here. The caller must make sure the student has agreed to share the CV. */
    public CvDownload loadByStudentId(String studentId) {
        GridFSFile file = findFile(studentId);
        if (file == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No CV found");
        }
        return new CvDownload(fileNameOf(file), file.getLength(), gridFsTemplate.getResource(file));
    }

    // ---------- helpers ----------
    private GridFSFile findFile(String studentId) {
        return gridFsTemplate.findOne(new Query(GridFsCriteria.whereMetaData("studentId").is(studentId)));
    }

    private CvInfoResponse toInfo(GridFSFile file) {
        Date uploaded = file.getMetadata() == null ? null : file.getMetadata().getDate("uploadedAt");
        Instant uploadedAt = uploaded == null ? null : uploaded.toInstant();
        return new CvInfoResponse(fileNameOf(file), file.getLength(), uploadedAt, CV_URL);
    }

    private String fileNameOf(GridFSFile file) {
        String name = file.getMetadata() == null ? null : file.getMetadata().getString("originalFileName");
        return name == null ? "cv.pdf" : name;
    }

    private boolean looksLikePdf(byte[] bytes) {
        if (bytes.length < PDF_MAGIC.length) return false;
        for (int i = 0; i < PDF_MAGIC.length; i++) {
            if (bytes[i] != PDF_MAGIC[i]) return false;
        }
        return true;
    }

    /** Keeps only safe characters so the name can be shown and used in a download header. */
    private String safeFileName(String original) {
        if (original == null) return "cv.pdf";

        String name = original.replace('\\', '/');
        name = name.substring(name.lastIndexOf('/') + 1);
        name = name.replaceAll("[^A-Za-z0-9._ -]", "_").trim();

        if (name.isBlank() || !name.toLowerCase().endsWith(".pdf")) {
            return "cv.pdf";
        }
        if (name.length() > 100) {
            name = name.substring(name.length() - 100); // keeps the ".pdf" ending
        }
        return name;
    }
}
