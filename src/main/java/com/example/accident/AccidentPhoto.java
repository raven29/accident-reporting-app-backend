package com.example.accident;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "accident_photos")
@Getter
@Setter
public class AccidentPhoto {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "accident_id", length = 36, nullable = false)
    private String accidentId;

    @Column(name = "entry_id", length = 36)
    private String entryId;

    private String name;
    private String type;
    private Long size;

    @JsonIgnore
    @Basic(fetch = FetchType.LAZY)
    @JdbcTypeCode(SqlTypes.VARBINARY)
    @Column(nullable = false)
    private byte[] content;
}
