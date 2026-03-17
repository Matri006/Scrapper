package backend.academy.linktracker.bot.enums;

import lombok.Getter;

@Getter
public enum Types {
    GITHUB("https://github.com/"),
    STACKOVERFLOW("https://stackoverflow.com/");

    private String name;

    Types(String name) {
        this.name = name;
    }
}
