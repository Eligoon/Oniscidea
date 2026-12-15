package app.dtos;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NoteDTO {

    private Integer id;
    private String title;
    private String text;
    private Integer profileId;
    private LocalDateTime createdAt;
}