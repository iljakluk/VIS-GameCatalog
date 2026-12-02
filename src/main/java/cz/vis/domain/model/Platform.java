package cz.vis.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Platform {

    private int id;
    private String name;
    private String manufacturer;
    private LocalDate releaseDate;
    private PlatformType platformType;
    private String description;

    @Override
    public String toString() {
        return name;
    }
}
