package com.example.accident;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/accidents/{accidentId}/additional-information")
public class AdditionalInformationController {

    private final AccidentRepository accidents;
    private final AdditionalInformationRepository infos;
    private final AccidentPhotoRepository photos;

    public AdditionalInformationController(AccidentRepository accidents,
                                           AdditionalInformationRepository infos,
                                           AccidentPhotoRepository photos) {
        this.accidents = accidents;
        this.infos = infos;
        this.photos = photos;
    }

    public record Entry(AdditionalInformation entry, List<AccidentPhoto> photos) {
        public String getId() { return entry.getId(); }
        public String getInformation() { return entry.getInformation(); }
        public String getSignature() { return entry.getSignature(); }
        public LocalDate getDate() { return entry.getDate(); }
        public List<AccidentPhoto> getPhotos() { return photos; }
    }

    @GetMapping
    public List<Entry> list(@PathVariable String accidentId) {
        requireAccident(accidentId);
        return infos.findByAccidentIdOrderBySeqAsc(accidentId).stream()
                .map(e -> new Entry(e, photos.findByAccidentIdAndEntryId(accidentId, e.getId())))
                .toList();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Entry append(@PathVariable String accidentId,
                        @RequestParam(value = "id", required = false) String id,
                        @RequestParam(value = "information", required = false) String information,
                        @RequestParam("signature") String signature,
                        @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                        org.springframework.web.multipart.MultipartHttpServletRequest request) {
        requireAccident(accidentId);
        List<MultipartFile> uploads = request.getMultiFileMap().values().stream()
                .flatMap(List::stream)
                .filter(f -> !f.isEmpty())
                .toList();
        boolean hasInfo = information != null && !information.isBlank();
        if (!hasInfo && uploads.isEmpty()) {
            throw bad("information or at least one photo is required");
        }
        if (signature.isBlank()) throw bad("signature must not be blank");
        if (date.isAfter(LocalDate.now())) throw bad("date must not be in the future");
        if (uploads.size() > AccidentPhotoController.MAX_PHOTOS) {
            throw bad("At most " + AccidentPhotoController.MAX_PHOTOS + " photos are allowed");
        }
        String entryId = (id == null || id.isBlank()) ? UUID.randomUUID().toString() : id;
        if (infos.existsById(entryId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Entry already exists");
        }

        AdditionalInformation e = new AdditionalInformation();
        e.setId(entryId);
        e.setAccidentId(accidentId);
        e.setInformation(hasInfo ? information : null);
        e.setSignature(signature);
        e.setDate(date);
        infos.save(e);

        List<AccidentPhoto> saved = photos.saveAll(uploads.stream()
                .map(f -> AccidentPhotoController.toPhoto(f, accidentId, entryId)).toList());
        return new Entry(e, saved);
    }

    private void requireAccident(String id) {
        if (!accidents.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Accident " + id + " not found");
        }
    }

    private static ResponseStatusException bad(String msg) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, msg);
    }
}
