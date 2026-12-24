package com.example.accident;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccidentControllerTest {

    @Mock AccidentRepository repository;
    @Mock AccidentPhotoRepository photoRepository;
    @Mock AdditionalInformationRepository infoRepository;
    @InjectMocks AccidentController controller;

    @Test
    void listReturnsAllAccidents() {
        List<Accident> all = List.of(new Accident(), new Accident());
        when(repository.findAll()).thenReturn(all);

        assertThat(controller.list()).isSameAs(all);
    }

    @Test
    void getReturnsAccident() {
        Accident a = new Accident();
        when(repository.findById("1")).thenReturn(Optional.of(a));

        assertThat(controller.get("1")).isSameAs(a);
    }

    @Test
    void getThrowsNotFound() {
        when(repository.findById("x")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> controller.get("x"))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    void createCopiesFieldsAndAssignsIdAndRecordNumber() {
        AccidentRequest request = AccidentRequestTest.valid();
        request.setVisitPurpose("ignored");
        when(repository.nextRecordNumber()).thenReturn(42L);
        when(repository.save(any(Accident.class))).thenAnswer(i -> i.getArgument(0));

        Accident result = controller.create(request);

        ArgumentCaptor<Accident> captor = ArgumentCaptor.forClass(Accident.class);
        verify(repository).save(captor.capture());
        Accident saved = captor.getValue();
        assertThat(result).isSameAs(saved);
        assertThat(saved.getId()).isNotBlank();
        assertThat(saved.getRecordNumber()).isEqualTo(42L);
        assertThat(saved.getFirstName()).isEqualTo("John");
        assertThat(saved.getVisitPurpose()).isNull();
    }

    @Test
    void updateCopiesFieldsOntoExistingAccident() {
        Accident existing = new Accident();
        existing.setId("1");
        when(repository.findById("1")).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Accident result = controller.update("1", AccidentRequestTest.valid());

        assertThat(result.getId()).isEqualTo("1");
        assertThat(result.getSurname()).isEqualTo("Doe");
    }

    @Test
    void updateThrowsNotFoundAndDoesNotSave() {
        when(repository.findById("x")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> controller.update("x", AccidentRequestTest.valid()))
                .isInstanceOf(ResponseStatusException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void deleteRemovesDependentsThenAccident() {
        Accident a = new Accident();
        List<AccidentPhoto> photos = List.of(new AccidentPhoto());
        List<AdditionalInformation> infos = List.of(new AdditionalInformation());
        when(repository.findById("1")).thenReturn(Optional.of(a));
        when(photoRepository.findByAccidentId("1")).thenReturn(photos);
        when(infoRepository.findByAccidentIdOrderBySeqAsc("1")).thenReturn(infos);

        ResponseEntity<Void> response = controller.delete("1");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        var order = inOrder(photoRepository, infoRepository, repository);
        order.verify(photoRepository).deleteAll(photos);
        order.verify(infoRepository).deleteAll(infos);
        order.verify(repository).delete(a);
    }

    @Test
    void deleteThrowsNotFound() {
        when(repository.findById("x")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> controller.delete("x")).isInstanceOf(ResponseStatusException.class);
        verify(repository, never()).delete(any());
    }
}
