package backend.academy.linktracker.scrapper.formatters;

import backend.academy.linktracker.scrapper.dto.Type;
import backend.academy.linktracker.scrapper.dto.UpdateDetails;
import backend.academy.linktracker.scrapper.formatter.UpdateMessageFormatter;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class UpdateMessageFormatterTest {
    private final UpdateMessageFormatter formatter= new UpdateMessageFormatter();
    @Test
    void MessageCorrectlyTest(){
        //Arrange
        UpdateDetails details = new UpdateDetails(
            Type.ISSUE,
            "Test Title",
            "Author",
            LocalDateTime.now(),
            "Some preview text",
            1L
        );

        //Act
        String message = formatter.format(details);


        //Assert
        assertTrue(message.contains("Test Title"));
        assertTrue(message.contains("Author"));
        assertTrue(message.contains("Some preview text"));
    }

    @Test
    void Chars200Test(){
        //Arrange
        String longText = "a".repeat(300);
        UpdateDetails details = new UpdateDetails(
            Type.ISSUE,
            "Title",
            "Author",
            LocalDateTime.now(),
            longText,
            1L
        );


        //Act
        String message = formatter.format(details);


        //Assert
        assertTrue(message.contains("..."));
        assertTrue(message.length() > 0);
    }
}
