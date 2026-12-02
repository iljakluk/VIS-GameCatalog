package cz.vis.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Genre {

    private int id;
    private String name;
    private String description;

    @Override
    public String toString() {
        return name;
    }
}
