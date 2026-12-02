package cz.vis.dao.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PlatformDataModel {

    private int id;
    private String name;
    private String manufacturer;
    private LocalDate releaseDate;
    private String platformType;
    private String description;
}
