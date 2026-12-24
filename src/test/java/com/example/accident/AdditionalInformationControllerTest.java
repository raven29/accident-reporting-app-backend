package com.example.accident;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdditionalInformationControllerTest {

    private static final String ACCIDENT = "acc";
    private static final LocalDate TODAY = LocalDate.now();

    @Mock AccidentRepository accidents;
    @Mock AdditionalInformationRepository infos;
    @Mock AccidentPhotoRepository photos;
    @InjectMocks AdditionalInformationController controller;

    private static MultipartHttpServletRequest requestWith(MultipartFile... files) {
        MultiValueMap<String, MultipartFile> map = new LinkedMultiValueMap<>();
        for (MultipartFile f : files) map.add("files", f);
        MultipartHttpServletRequest request = mock(MultipartHttpServletRequest.class);
        lenient().when(request.getMultiFileMap()).thenReturn(map);
        return request;
    }

    private static MockMultipartFile png() {
        return new MockMultipartFile("files", "a.png", "image/png", new byte[]{1});
    }

    private static void assertStatus(Throwable t, HttpStatus expected) {
        assertThat(t).isInstanceOfSatisfying(ResponseStatusException.class,
                e -> assertThat(e.getStatusCode()).isEqualTo(expected));
    }

    @Test
    void listReturnsEntriesWithTheirPhotos() {
        AdditionalInformation info = new AdditionalInformation();
        info.setId("e1");
        info.setInformation("text");
        List<AccidentPhoto> entryPhotos = List.of(new AccidentPhoto());
        when(accidents.existsById(ACCIDENT)).thenReturn(true);
        when(infos.findByAccidentIdOrderBySeqAsc(ACCIDENT)).thenReturn(List.of(info));
        when(photos.findByAccidentIdAndEntryId(ACCIDENT, "e1")).thenReturn(entryPhotos);

        var result = controller.list(ACCIDENT);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo("e1");
        assertThat(result.get(0).getInformation()).isEqualTo("text");
        assertThat(result.get(0).getPhotos()).isSameAs(entryPhotos);
    }

    @Test
    void listThrowsNotFoundForUnknownAccident() {
        when(accidents.existsById(ACCIDENT)).thenReturn(false);

        assertThatThrownBy(() -> controller.list(ACCIDENT)).satisfies(t -> assertStatus(t, HttpStatus.NOT_FOUND));
    }

    @Test
    void appendSavesEntryAndPhotos() {
        when(accidents.existsById(ACCIDENT)).thenReturn(true);
        when(infos.existsById("e1")).thenReturn(false);
        when(photos.saveAll(any())).thenAnswer(i -> i.getArgument(0));

        var entry = controller.append(ACCIDENT, "e1", "some info", "Sig", TODAY, requestWith(png()));

        assertThat(entry.getId()).isEqualTo("e1");
        assertThat(entry.getInformation()).isEqualTo("some info");
        assertThat(entry.getSignature()).isEqualTo("Sig");
        assertThat(entry.getDate()).isEqualTo(TODAY);
        assertThat(entry.getPhotos()).hasSize(1);
        assertThat(entry.getPhotos().get(0).getEntryId()).isEqualTo("e1");
        verify(infos).save(any(AdditionalInformation.class));
    }

    @Test
    void appendGeneratesIdWhenMissingAndAllowsPhotoOnly() {
        when(accidents.existsById(ACCIDENT)).thenReturn(true);
        when(infos.existsById(any())).thenReturn(false);
        when(photos.saveAll(any())).thenAnswer(i -> i.getArgument(0));

        var entry = controller.append(ACCIDENT, " ", null, "Sig", TODAY, requestWith(png()));

        assertThat(entry.getId()).isNotBlank();
        assertThat(entry.getInformation()).isNull();
    }

    @Test
    void appendRejectsWhenNoInformationAndNoPhotos() {
        when(accidents.existsById(ACCIDENT)).thenReturn(true);

        assertThatThrownBy(() -> controller.append(ACCIDENT, null, "  ", "Sig", TODAY, requestWith()))
                .satisfies(t -> assertStatus(t, HttpStatus.BAD_REQUEST));
        verify(infos, never()).save(any());
    }

    @Test
    void appendRejectsBlankSignature() {
        when(accidents.existsById(ACCIDENT)).thenReturn(true);

        assertThatThrownBy(() -> controller.append(ACCIDENT, null, "info", " ", TODAY, requestWith()))
                .satisfies(t -> assertStatus(t, HttpStatus.BAD_REQUEST));
    }

    @Test
    void appendRejectsFutureDate() {
        when(accidents.existsById(ACCIDENT)).thenReturn(true);

        assertThatThrownBy(() -> controller.append(ACCIDENT, null, "info", "Sig", TODAY.plusDays(1), requestWith()))
                .satisfies(t -> assertStatus(t, HttpStatus.BAD_REQUEST));
    }

    @Test
    void appendRejectsTooManyPhotos() {
        when(accidents.existsById(ACCIDENT)).thenReturn(true);
        var request = requestWith(png(), png(), png(), png());

        assertThatThrownBy(() -> controller.append(ACCIDENT, null, "info", "Sig", TODAY, request))
                .satisfies(t -> assertStatus(t, HttpStatus.BAD_REQUEST));
    }

    @Test
    void appendRejectsDuplicateEntryId() {
        when(accidents.existsById(ACCIDENT)).thenReturn(true);
        when(infos.existsById("e1")).thenReturn(true);

        assertThatThrownBy(() -> controller.append(ACCIDENT, "e1", "info", "Sig", TODAY, requestWith()))
                .satisfies(t -> assertStatus(t, HttpStatus.CONFLICT));
        verify(infos, never()).save(any());
    }

    @Test
    void appendThrowsNotFoundForUnknownAccident() {
        when(accidents.existsById(ACCIDENT)).thenReturn(false);

        assertThatThrownBy(() -> controller.append(ACCIDENT, null, "info", "Sig", TODAY, requestWith()))
                .satisfies(t -> assertStatus(t, HttpStatus.NOT_FOUND));
    }
}
