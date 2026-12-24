package com.example.accident;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccidentPhotoControllerTest {

    @Mock AccidentRepository accidents;
    @Mock AccidentPhotoRepository photos;
    @InjectMocks AccidentPhotoController controller;

    private static MultipartHttpServletRequest requestWith(MultipartFile... files) {
        MultiValueMap<String, MultipartFile> map = new LinkedMultiValueMap<>();
        for (MultipartFile f : files) map.add("files", f);
        MultipartHttpServletRequest request = mock(MultipartHttpServletRequest.class);
        when(request.getMultiFileMap()).thenReturn(map);
        return request;
    }

    private static MockMultipartFile png(String name) {
        return new MockMultipartFile("files", name, "image/png", new byte[]{1, 2, 3});
    }

    private static void assertStatus(Throwable t, HttpStatus expected) {
        assertThat(t).isInstanceOfSatisfying(ResponseStatusException.class,
                e -> assertThat(e.getStatusCode()).isEqualTo(expected));
    }

    // ---- toPhoto ----

    @Test
    void toPhotoMapsFileMetadata() {
        AccidentPhoto p = AccidentPhotoController.toPhoto(png("a.png"), "acc", "entry");

        assertThat(p.getId()).isNotBlank();
        assertThat(p.getAccidentId()).isEqualTo("acc");
        assertThat(p.getEntryId()).isEqualTo("entry");
        assertThat(p.getName()).isEqualTo("a.png");
        assertThat(p.getType()).isEqualTo("image/png");
        assertThat(p.getSize()).isEqualTo(3L);
        assertThat(p.getContent()).containsExactly(1, 2, 3);
    }

    @ParameterizedTest
    @CsvSource({"photo.jpg,image/jpeg", "photo.JPEG,image/jpeg", "scan.tiff,image/tiff",
            "pic.webp,image/webp", "raw.dng,image/x-adobe-dng"})
    void toPhotoInfersTypeFromExtensionWhenOctetStream(String filename, String expected) {
        var file = new MockMultipartFile("f", filename, "application/octet-stream", new byte[]{1});

        assertThat(AccidentPhotoController.toPhoto(file, "a", null).getType()).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({"doc.pdf,application/pdf", "x.svg,image/svg+xml", "noext,application/octet-stream"})
    void toPhotoRejectsNonImagesAndSvg(String filename, String type) {
        var file = new MockMultipartFile("f", filename, type, new byte[]{1});

        assertThatThrownBy(() -> AccidentPhotoController.toPhoto(file, "a", null))
                .satisfies(t -> assertStatus(t, HttpStatus.BAD_REQUEST));
    }

    @Test
    void toPhotoRejectsOversizedFile() {
        var file = new MockMultipartFile("f", "big.png", "image/png",
                new byte[(int) AccidentPhotoController.MAX_SIZE + 1]);

        assertThatThrownBy(() -> AccidentPhotoController.toPhoto(file, "a", null))
                .satisfies(t -> assertStatus(t, HttpStatus.PAYLOAD_TOO_LARGE));
    }

    // ---- list ----

    @Test
    void listReturnsStandalonePhotosWithNoStore() {
        List<AccidentPhoto> expected = List.of(new AccidentPhoto());
        when(accidents.existsById("a")).thenReturn(true);
        when(photos.findByAccidentIdAndEntryIdIsNull("a")).thenReturn(expected);

        ResponseEntity<List<AccidentPhoto>> response = controller.list("a");

        assertThat(response.getBody()).isSameAs(expected);
        assertThat(response.getHeaders().getCacheControl()).contains("no-store");
    }

    @Test
    void listThrowsNotFoundForUnknownAccident() {
        when(accidents.existsById("a")).thenReturn(false);

        assertThatThrownBy(() -> controller.list("a")).satisfies(t -> assertStatus(t, HttpStatus.NOT_FOUND));
    }

    // ---- content ----

    @Test
    void contentReturnsBytesWithMediaType() {
        AccidentPhoto p = new AccidentPhoto();
        p.setType("image/png");
        p.setContent(new byte[]{9});
        when(photos.findByIdAndAccidentId("p", "a")).thenReturn(Optional.of(p));

        ResponseEntity<byte[]> response = controller.content("a", "p");

        assertThat(response.getHeaders().getContentType()).isEqualTo(MediaType.IMAGE_PNG);
        assertThat(response.getBody()).containsExactly(9);
    }

    @Test
    void contentThrowsNotFound() {
        when(photos.findByIdAndAccidentId("p", "a")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> controller.content("a", "p")).satisfies(t -> assertStatus(t, HttpStatus.NOT_FOUND));
    }

    // ---- upload ----

    @Test
    void uploadSavesValidFiles() {
        when(accidents.existsById("a")).thenReturn(true);
        when(photos.countByAccidentIdAndEntryIdIsNull("a")).thenReturn(1L);
        when(photos.saveAll(any())).thenAnswer(i -> i.getArgument(0));

        List<AccidentPhoto> result = controller.upload("a", requestWith(png("1.png"), png("2.png")));

        assertThat(result).hasSize(2).allSatisfy(p -> assertThat(p.getEntryId()).isNull());
    }

    @Test
    void uploadRejectsEmptyFiles() {
        when(accidents.existsById("a")).thenReturn(true);
        var empty = new MockMultipartFile("files", "e.png", "image/png", new byte[0]);

        assertThatThrownBy(() -> controller.upload("a", requestWith(empty)))
                .satisfies(t -> assertStatus(t, HttpStatus.BAD_REQUEST));
        verify(photos, never()).saveAll(any());
    }

    @Test
    void uploadRejectsWhenLimitExceeded() {
        when(accidents.existsById("a")).thenReturn(true);
        when(photos.countByAccidentIdAndEntryIdIsNull("a")).thenReturn(2L);

        assertThatThrownBy(() -> controller.upload("a", requestWith(png("1.png"), png("2.png"))))
                .satisfies(t -> assertStatus(t, HttpStatus.BAD_REQUEST));
        verify(photos, never()).saveAll(any());
    }

    // ---- delete ----

    @Test
    void deleteRemovesPhoto() {
        AccidentPhoto p = new AccidentPhoto();
        when(photos.findByIdAndAccidentId("p", "a")).thenReturn(Optional.of(p));

        assertThat(controller.delete("a", "p").getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(photos).delete(p);
    }

    @Test
    void deleteThrowsNotFound() {
        when(photos.findByIdAndAccidentId("p", "a")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> controller.delete("a", "p")).satisfies(t -> assertStatus(t, HttpStatus.NOT_FOUND));
    }
}
