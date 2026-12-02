package cz.vis.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Developer {

    private int id;
    private String name;
    private String description;
    private String country;
    private Integer foundedYear;
    private String websiteUrl;
    private boolean active;

    @Override
    public String toString() {
        return name;
    }
}
