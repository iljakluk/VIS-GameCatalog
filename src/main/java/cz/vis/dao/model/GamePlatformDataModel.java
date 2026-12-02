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
public class GamePlatformDataModel {

    private PlatformDataModel platform;
    private LocalDate releaseDate;
    private boolean crossplaySupported;
}
