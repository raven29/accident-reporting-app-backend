package com.example.accident;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/accidents/{accidentId}/photos")
public class AccidentPhotoController {

    static final int MAX_PHOTOS = 3;
    static final long MAX_SIZE = 2_097_152L;

    private final AccidentRepository accidents;
    private final AccidentPhotoRepository photos;

    public AccidentPhotoController(AccidentRepository accidents, AccidentPhotoRepository photos) {
        this.accidents = accidents;
        this.photos = photos;
    }

    @GetMapping
    public ResponseEntity<List<AccidentPhoto>> list(@PathVariable String accidentId) {
        requireAccident(accidentId);
        return ResponseEntity.ok()
                .cacheControl(org.springframework.http.CacheControl.noStore())
                .body(photos.findByAccidentIdAndEntryIdIsNull(accidentId));
    }

    @GetMapping("/{photoId}")
    public ResponseEntity<byte[]> content(@PathVariable String accidentId, @PathVariable String photoId) {
        AccidentPhoto p = photos.findByIdAndAccidentId(photoId, accidentId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Photo not found"));
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(p.getType()))
                .body(p.getContent());
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public List<AccidentPhoto> upload(@PathVariable String accidentId,
                                      org.springframework.web.multipart.MultipartHttpServletRequest request) {
        requireAccident(accidentId);
        List<MultipartFile> files = request.getMultiFileMap().values().stream()
                .flatMap(List::stream)
                .filter(f -> !f.isEmpty())
                .toList();
        if (files.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No files provided");
        }
        if (photos.countByAccidentIdAndEntryIdIsNull(accidentId) + files.size() > MAX_PHOTOS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "At most " + MAX_PHOTOS + " photos are allowed");
        }
        return photos.saveAll(files.stream().map(f -> toPhoto(f, accidentId, null)).toList());
    }

    @DeleteMapping("/{photoId}")
    @Transactional
    public ResponseEntity<Void> delete(@PathVariable String accidentId, @PathVariable String photoId) {
        AccidentPhoto p = photos.findByIdAndAccidentId(photoId, accidentId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Photo not found"));
        photos.delete(p);
        return ResponseEntity.noContent().build();
    }

    private void requireAccident(String id) {
        if (!accidents.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Accident " + id + " not found");
        }
    }

    static AccidentPhoto toPhoto(MultipartFile file, String accidentId, String entryId) {
        String type = file.getContentType();
        if (type == null || type.equals("application/octet-stream")) {
            String n = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
            int dot = n.lastIndexOf('.');
            String ext = dot >= 0 ? n.substring(dot + 1) : "";
            type = switch (ext) {
                case "jpg", "jpeg" -> "image/jpeg";
                case "tif", "tiff" -> "image/tiff";
                case "png", "gif", "webp", "avif", "heic", "heif", "bmp" -> "image/" + ext;
                case "dng" -> "image/x-adobe-dng";
                default -> type;
            };
        }
        if (type == null || !type.startsWith("image/") || type.contains("svg")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only non-SVG images are allowed");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Photo exceeds 2 MB");
        }
        AccidentPhoto p = new AccidentPhoto();
        p.setId(UUID.randomUUID().toString());
        p.setAccidentId(accidentId);
        p.setEntryId(entryId);
        p.setName(file.getOriginalFilename());
        p.setType(type);
        p.setSize(file.getSize());
        try {
            p.setContent(file.getBytes());
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot read file");
        }
        return p;
    }
}
