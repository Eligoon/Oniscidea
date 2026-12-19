package app.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.proxy.HibernateProxy;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Entity
@Table(uniqueConstraints = @UniqueConstraint(
        name = "uk_training_session_series_date",
        columnNames = {"series_id", "series_occurrence_date"}
))
public class TrainingSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Integer id;

    @Column(nullable = false)
    private LocalDate trainingDate;

    private LocalTime startTime;

    private LocalTime endTime;

    @Column(nullable = false)
    private boolean completed;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "calendar_id", nullable = false)
    @ToString.Exclude
    private TrainingCalendar calendar;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "training_program_id", nullable = false)
    @ToString.Exclude
    private TrainingProgram trainingProgram;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "series_id")
    @ToString.Exclude
    private TrainingSessionSeries series;

    @Column(name = "series_occurrence_date")
    private LocalDate seriesOccurrenceDate;

    @OneToMany(
            mappedBy = "trainingSession",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @ToString.Exclude
    @Builder.Default
    private List<ExerciseLog> exerciseLogs = new ArrayList<>();

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;

    @PrePersist
    private void beforeCreate() {
        completed = false;
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        deletedAt = null;
    }

    @PreUpdate
    private void beforeUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public TrainingSession(
            LocalDate trainingDate,
            LocalTime startTime,
            LocalTime endTime,
            TrainingCalendar calendar,
            TrainingProgram trainingProgram,
            String notes
    ) {
        this.trainingDate = trainingDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.calendar = calendar;
        this.trainingProgram = trainingProgram;
        this.notes = notes;
        this.completed = false;
    }

    public TrainingSession(
            LocalDate trainingDate,
            LocalTime startTime,
            LocalTime endTime,
            TrainingCalendar calendar,
            TrainingProgram trainingProgram,
            String notes,
            TrainingSessionSeries series
    ) {
        this(
                trainingDate,
                startTime,
                endTime,
                calendar,
                trainingProgram,
                notes
        );

        this.series = series;
        this.seriesOccurrenceDate =
                series == null ? null : trainingDate;
    }

    public void setSeries(TrainingSessionSeries series) {
        this.series = series;

        if (series != null && this.seriesOccurrenceDate == null) {
            this.seriesOccurrenceDate = this.trainingDate;
        }
    }

    public void markDeleted() {
        this.deletedAt = LocalDateTime.now();
    }

    public void update(
            LocalDate trainingDate,
            LocalTime startTime,
            LocalTime endTime,
            boolean completed,
            String notes,
            TrainingCalendar calendar,
            TrainingProgram trainingProgram
    ) {
        this.trainingDate = trainingDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.completed = completed;
        this.notes = notes;
        this.calendar = calendar;
        this.trainingProgram = trainingProgram;
    }

    public void updateOccurrence(
            LocalDate trainingDate,
            LocalTime startTime,
            LocalTime endTime,
            String notes,
            TrainingCalendar calendar,
            TrainingProgram trainingProgram
    ) {
        this.trainingDate = trainingDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.notes = notes;
        this.calendar = calendar;
        this.trainingProgram = trainingProgram;
    }

    public void updateSeriesOccurrenceDate(LocalDate seriesOccurrenceDate) {
        this.seriesOccurrenceDate = seriesOccurrenceDate;
    }

    @Override
    public final boolean equals(Object o) {

        if (this == o)
            return true;

        if (o == null)
            return false;

        Class<?> oEffectiveClass = o instanceof HibernateProxy
                ? ((HibernateProxy) o)
                .getHibernateLazyInitializer()
                .getPersistentClass()
                : o.getClass();

        Class<?> thisEffectiveClass = this instanceof HibernateProxy
                ? ((HibernateProxy) this)
                .getHibernateLazyInitializer()
                .getPersistentClass()
                : this.getClass();

        if (thisEffectiveClass != oEffectiveClass)
            return false;

        TrainingSession that =
                (TrainingSession) o;

        return getId() != null
                && Objects.equals(
                getId(),
                that.getId()
        );
    }

    @Override
    public final int hashCode() {

        return this instanceof HibernateProxy
                ? ((HibernateProxy) this)
                .getHibernateLazyInitializer()
                .getPersistentClass()
                .hashCode()
                : getClass().hashCode();
    }
}
