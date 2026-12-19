package app.dtos;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrainingSessionDTO {

    private Integer id;
    private Integer calendarId;
    private Integer trainingProgramId;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private boolean completed;
    private String notes;
    private boolean repeatWeekly;
    private LocalDate recurrenceEndDate;
    private Integer seriesId;
    private String editScope;

    public TrainingSessionDTO(
            Integer id,
            Integer calendarId,
            Integer trainingProgramId,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            boolean completed,
            String notes,
            boolean repeatWeekly,
            LocalDate recurrenceEndDate,
            Integer seriesId
    ) {
        this.id = id;
        this.calendarId = calendarId;
        this.trainingProgramId = trainingProgramId;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.completed = completed;
        this.notes = notes;
        this.repeatWeekly = repeatWeekly;
        this.recurrenceEndDate = recurrenceEndDate;
        this.seriesId = seriesId;
    }
}
